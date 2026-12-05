package com.tiveo.tv.detail

import com.tiveo.shared.core.detail.DetailSupplementalClient
import com.tiveo.shared.core.detail.DetailSupplementalInfo
import com.tiveo.shared.core.media.MediaItem

internal typealias TvDetailVueoExtras = DetailSupplementalInfo

internal suspend fun loadTvDetailVueoExtras(media: MediaItem, tmdbApiKey: String): TvDetailVueoExtras =
    DetailSupplementalClient.load(media, tmdbApiKey)
