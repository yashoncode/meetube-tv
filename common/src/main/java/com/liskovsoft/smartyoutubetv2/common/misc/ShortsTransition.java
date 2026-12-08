package com.liskovsoft.smartyoutubetv2.common.misc;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

/**
 * MEETUBE: the move into and out of Shorts. Opening one, the page blurs and fades out and the short slides up;
 * leaving, the short blurs in and the page underneath pops in. The blur is a tiny frame (a 32x18 copy of the page,
 * or the short's 12px thumbnail) stretched over the screen: only alpha, translation and scale animate, no live blur.
 */
public final class ShortsTransition {
    private static final Object TAG = new Object();
    private static final int OPEN_MS = 220;
    private static final int ENTER_MS = 380;
    private static final int EXIT_MS = 200;
    private static final int POP_MS = 340;
    private static WeakReference<Activity> sResumedPage = new WeakReference<>(null);
    private static boolean sPlayerResumed;
    private static boolean sEnterPending;
    @Nullable private static Bitmap sEnterBlur;
    private static boolean sPopPending;
    @Nullable private static Bitmap sPopBlur;
    private static boolean sExiting;

    private ShortsTransition() {
    }

    public static void onResume(Activity activity, boolean isPlayer) {
        removeOverlay(activity);
        sPlayerResumed = isPlayer;
        if (isPlayer) {
            sResumedPage.clear();
            if (sEnterPending) {
                sEnterPending = false;
                enter(activity, sEnterBlur);
                sEnterBlur = null;
            }
        } else {
            sResumedPage = new WeakReference<>(activity);
            sEnterPending = false; // the player never came up: no slide-up left for a later video
            sEnterBlur = null;
            if (sPopPending) {
                sPopPending = false;
                popIn(activity, sPopBlur);
                sPopBlur = null;
            }
        }
    }

    public static void onPause(Activity activity) {
        sPlayerResumed = false;
    }

    public static void onStop(Activity activity) {
        removeOverlay(activity);
        View content = activity.findViewById(android.R.id.content);
        if (content != null) { // a page left mid pop-in, or the player mid slide, is whole when it comes back
            content.animate().cancel();
            content.setTranslationY(0f);
            content.setScaleX(1f);
            content.setScaleY(1f);
        }
    }

    /** A short is about to open: blur the page that is showing, unless that is the player itself. */
    public static void open() {
        Activity activity = sResumedPage.get();
        if (activity == null || activity.isFinishing()) {
            return; // already in the player: shorts page through without a transition
        }
        sEnterPending = true;
        sEnterBlur = null;
        View decor = activity.getWindow().getDecorView();
        if (Build.VERSION.SDK_INT < 26 || decor.getWidth() == 0) {
            return; // the short still slides up, without the blur
        }
        Bitmap blur = Bitmap.createBitmap(32, 18, Bitmap.Config.ARGB_8888);
        try {
            PixelCopy.request(activity.getWindow(), blur, result -> {
                if (result != PixelCopy.SUCCESS || !sEnterPending || activity.isFinishing()) {
                    return;
                }
                sEnterBlur = blur;
                ImageView overlay = addOverlay(activity, blur);
                overlay.setAlpha(0f);
                overlay.animate().alpha(1f).setDuration(OPEN_MS).start();
            }, new Handler(Looper.getMainLooper()));
        } catch (IllegalArgumentException e) { // the window has no surface yet
            sEnterBlur = null;
        }
    }

    /** The player shows its first short: it slides up while the page's blur fades away. */
    private static void enter(Activity player, @Nullable Bitmap blur) {
        View content = player.findViewById(android.R.id.content);
        if (content == null) {
            return;
        }
        content.setTranslationY(player.getResources().getDisplayMetrics().heightPixels * 0.35f);
        content.animate().translationY(0f).setDuration(ENTER_MS).setInterpolator(new DecelerateInterpolator(2f)).start();
        if (blur != null) {
            ImageView overlay = addOverlay(player, blur);
            overlay.animate().alpha(0f).setStartDelay(60).setDuration(ENTER_MS)
                    .withEndAction(() -> removeOverlay(player)).start();
        }
    }

    /**
     * Back in Shorts: blur the short in, then run {@code leave} (the player's own finish). Returns false for the
     * second call, which is that finish itself.
     */
    public static boolean exit(Activity player, @Nullable Bitmap blur, Runnable leave) {
        if (sExiting) {
            return false;
        }
        sExiting = true;
        sPopPending = true;
        sPopBlur = blur;
        Runnable done = () -> {
            leave.run();
            sExiting = false;
            // Still here (double back to exit asked for a second press): drop the blur, no pop-in.
            player.getWindow().getDecorView().postDelayed(() -> {
                if (sPlayerResumed && !player.isFinishing()) {
                    removeOverlay(player);
                    sPopPending = false;
                    sPopBlur = null;
                }
            }, 600);
        };
        if (blur == null) {
            done.run();
            return true;
        }
        ImageView overlay = addOverlay(player, blur);
        overlay.setAlpha(0f);
        overlay.animate().alpha(1f).setDuration(EXIT_MS).withEndAction(done).start();
        return true;
    }

    /** The page Shorts closed onto: it pops in while the short's blur fades away. */
    private static void popIn(Activity page, @Nullable Bitmap blur) {
        View content = page.findViewById(android.R.id.content);
        if (content == null) {
            return;
        }
        content.setScaleX(0.94f);
        content.setScaleY(0.94f);
        content.animate().scaleX(1f).scaleY(1f).setDuration(POP_MS).setInterpolator(new OvershootInterpolator(1.2f)).start();
        if (blur != null) {
            ImageView overlay = addOverlay(page, blur);
            overlay.animate().alpha(0f).setDuration(POP_MS).withEndAction(() -> removeOverlay(page)).start();
        }
    }

    private static ImageView addOverlay(Activity activity, Bitmap blur) {
        removeOverlay(activity);
        ImageView overlay = new ImageView(activity);
        BitmapDrawable drawable = new BitmapDrawable(activity.getResources(), blur);
        drawable.setFilterBitmap(true); // bilinear over the whole screen: the blur
        overlay.setImageDrawable(drawable);
        overlay.setScaleType(ImageView.ScaleType.FIT_XY);
        overlay.setTag(TAG);
        overlay.setFocusable(false);
        ((ViewGroup) activity.getWindow().getDecorView()).addView(overlay,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return overlay;
    }

    private static void removeOverlay(Activity activity) {
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        View overlay = decor.findViewWithTag(TAG);
        if (overlay != null) {
            overlay.animate().cancel();
            decor.removeView(overlay);
        }
    }
}
