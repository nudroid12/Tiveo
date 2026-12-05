package com.tiveo.tv.core

import com.tiveo.shared.core.detail.DetailUpstreamPolicy
import com.tiveo.shared.core.media.MediaItem

internal suspend fun TvRuntime.prepareDetailForCore(item: MediaItem): MediaItem =
    DetailUpstreamPolicy.prepareForCore(
        item = item,
        tmdbApiKey = pluginStore.tmdbApiKey(),
    )

internal suspend fun TvRuntime.loadCoreDetail(item: MediaItem): MediaItem =
    DetailUpstreamPolicy.normalizeSeriesEpisodes(
        engine.loadMeta(item)
    )

internal suspend fun TvRuntime.enrichDetailTmdb(item: MediaItem): MediaItem =
    DetailUpstreamPolicy.enrichTmdb(
        media = item,
        tmdbApiKey = pluginStore.tmdbApiKey(),
        metadataEnabled = settingsStore.tmdbMetadataEnrichmentEnabled(),
        artworkEnabled = settingsStore.tmdbArtworkEnrichmentEnabled(),
    )

internal suspend fun TvRuntime.enrichDetailRichDetails(item: MediaItem): MediaItem =
    DetailUpstreamPolicy.enrichRichDetails(
        media = item,
        tmdbApiKey = pluginStore.tmdbApiKey(),
        enabled = settingsStore.tmdbMetadataEnrichmentEnabled(),
    )
