// Yandex's voice-over translation of the video playing (src/youtube/api/voice.ts its side in the page): asked of the
// service (Vot) on a thread of its own, the video's sound sent where the service asks for it, and the translated
// speech played by a player of its own (Media3, audio alone) over the video, on the video's clock: the app's own video
// layer's (NativeVideo) where it plays, else the clock the page tells (time) while the web view's player plays.
// Where the page asks for it (chime), a short sound of the app's own plays as a translation the service had to make
// starts speaking.
// The page hears how it goes by window.meetubeVoice({id, state, ...}): 'asking', 'waiting' (remaining s), 'sending'
// (done of all pieces), 'on' (the speech plays), 'silent' (the video is past the speech's end) and 'speaking' (within
// it again), 'error' (text: why), and the subtitles by window.meetubeVoiceCues.
package io.yash.meetube.tv;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.PlaybackParameters;
import androidx.media3.common.Player;
import androidx.media3.datasource.okhttp.OkHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.extractor.DefaultExtractorsFactory;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

final class Voice {
    private static final String TAG = "MeeTubeVoice";
    /** How long a translation is waited for at most (ms) */
    private static final long WAIT_MS = 30 * 60 * 1000;
    /** How far the speech may be from the video before it is moved to it (ms), and not again for a while after */
    private static final long DRIFT_MS = 400;
    private static final long SEEK_GAP_MS = 1500;
    /** The page's clock is old after this (ms): the speech waits (the page tells it at every change and each second) */
    private static final long PAGE_CLOCK_MS = 3000;
    private static final long TICK_MS = 200;

    /** Tells the page */
    interface Page {
        void voice(String json);

        void cues(String id, String json);
    }

    private final Context context;
    private final Page page;
    private final YandexAccount account;
    private final Vot vot = new Vot();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> new Thread(r, "meetube-voice"));
    private final Handler main = new Handler(Looper.getMainLooper());

    /** The translation asked for now (null: none); a new one, or stop, ends the one before */
    private volatile Job job;
    private volatile Future<?> running;
    /** The speech's player (the app's thread alone; null: none made, or let go) */
    private ExoPlayer player;
    private String playing = "";
    private float volume = 1;
    private long soughtAt;
    /** The video is past the speech's end (a first part's, the rest still made), as the page was told */
    private boolean silent;
    /** The page's clock (time): the position (ms) at the device's clock then (ms), paused, rate */
    private volatile long pagePos;
    private volatile long pageAt;
    private volatile boolean pagePaused = true;
    private volatile float pageRate = 1;
    /** The ready sound playing (the app's thread; held so it is not let go before it ends) */
    private MediaPlayer chiming;
    private final Runnable tick = this::tick;

    Voice(Context context, Page page) {
        this.context = context.getApplicationContext();
        this.page = page;
        account = new YandexAccount(this.context);
    }

    YandexAccount account() {
        return account;
    }

    /** A translation of the page's (JSON: id, title, duration s, from, to, lively, volume 0-1, chime: the ready
     * sound as the speech starts where the service had to make it, the video's sound to send where the service
     * asks for it: audio {url, length}, and auto: started by Automatically, so it stops ('same') where the service
     * hears the video in the language translated to); its subtitles always come (cues) */
    void start(String json) {
        JSONObject o;
        try {
            o = new JSONObject(json);
        } catch (JSONException e) {
            return;
        }
        Job j = new Job(o);
        Job before = job;
        if (before != null) {
            before.cancelled = true;
        }
        interrupt();
        job = j;
        main.post(() -> {
            volume = j.volume;
            let();
        });
        running = worker.submit(j);
    }

    /** The job before stops waiting at once (it may be in a long sleep), so the next one is not held up behind it */
    private void interrupt() {
        Future<?> r = running;
        if (r != null) {
            r.cancel(true);
        }
    }

    /** No translation any more: the speech stops */
    void stop() {
        Job j = job;
        if (j != null) {
            j.cancelled = true;
        }
        interrupt();
        job = null;
        main.post(() -> let());
    }

    /** The speech's volume (0-1) */
    void volume(double v) {
        main.post(() -> {
            volume = (float) Math.max(0, Math.min(1, v));
            if (player != null) {
                player.setVolume(volume);
            }
        });
    }

    /** The page's video clock: where it is (s), whether paused, its rate (where the web view's player plays) */
    void time(double t, boolean paused, double rate) {
        pagePos = Math.round(t * 1000);
        pageAt = SystemClock.elapsedRealtime();
        pagePaused = paused;
        pageRate = rate > 0 ? (float) rate : 1;
    }

    /** The app is gone: all let go */
    void release() {
        stop();
        worker.shutdownNow();
        main.post(() -> {
            let();
            unchime();
        });
    }

    /** The app's own short sound (res/raw/voice_ready: three rising notes), on the notification stream (the app's
     * thread) */
    private void chime() {
        unchime();
        MediaPlayer p = new MediaPlayer();
        try (AssetFileDescriptor sound = context.getResources().openRawResourceFd(R.raw.voice_ready)) {
            p.setAudioAttributes(new android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
            p.setDataSource(sound.getFileDescriptor(), sound.getStartOffset(), sound.getLength());
            p.setOnCompletionListener(done -> unchime());
            p.prepare();
            p.start();
            chiming = p;
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "chime", e);
            p.release();
        }
    }

    private void unchime() {
        if (chiming != null) {
            chiming.release();
            chiming = null;
        }
    }

    /** The speech's player let go, and its tick */
    private void let() {
        main.removeCallbacks(tick);
        if (player != null) {
            player.release();
            player = null;
        }
        playing = "";
        silent = false;
    }

    private void tell(Job j, String state, JSONObject more) {
        if (j.cancelled || j != job) {
            return;
        }
        try {
            JSONObject o = more != null ? more : new JSONObject();
            o.put("id", j.id).put("state", state).put("lively", j.lively);
            page.voice(o.toString());
        } catch (JSONException e) {
            // (nothing to tell)
        }
    }

    private void fail(Job j, String why, String text) {
        try {
            tell(j, "error", new JSONObject().put("why", why).put("text", text == null ? "" : text));
        } catch (JSONException e) {
            // (nothing to tell)
        }
    }

    /** Whether the service's language of the video (heard, '' not told) is the one translated to ("en-US" as "en") */
    private static boolean sameLanguage(String heard, String to) {
        if (heard.isEmpty() || to.isEmpty()) {
            return false;
        }
        String a = heard.split("[-_]")[0];
        String b = to.split("[-_]")[0];
        return a.equalsIgnoreCase(b);
    }

    /** The speech at url plays for j's video, on its clock (the app's thread); ring: the ready sound as it starts */
    private void play(Job j, String url, boolean ring) {
        if (j.cancelled || j != job || url.equals(playing)) {
            return;
        }
        if (player == null) {
            OkHttpDataSource.Factory requests = new OkHttpDataSource.Factory(Net.client());
            // (Yandex's speech is MP3 without an index of its own: moved in it as by a constant bitrate)
            DefaultExtractorsFactory extractors = new DefaultExtractorsFactory().setConstantBitrateSeekingEnabled(true);
            player = new ExoPlayer.Builder(context).setLooper(Looper.getMainLooper())
                    .setMediaSourceFactory(new DefaultMediaSourceFactory(requests, extractors)).build();
            // (the video's player holds the sound's focus: this one plays beside it, not taking it)
            player.setAudioAttributes(new AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH).build(), false);
            player.addListener(new Player.Listener() {
                @Override
                public void onPlayerError(PlaybackException error) {
                    Log.w(TAG, "speech failed", error);
                    Job now = job;
                    if (now != null) {
                        fail(now, "speech", error.getErrorCodeName());
                    }
                    main.post(Voice.this::let);
                }
            });
        }
        long at = videoClock()[0];
        boolean first = playing.isEmpty();
        playing = url;
        player.setMediaItem(MediaItem.fromUri(url), Math.max(0, at));
        player.setVolume(volume);
        player.prepare();
        soughtAt = SystemClock.elapsedRealtime();
        main.removeCallbacks(tick);
        main.post(tick);
        if (first) {
            tell(j, "on", null);
            if (ring) {
                chime();
            }
        }
    }

    /** The video's clock: position (ms), plays (1), rate (x1000); position -1: none to follow */
    private long[] videoClock() {
        long[] own = NativeVideo.voiceClock();
        if (own != null) {
            return own;
        }
        long age = SystemClock.elapsedRealtime() - pageAt;
        if (pageAt == 0 || age > PAGE_CLOCK_MS) {
            return new long[] { -1, 0, 1000 };
        }
        long pos = pagePos + (pagePaused ? 0 : Math.round(age * pageRate));
        return new long[] { pos, pagePaused ? 0 : 1, Math.round(pageRate * 1000) };
    }

    /** The speech kept on the video's clock: playing as it plays, at its rate, moved to it where it drifted */
    private void tick() {
        if (player == null) {
            return;
        }
        main.postDelayed(tick, TICK_MS);
        long[] clock = videoClock();
        boolean on = clock[0] >= 0 && clock[1] == 1;
        float rate = clock[2] / 1000f;
        if (player.getPlaybackParameters().speed != rate) {
            player.setPlaybackParameters(new PlaybackParameters(rate));
        }
        int state = player.getPlaybackState();
        long length = player.getDuration();
        boolean past = length != C.TIME_UNSET && clock[0] >= length;
        Job now = job;
        if (past != silent && now != null) {
            silent = past;
            tell(now, past ? "silent" : "speaking", null);
        }
        if (clock[0] < 0 || state == Player.STATE_IDLE || past) {
            player.setPlayWhenReady(false);
            return;
        }
        long time = SystemClock.elapsedRealtime();
        // (ended too: a video gone back from its end is spoken again)
        if ((state == Player.STATE_READY || state == Player.STATE_ENDED) && time - soughtAt > SEEK_GAP_MS
                && Math.abs(player.getCurrentPosition() - clock[0]) > DRIFT_MS) {
            player.seekTo(clock[0]);
            soughtAt = time;
        }
        player.setPlayWhenReady(on);
    }

    /** One translation: asked, its sound sent where it is asked for, waited for, played */
    private final class Job implements Runnable {
        final String id;
        final String title;
        final double duration;
        final String from;
        final String to;
        final float volume;
        final boolean chime;
        final String audio;
        final long audioLength;
        /** Started by the page's Automatically: a video Yandex hears in the language translated to is left as it is */
        final boolean auto;
        boolean lively;
        volatile boolean cancelled;

        Job(JSONObject o) {
            id = o.optString("id");
            title = o.optString("title");
            duration = o.optDouble("duration", 0);
            from = o.optString("from", "auto");
            to = o.optString("to", "ru");
            lively = o.optBoolean("lively");
            volume = (float) o.optDouble("volume", 1);
            chime = o.optBoolean("chime");
            JSONObject a = o.optJSONObject("audio");
            audio = a != null ? a.optString("url") : "";
            audioLength = a != null ? a.optLong("length") : 0;
            auto = o.optBoolean("auto");
        }

        @Override
        public void run() {
            try {
                translate();
            } catch (InterruptedException e) {
                // (cancelled, or the app is gone)
            } catch (RuntimeException | OutOfMemoryError e) {
                // (an answer nobody expected, or a sound too big for the device: no translation, the app goes on)
                Log.w(TAG, "voice-over failed", e);
                fail(this, "service", e.getMessage());
            }
        }

        private void translate() throws InterruptedException {
            long began = SystemClock.elapsedRealtime();
            boolean sent = false;
            boolean partial = false;
            // (the service had to make the translation, not had it ready: the ready sound as it starts)
            boolean waited = false;
            int failures = 0;
            String language = "";
            tell(this, "asking", null);
            while (!cancelled && SystemClock.elapsedRealtime() - began < WAIT_MS) {
                String token = lively ? account.token() : null;
                if (lively && token == null) {
                    // (signed out meanwhile: the standard voice)
                    lively = false;
                }
                Vot.Answer a;
                try {
                    a = vot.translate(id, duration, from, to, title, token);
                    failures = 0;
                } catch (Vot.Refused e) {
                    // (the account's token refused: the standard voice, which needs none)
                    if (lively && (e.status == 401 || e.status == 403)) {
                        Log.w(TAG, "lively voice refused: " + e.status);
                        lively = false;
                        continue;
                    }
                    vot.forget();
                    if (++failures > 3) {
                        fail(this, "service", "HTTP " + e.status);
                        return;
                    }
                    Thread.sleep(3000L * failures);
                    continue;
                } catch (IOException e) {
                    if (++failures > 3) {
                        fail(this, "network", e.getMessage());
                        return;
                    }
                    Thread.sleep(3000L * failures);
                    continue;
                }
                if (cancelled) {
                    return;
                }
                if (!a.language.isEmpty()) {
                    language = a.language;
                }
                // (by itself, and the video already in that language: nothing to translate; the page stops it)
                if (auto && sameLanguage(language, to)) {
                    try {
                        tell(this, "same", new JSONObject().put("language", language));
                    } catch (JSONException e) {
                        // (nothing to tell)
                    }
                    return;
                }
                switch (a.status) {
                    case Vot.FINISHED:
                        if (a.url.isEmpty()) {
                            fail(this, "service", a.message);
                            return;
                        }
                        String url = a.url;
                        boolean ring = chime && waited;
                        main.post(() -> play(this, url, ring));
                        // (always: one more choice of the player's Subtitles; shown at once where the page says so)
                        cues(language.isEmpty() ? from : language);
                        return;
                    case Vot.PART_CONTENT:
                        // (the first minutes are translated: they play, the rest is waited for)
                        if (!a.url.isEmpty() && !partial) {
                            partial = true;
                            String first = a.url;
                            boolean ringFirst = chime && waited;
                            main.post(() -> play(this, first, ringFirst));
                        }
                        waited = true;
                        Thread.sleep(waitFor(a.remaining) * 1000L);
                        break;
                    case Vot.WAITING:
                    case Vot.LONG_WAITING:
                        waited = true;
                        if (!partial) {
                            remaining(a.remaining);
                        }
                        Thread.sleep(waitFor(a.remaining) * 1000L);
                        break;
                    case Vot.AUDIO_REQUESTED:
                        waited = true;
                        if (sent) {
                            remaining(a.remaining);
                            Thread.sleep(waitFor(a.remaining) * 1000L);
                            break;
                        }
                        if (audio.isEmpty() || audioLength <= 0) {
                            fail(this, "sound", null);
                            return;
                        }
                        if (!send(a.id)) {
                            return;
                        }
                        sent = true;
                        break;
                    case Vot.SESSION_REQUIRED:
                        // (the lively voice wants a sign-in the service did not take: the standard one)
                        if (lively) {
                            lively = false;
                            continue;
                        }
                        fail(this, "account", a.message);
                        return;
                    default:
                        // (a lively voice the language cannot have: the standard one instead)
                        if (lively && a.message.toLowerCase().contains("обычная озвучка")) {
                            lively = false;
                            continue;
                        }
                        fail(this, "service", a.message);
                        return;
                }
            }
            if (!cancelled) {
                fail(this, "time", null);
            }
        }

        private void remaining(int s) {
            try {
                tell(this, "waiting", new JSONObject().put("remaining", s));
            } catch (JSONException e) {
                // (nothing to tell)
            }
        }

        /** The video's sound sent to the service in its pieces, each read from YouTube as it goes */
        private boolean send(String translation) throws InterruptedException {
            int all = (int) ((audioLength + Vot.MIN_PIECE - 1) / Vot.MIN_PIECE);
            String file = "random-web_abr-" + UUID.randomUUID();
            for (int i = 0; i < all && !cancelled; i++) {
                try {
                    tell(this, "sending", new JSONObject().put("done", i).put("all", all));
                } catch (JSONException e) {
                    // (nothing to tell)
                }
                long at = (long) i * Vot.MIN_PIECE;
                long end = Math.min(audioLength, at + Vot.MIN_PIECE);
                byte[] piece;
                try {
                    piece = Vot.sound(audio, at, end);
                } catch (Vot.Refused e) {
                    fail(this, "sound", "HTTP " + e.status);
                    return false;
                } catch (IOException e) {
                    fail(this, "network", e.getMessage());
                    return false;
                }
                for (int attempt = 1; ; attempt++) {
                    if (cancelled) {
                        return false;
                    }
                    try {
                        vot.upload(id, translation, file, i, all, piece);
                        break;
                    } catch (IOException e) {
                        if (attempt >= 4) {
                            fail(this, "network", e.getMessage());
                            return false;
                        }
                        Thread.sleep(1500L * attempt);
                    }
                }
            }
            return !cancelled;
        }

        /** The service's subtitles in the language translated to, told to the page (tried a few times: they come
         * a moment after the speech) */
        private void cues(String language) throws InterruptedException {
            for (int attempt = 0; attempt < 4 && !cancelled; attempt++) {
                try {
                    List<Vot.Subtitles> all = vot.subtitles(id, language);
                    String url = "";
                    for (Vot.Subtitles s : all) {
                        if (to.equals(s.translatedLanguage) && !s.translatedUrl.isEmpty()) {
                            url = s.translatedUrl;
                        } else if (url.isEmpty() && to.equals(s.language) && !s.url.isEmpty()) {
                            url = s.url;
                        }
                    }
                    if (!url.isEmpty()) {
                        JSONArray cues = vot.cues(url);
                        if (!cancelled && this == job) {
                            page.cues(id, cues.toString());
                        }
                        return;
                    }
                } catch (IOException e) {
                    Log.w(TAG, "subtitles", e);
                }
                Thread.sleep(15000);
            }
        }
    }

    /** How long to wait before asking again (s), as the service says it has left */
    private static int waitFor(int remaining) {
        return remaining <= 0 ? 10 : Math.max(5, Math.min(30, remaining));
    }
}
