package com.liskovsoft.smartyoutubetv2.common.exoplayer.other;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.google.android.exoplayer2.PlayerMessage;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.other.CensoredWords.Range;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns the sound off during the given ranges of the video. The player tells when it plays each start and end, so they're kept at
 * any speed, and again after a seek back. The sound is always set from the position: ranges may overlap, a seek may land in one.
 */
public class RangeMuter implements PlayerMessage.Target {
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final List<PlayerMessage> mMessages = new ArrayList<>();
    private final Listener mListener;
    private SimpleExoPlayer mPlayer;
    private List<Range> mRanges;
    private boolean mIsMuted;

    public interface Listener {
        void onMuteChanged(boolean muted);
    }

    public RangeMuter(Listener listener) {
        mListener = listener;
    }

    public void setPlayer(@Nullable SimpleExoPlayer player) {
        setRanges(null);
        mPlayer = player;
    }

    /**
     * @param ranges of the video the player has. None once another one opens.
     */
    public void setRanges(@Nullable List<Range> ranges) {
        for (PlayerMessage message : mMessages) {
            message.cancel();
        }

        mMessages.clear();
        mRanges = ranges;

        if (mPlayer != null && ranges != null) {
            for (Range range : ranges) {
                send(range.startMs);
                send(range.endMs);
            }
        }

        update(mPlayer != null ? mPlayer.getCurrentPosition() : 0);
    }

    /**
     * Call on every jump of the position
     */
    public void onSeek() {
        update(mPlayer != null ? mPlayer.getCurrentPosition() : 0);
    }

    @Override
    public void handleMessage(int messageType, @Nullable Object payload) {
        // The position reached, not the player's, which may be a few ms before it
        update(payload != null ? (Long) payload : 0);
    }

    private void send(long positionMs) {
        mMessages.add(mPlayer.createMessage(this)
                .setPayload(positionMs)
                .setPosition(positionMs)
                .setHandler(mHandler)
                .setDeleteAfterDelivery(false)
                .send());
    }

    private void update(long positionMs) {
        boolean muted = false;

        if (mPlayer != null && mRanges != null) {
            for (Range range : mRanges) {
                muted |= positionMs >= range.startMs && positionMs < range.endMs;
            }
        }

        if (mIsMuted != muted) {
            mIsMuted = muted;
            mListener.onMuteChanged(muted);
        }
    }
}
