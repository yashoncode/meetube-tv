package com.liskovsoft.smartyoutubetv2.common.exoplayer.other;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * When the words YouTube's automatic subtitles censor ("[ __ ]") are said, from the subtitles in json3 format, which times each word.
 */
public final class CensoredWords {
    private static final Pattern MARKER = Pattern.compile("\\[[\\s\\u00A0]*__[\\s\\u00A0]*]");
    // The speech recognition's times are a little off
    private static final long LEAD_MS = 150;
    private static final long TRAIL_MS = 100;
    // A word ends where the next one starts: before a pause that's seconds later
    private static final long MAX_WORD_MS = 1_000;

    public static class Range {
        public final long startMs;
        public final long endMs;

        Range(long startMs, long endMs) {
            this.startMs = startMs;
            this.endMs = endMs;
        }
    }

    private CensoredWords() {
    }

    public static List<Range> findRanges(String json3) throws JSONException {
        List<Range> words = new ArrayList<>();
        JSONArray events = new JSONObject(json3).optJSONArray("events");

        for (int i = 0; events != null && i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            JSONArray segs = event != null ? event.optJSONArray("segs") : null;

            for (int j = 0; segs != null && j < segs.length(); j++) {
                JSONObject seg = segs.optJSONObject(j);

                if (seg == null || !MARKER.matcher(seg.optString("utf8")).find()) {
                    continue;
                }

                long lineStartMs = event.optLong("tStartMs");
                long startMs = lineStartMs + seg.optLong("tOffsetMs");
                JSONObject next = segs.optJSONObject(j + 1);
                long endMs = lineStartMs + (next != null ? next.optLong("tOffsetMs") : event.optLong("dDurationMs"));

                words.add(new Range(Math.max(0, startMs - LEAD_MS), Math.min(Math.max(endMs, startMs), startMs + MAX_WORD_MS) + TRAIL_MS));
            }
        }

        return words;
    }
}
