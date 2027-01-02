package com.liskovsoft.smartyoutubetv2.common.app.models.playback.controllers;

import androidx.annotation.Nullable;

import com.liskovsoft.mediaserviceinterfaces.data.MediaItemFormatInfo;
import com.liskovsoft.mediaserviceinterfaces.data.MediaSubtitle;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.sharedutils.mylogger.Log;
import com.liskovsoft.sharedutils.okhttp.OkHttpManager;
import com.liskovsoft.sharedutils.querystringparser.UrlQueryString;
import com.liskovsoft.sharedutils.querystringparser.UrlQueryStringFactory;
import com.liskovsoft.sharedutils.rx.RxHelper;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.BasePlayerController;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.other.CensoredWords;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.other.CensoredWords.Range;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.selector.FormatItem;
import com.liskovsoft.smartyoutubetv2.common.prefs.PlayerExtrasData;
import com.liskovsoft.smartyoutubetv2.common.prefs.common.DataChangeBase.OnDataChange;

import java.io.IOException;
import java.util.List;

import io.reactivex.disposables.Disposable;
import okhttp3.Response;

/**
 * Mutes the words YouTube's automatic subtitles censor (see PlayerExtrasData). They're fetched apart from the subtitles shown, so it
 * works with subtitles off. A video without automatic subtitles, and a live stream, plays as it is.
 */
public class CensoredWordsController extends BasePlayerController implements OnDataChange {
    private static final String TAG = CensoredWordsController.class.getSimpleName();
    private PlayerExtrasData mData;
    private String mVideoId;
    private String mSubtitleUrl;
    // Of mVideoId, null until fetched
    private List<Range> mRanges;
    private Disposable mAction;
    // The times are the original audio's
    private boolean mIsDubbed;

    @Override
    public void onInit() {
        mData = PlayerExtrasData.instance(getContext());
        mData.setOnChange(this);
    }

    /**
     * Call before the player opens the video
     */
    public void onFormatInfo(Video video, MediaItemFormatInfo formatInfo) {
        if (!Helpers.equals(mVideoId, video.videoId)) {
            RxHelper.disposeActions(mAction);
            mVideoId = video.videoId;
            mRanges = null;
        }

        mSubtitleUrl = formatInfo.isLive() ? null : findSubtitleUrl(formatInfo.getSubtitles());
        loadRanges();
    }

    @Override
    public void onVideoLoaded(Video item) {
        applyRanges(); // dropped when the player opened it
    }

    @Override
    public void onTrackChanged(FormatItem track) {
        if (track != null && track.getType() == FormatItem.TYPE_AUDIO) {
            mIsDubbed = Helpers.contains(track.getLanguage(), "dubbed"); // e.g. "de (dubbed-auto)"
            applyRanges();
        }
    }

    @Override
    public void onDataChange() {
        loadRanges();
        applyRanges();
    }

    private void loadRanges() {
        if (!mData.isMuteCensoredEnabled() || mSubtitleUrl == null || mRanges != null || RxHelper.isAnyActionRunning(mAction)) {
            return;
        }

        String url = mSubtitleUrl;

        mAction = RxHelper.fromCallable(() -> fetchRanges(url))
                .subscribe(ranges -> {
                    mRanges = ranges;
                    applyRanges();
                }, error -> Log.e(TAG, "Can't load the automatic subtitles: %s", error.getMessage()));
    }

    private void applyRanges() {
        if (getPlayer() == null) {
            return;
        }

        if (!mData.isMuteCensoredEnabled() || mIsDubbed) {
            getPlayer().setMuteRanges(null);
        } else if (getVideo() != null && Helpers.equals(getVideo().videoId, mVideoId)) { // else the previous one may still play
            getPlayer().setMuteRanges(mRanges);
        }
    }

    private static List<Range> fetchRanges(String url) throws Exception {
        try (Response response = OkHttpManager.instance().doGetRequest(url)) {
            if (response == null || !response.isSuccessful() || response.body() == null) {
                throw new IOException("HTTP " + (response != null ? response.code() : "no answer"));
            }

            return CensoredWords.findRanges(response.body().string());
        }
    }

    /**
     * The automatic subtitles of the video's own language: not a translation nor those of a dub
     */
    @Nullable
    private static String findSubtitleUrl(@Nullable List<MediaSubtitle> subtitles) {
        if (subtitles != null) {
            for (MediaSubtitle subtitle : subtitles) {
                String url = subtitle.getBaseUrl();

                if ("asr".equals(subtitle.getType()) && url != null && !url.contains("tlang=") && !url.contains("variant=timing-optimized")) {
                    UrlQueryString query = UrlQueryStringFactory.parse(url);
                    query.set("fmt", "json3");
                    return query.toString();
                }
            }
        }

        return null;
    }
}
