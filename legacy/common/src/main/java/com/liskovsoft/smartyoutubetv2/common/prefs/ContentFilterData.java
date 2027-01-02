package com.liskovsoft.smartyoutubetv2.common.prefs;

import android.annotation.SuppressLint;
import android.content.Context;

import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.smartyoutubetv2.common.prefs.AppPrefs.ProfileChangeListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Hides videos by words in the title, by length, or by the views and the age on the card.
 */
public class ContentFilterData implements ProfileChangeListener {
    private static final String CONTENT_FILTER_DATA = "content_filter_data";
    // English cards only, e.g. "1.2M views • 3 years ago", "No views", "18 lakh views". A no-break space may be between the words.
    private static final Pattern VIEWS = Pattern.compile("(?i)(?<![\\w.,])(no|\\d[\\d,]*(?:\\.\\d+)?)[\\s\\u00A0]*([kmb]|lakh|crore)?[\\s\\u00A0]+views?\\b");
    private static final Pattern AGE = Pattern.compile("(?i)\\b(\\d{1,4})[\\s\\u00A0]+(second|minute|hour|day|week|month|year)s?[\\s\\u00A0]+ago\\b");
    @SuppressLint("StaticFieldLeak")
    private static ContentFilterData sInstance;
    private final AppPrefs mPrefs;
    private String mWords;
    private String[] mWordList;
    private int mMinMinutes;
    private int mMaxMinutes;
    private int mMinViews;
    private int mMaxDays;

    private ContentFilterData(Context context) {
        mPrefs = AppPrefs.instance(context);
        mPrefs.addListener(this);
        restoreState();
    }

    public static ContentFilterData instance(Context context) {
        if (sInstance == null) {
            sInstance = new ContentFilterData(context.getApplicationContext());
        }

        return sInstance;
    }

    /** Comma separated, as typed */
    public String getWords() {
        return mWords;
    }

    public void setWords(String words) {
        mWords = words;
        parseWords();
        persistState();
    }

    public int getMinMinutes() {
        return mMinMinutes;
    }

    public void setMinMinutes(int minutes) {
        mMinMinutes = minutes;
        persistState();
    }

    public int getMaxMinutes() {
        return mMaxMinutes;
    }

    public void setMaxMinutes(int minutes) {
        mMaxMinutes = minutes;
        persistState();
    }

    public int getMinViews() {
        return mMinViews;
    }

    public void setMinViews(int views) {
        mMinViews = views;
        persistState();
    }

    public int getMaxDays() {
        return mMaxDays;
    }

    public void setMaxDays(int days) {
        mMaxDays = days;
        persistState();
    }

    /**
     * @param info the card's second line. A card that doesn't tell its views or its age (live, another language) stays.
     */
    public boolean isInfoHidden(CharSequence info) {
        if (info == null || (mMinViews == 0 && mMaxDays == 0)) {
            return false;
        }

        long views = mMinViews > 0 ? parseViews(info) : -1;
        int days = mMaxDays > 0 ? parseDays(info) : -1;

        return (views != -1 && views < mMinViews) || (days != -1 && days >= mMaxDays);
    }

    static long parseViews(CharSequence info) {
        Matcher matcher = VIEWS.matcher(info);

        if (!matcher.find()) {
            return -1;
        }

        if (matcher.group(1).equalsIgnoreCase("no")) {
            return 0;
        }

        double count = Double.parseDouble(matcher.group(1).replace(",", ""));
        String unit = matcher.group(2) != null ? matcher.group(2).toLowerCase(Locale.ROOT) : "";

        switch (unit) {
            case "k":
                return Math.round(count * 1_000);
            case "lakh":
                return Math.round(count * 100_000);
            case "m":
                return Math.round(count * 1_000_000);
            case "crore":
                return Math.round(count * 10_000_000);
            case "b":
                return Math.round(count * 1_000_000_000);
            default:
                return Math.round(count);
        }
    }

    static int parseDays(CharSequence info) {
        Matcher matcher = AGE.matcher(info);

        if (!matcher.find()) {
            return -1;
        }

        int count = Integer.parseInt(matcher.group(1));

        switch (matcher.group(2).toLowerCase(Locale.ROOT)) {
            case "day":
                return count;
            case "week":
                return count * 7;
            case "month":
                return count * 30;
            case "year":
                return count * 365;
            default:
                return 0;
        }
    }

    /**
     * @param durationMs zero or less if unknown (live, channel, playlist): the length limits don't apply
     */
    public boolean isHidden(String title, long durationMs) {
        if (durationMs > 0 && ((mMinMinutes > 0 && durationMs < mMinMinutes * 60_000L)
                || (mMaxMinutes > 0 && durationMs > mMaxMinutes * 60_000L))) {
            return true;
        }

        if (title == null || mWordList.length == 0) {
            return false;
        }

        String lower = title.toLowerCase(Locale.ROOT);

        for (String word : mWordList) {
            if (lower.contains(word)) {
                return true;
            }
        }

        return false;
    }

    private void parseWords() {
        List<String> words = new ArrayList<>();

        if (mWords != null) {
            for (String word : mWords.split(",")) {
                if (!word.trim().isEmpty()) {
                    words.add(word.trim().toLowerCase(Locale.ROOT));
                }
            }
        }

        mWordList = words.toArray(new String[0]);
    }

    private void persistState() {
        // The words don't go first: mergeData loses the delimiter after an empty first value
        mPrefs.setProfileData(CONTENT_FILTER_DATA, Helpers.mergeData(mMinMinutes, mMaxMinutes, mWords, mMinViews, mMaxDays));
    }

    private void restoreState() {
        String[] split = Helpers.splitData(mPrefs.getProfileData(CONTENT_FILTER_DATA));

        mMinMinutes = Helpers.parseInt(split, 0, 0);
        mMaxMinutes = Helpers.parseInt(split, 1, 0);
        mWords = Helpers.parseStr(split, 2);
        mMinViews = Helpers.parseInt(split, 3, 0);
        mMaxDays = Helpers.parseInt(split, 4, 0);
        parseWords();
    }

    @Override
    public void onProfileChanged() {
        restoreState();
    }
}
