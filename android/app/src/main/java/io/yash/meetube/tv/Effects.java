// The sound effects of MeeTube TV's player (Settings › Playback, and the player's own menu): the TV's equalizer, with
// MeeTube's Bass boost beside its presets, and Spatial sound, a wider stereo made in the player's own audio chain. The page
// says what is chosen (window.MeeTubeVideo.effects); a change is heard at once. A failure here never stops the sound.
package io.yash.meetube.tv;

import android.media.MediaPlayer;
import android.media.audiofx.Equalizer;
import android.util.Log;

import androidx.media3.common.C;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.audio.BaseAudioProcessor;

import org.json.JSONArray;

import java.nio.ByteBuffer;

final class Effects {
    private static final String TAG = "MeeTube";
    /** The equalizer's choices besides the TV's presets (0, 1, 2...): none at all, and MeeTube's own curve */
    static final int OFF = -1;
    static final int BASS_BOOST = -2;
    /** Spatial sound's amounts: Off, Light, Wide */
    private static final float[] AMOUNTS = { 0f, 0.5f, 1f };
    /** Night mode's choices: Off, Low, Medium, High, the most a quiet sound is lifted, in dB */
    private static final float[] NIGHTS = { 0f, 6f, 10f, 15f };

    /** What is wanted (read on the audio thread too) */
    private volatile int wanted = OFF;
    private volatile float amount = 0f;
    private volatile float gain = 1f;
    private volatile float night = 0f;
    private Equalizer equalizer;
    private int session;

    void choose(int equalizerChoice, int spatialChoice, int boostPercent, int nightChoice) {
        wanted = equalizerChoice;
        gain = Math.max(100, Math.min(300, boostPercent)) / 100f;
        amount = AMOUNTS[Math.max(0, Math.min(AMOUNTS.length - 1, spatialChoice))];
        night = NIGHTS[Math.max(0, Math.min(NIGHTS.length - 1, nightChoice))];
    }

    /** Night mode's gain for a sound of this power (1: full scale; Boost's follows the peaks, ~10 dB over talk's average),
     * most dB at the most: none from -5 dB up (a loud scene stays as it is), half at -15 dB (a film's talk), all of it
     * from -25 dB down, none again from -65 dB down (hiss is not raised) */
    static float lift(float power, float most) {
        double db = 10 * Math.log10(Math.max(power, 1e-9f));
        double part = Math.min(1, Math.min((-5 - db) / 20, (db + 65) / 15));
        return part <= 0 ? 1f : (float) Math.pow(10, most * part / 20);
    }

    /** The player's audio session is another one (or the first): the equalizer goes onto it */
    synchronized void session(int id) {
        if (id == session) {
            return;
        }
        release();
        session = id;
        apply();
    }

    /** The equalizer as wanted: none at all for Off (not a flat one), else on the player's session */
    synchronized void apply() {
        if (wanted == OFF) {
            release();
            return;
        }
        // (never the global output session, 0: it would change every app's sound)
        if (session <= 0) {
            return;
        }
        try {
            if (equalizer == null) {
                equalizer = new Equalizer(0, session);
            }
            if (wanted == BASS_BOOST) {
                short[] range = equalizer.getBandLevelRange();
                for (short band = 0; band < equalizer.getNumberOfBands(); band++) {
                    int level = bass(equalizer.getCenterFreq(band) / 1000f);
                    equalizer.setBandLevel(band, (short) Math.max(range[0], Math.min(range[1], level)));
                }
            } else if (wanted < equalizer.getNumberOfPresets()) {
                equalizer.usePreset((short) wanted);
            }
            equalizer.setEnabled(true);
        } catch (RuntimeException | UnsatisfiedLinkError e) {
            // (a TV with no effect engine, or one that refuses this session)
            Log.w(TAG, "equalizer: " + e);
            release();
        }
    }

    synchronized void release() {
        if (equalizer != null) {
            try {
                equalizer.release();
            } catch (RuntimeException e) {
                Log.w(TAG, "equalizer release: " + e);
            }
            equalizer = null;
        }
    }

    private static String names;

    /** The TV's presets' names, as a JSON list ("[]": this TV has no equalizer), read once from a silent session of
     * its own */
    static synchronized String presets() {
        if (names != null) {
            return names;
        }
        Equalizer probe = null;
        MediaPlayer silent = new MediaPlayer();
        JSONArray list = new JSONArray();
        try {
            probe = new Equalizer(0, silent.getAudioSessionId());
            for (short i = 0; i < probe.getNumberOfPresets(); i++) {
                list.put(probe.getPresetName(i));
            }
        } catch (RuntimeException | UnsatisfiedLinkError e) {
            Log.w(TAG, "equalizer presets: " + e);
            list = new JSONArray();
        } finally {
            if (probe != null) {
                probe.release();
            }
            silent.release();
        }
        return names = list.toString();
    }

    /** MeeTube's Bass boost: +6 dB at 60 Hz, +4 at 150, +1 at 400, flat from 1 kHz, in millibels at hz */
    private static int bass(float hz) {
        float[] at = { 60, 150, 400, 1000 };
        int[] mb = { 600, 400, 100, 0 };
        if (hz <= at[0]) {
            return mb[0];
        }
        for (int i = 1; i < at.length; i++) {
            if (hz <= at[i]) {
                // (straight between the points on a log scale, as an ear hears it)
                double t = Math.log(hz / at[i - 1]) / Math.log(at[i] / at[i - 1]);
                return (int) Math.round(mb[i - 1] + t * (mb[i] - mb[i - 1]));
            }
        }
        return 0;
    }

    AudioProcessor spatial() {
        return new Spatial();
    }

    AudioProcessor boost() {
        return new Boost();
    }

    /** The volume boost (issue #59): every sample made louder, the loud peaks dipped in level so nothing clips (as
     * Spatial's): quiet talk gets the whole of it, a loud song little. A change glides in over ~50 ms. Any number of
     * channels, 16-bit; anything else passes by untouched (inactive). MeeTune has the same: MusicBoost.kt.
     * Night mode (meetube-tv issue #84) is here too, before the limit: quiet sound lifted by its level (lift), which
     * rises in ~5 ms and falls in ~400 ms, so the pauses between words do not pump */
    private final class Boost extends BaseAudioProcessor {
        private float now = 1f;
        private float glide;
        private float limit = 1f;
        private int hold;
        private int holdFrames;
        private float release;
        private float[] frame = new float[2];
        /** Night mode: the sound's power, how fast it follows, and the lift now and wanted (worked out each 64 frames) */
        private float power;
        private float rise;
        private float fall;
        private float lifted = 1f;
        private float lift = 1f;
        private float liftGlide;
        private int count;

        @Override
        protected AudioFormat onConfigure(AudioFormat format) {
            return format.encoding == C.ENCODING_PCM_16BIT ? format : AudioFormat.NOT_SET;
        }

        @Override
        protected void onFlush() {
            int rate = inputAudioFormat.sampleRate;
            rise = 1f - (float) Math.exp(-1.0 / (0.005 * rate));
            fall = 1f - (float) Math.exp(-1.0 / (0.4 * rate));
            liftGlide = 1f - (float) Math.exp(-1.0 / (0.01 * rate));
            power = 0f;
            lifted = lift = 1f;
            count = 0;
            glide = 1f - (float) Math.exp(-1.0 / (0.05 * rate));
            release = 1f - (float) Math.exp(-1.0 / (0.15 * rate));
            holdFrames = Math.round(0.03f * rate);
            hold = 0;
            limit = 1f;
            // (a start or a jump is at its level at once)
            now = gain;
            frame = new float[Math.max(1, inputAudioFormat.channelCount)];
        }

        @Override
        public void queueInput(ByteBuffer input) {
            int size = input.remaining();
            if (size == 0) {
                return;
            }
            ByteBuffer output = replaceOutputBuffer(size);
            float goal = gain;
            float most = night;
            if (goal == 1f && Math.abs(now - 1f) < 1e-3f && most == 0f && Math.abs(lifted - 1f) < 1e-3f) {
                now = 1f;
                lifted = 1f;
                output.put(input);
                output.flip();
                return;
            }
            int channels = frame.length;
            while (input.remaining() >= 2 * channels) {
                now += (goal - now) * glide;
                float peak = 0f;
                for (int c = 0; c < channels; c++) {
                    frame[c] = input.getShort() / 32768f;
                    peak = Math.max(peak, Math.abs(frame[c]));
                }
                float square = peak * peak;
                power += (square - power) * (square > power ? rise : fall);
                if (count++ % 64 == 0) {
                    lift = most == 0f ? 1f : lift(power, most);
                }
                lifted += (lift - lifted) * liftGlide;
                float loud = now * lifted;
                peak *= loud * limit;
                if (peak > 0.95f) {
                    limit *= 0.95f / peak;
                    hold = holdFrames;
                } else if (hold > 0) {
                    hold--;
                } else {
                    limit += (1f - limit) * release;
                }
                for (int c = 0; c < channels; c++) {
                    output.putShort((short) Math.round(Math.max(-1f, Math.min(1f, frame[c] * loud * limit)) * 32767f));
                }
            }
            output.flip();
        }
    }

    /** Spatial sound: the stereo difference made louder plus a dulled 15 ms crossfeed from the other side, at 0.82 to
     * make room, and loud peaks dipped in level so nothing clips. No head model: it is for speakers. A change glides in
     * over ~50 ms. Anything but 16-bit stereo passes by untouched (inactive), never an error that would stop the video */
    private final class Spatial extends BaseAudioProcessor {
        private float wet;
        private float glide;
        private float[] delayL = new float[1];
        private float[] delayR = new float[1];
        private int at;
        private float feedL;
        private float feedR;
        private float limit = 1f;
        private int hold;
        private int holdSamples;
        private float release;

        @Override
        protected AudioFormat onConfigure(AudioFormat format) {
            return format.channelCount == 2 && format.encoding == C.ENCODING_PCM_16BIT ? format : AudioFormat.NOT_SET;
        }

        @Override
        protected void onFlush() {
            int rate = inputAudioFormat.sampleRate;
            glide = 1f - (float) Math.exp(-1.0 / (0.05 * rate));
            delayL = new float[Math.max(1, Math.round(0.015f * rate))];
            delayR = new float[delayL.length];
            at = 0;
            feedL = feedR = 0f;
            limit = 1f;
            hold = 0;
            holdSamples = Math.round(0.03f * rate);
            release = 1f - (float) Math.exp(-1.0 / (0.15 * rate));
        }

        @Override
        public void queueInput(ByteBuffer input) {
            int size = input.remaining();
            if (size == 0) {
                return;
            }
            ByteBuffer output = replaceOutputBuffer(size);
            float goal = amount;
            if (goal == 0f && wet < 1e-4f) {
                wet = 0f;
                output.put(input);
                output.flip();
                return;
            }
            while (input.remaining() >= 4) {
                float l = input.getShort() / 32768f;
                float r = input.getShort() / 32768f;
                wet += (goal - wet) * glide;
                feedL += 0.3f * (delayR[at] - feedL);
                feedR += 0.3f * (delayL[at] - feedR);
                delayL[at] = l;
                delayR[at] = r;
                at = at + 1 == delayL.length ? 0 : at + 1;
                float m = (l + r) * 0.5f;
                float s = (l - r) * 1.25f;
                l += ((m + s + 0.2f * feedL) * 0.82f - l) * wet;
                r += ((m - s + 0.2f * feedR) * 0.82f - r) * wet;
                float peak = Math.max(Math.abs(l), Math.abs(r)) * limit;
                if (peak > 0.9f) {
                    limit *= 0.9f / peak;
                    hold = holdSamples;
                } else if (hold > 0) {
                    hold--;
                } else {
                    limit += (1f - limit) * release;
                }
                output.putShort((short) Math.round(Math.max(-1f, Math.min(1f, l * limit)) * 32767f));
                output.putShort((short) Math.round(Math.max(-1f, Math.min(1f, r * limit)) * 32767f));
            }
            output.flip();
        }
    }
}
