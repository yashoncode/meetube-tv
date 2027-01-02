package com.liskovsoft.smartyoutubetv2.common.prefs;

import android.annotation.SuppressLint;
import android.content.Context;

import com.liskovsoft.smartyoutubetv2.common.prefs.common.DataSaverBase;

/**
 * The player's switches of MeeTube's own. Apart from PlayerTweaksData, whose list grows at its end with each update of the base.
 */
public class PlayerExtrasData extends DataSaverBase {
    // Saved by index: don't change
    private static final int AUTO_CHAPTERS = 0;
    private static final int AUTO_DUBS = 1;
    private static final int MUTE_CENSORED = 2;
    @SuppressLint("StaticFieldLeak")
    private static PlayerExtrasData sInstance;

    private PlayerExtrasData(Context context) {
        super(context, true);
    }

    public static synchronized PlayerExtrasData instance(Context context) {
        if (sInstance == null) {
            sInstance = new PlayerExtrasData(context.getApplicationContext());
        }

        return sInstance;
    }

    /** The chapters YouTube makes by itself show. The creator's always do. */
    public boolean isAutoChaptersEnabled() {
        return getBoolean(AUTO_CHAPTERS, true);
    }

    public void setAutoChaptersEnabled(boolean enable) {
        setBoolean(AUTO_CHAPTERS, enable);
    }

    /** The dubs YouTube makes by itself play for the audio language. The creator's always do. */
    public boolean isAutoDubsEnabled() {
        return getBoolean(AUTO_DUBS, true);
    }

    public void setAutoDubsEnabled(boolean enable) {
        setBoolean(AUTO_DUBS, enable);
    }

    /** See CensoredWordsController */
    public boolean isMuteCensoredEnabled() {
        return getBoolean(MUTE_CENSORED, false);
    }

    public void setMuteCensoredEnabled(boolean enable) {
        setBoolean(MUTE_CENSORED, enable);
    }
}
