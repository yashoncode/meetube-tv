package com.liskovsoft.youtubeapi.browse.v2.gen

import com.liskovsoft.youtubeapi.common.models.gen.ItemWrapper
import com.liskovsoft.youtubeapi.common.models.gen.getBrowseId
import com.liskovsoft.youtubeapi.common.models.gen.getText

/**
 * MEETUBE: YouTube Music's Charts page: rows of charts (playlists), then the top artists
 */
internal data class ChartsResult(
    val contents: Contents?
) {
    data class Contents(val singleColumnBrowseResultsRenderer: Column?)
    data class Column(val tabs: List<Tab?>?)
    data class Tab(val tabRenderer: TabRenderer?)
    data class TabRenderer(val content: Content?)
    data class Content(val sectionListRenderer: SectionList?)
    data class SectionList(val contents: List<Section?>?)
    data class Section(val musicCarouselShelfRenderer: Carousel?)
    data class Carousel(val contents: List<ItemWrapper?>?)
}

private const val MAX_CHARTS = 8 // each is one request

internal fun ChartsResult.getCharts(): List<Pair<String, String?>>? =
    contents?.singleColumnBrowseResultsRenderer?.tabs?.firstOrNull()?.tabRenderer?.content?.sectionListRenderer?.contents
        ?.flatMap { it?.musicCarouselShelfRenderer?.contents ?: emptyList() }
        ?.mapNotNull { it?.musicTwoRowItemRenderer }
        ?.mapNotNull { item ->
            // Playlists only (artists are channels)
            item.navigationEndpoint?.getBrowseId()?.takeIf { it.startsWith("VL") }?.let { Pair(it, item.title?.getText()) }
        }
        ?.distinctBy { it.first }
        ?.take(MAX_CHARTS)
