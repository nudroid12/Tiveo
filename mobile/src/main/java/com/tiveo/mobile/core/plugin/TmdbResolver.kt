package com.tiveo.mobile.core.plugin

import com.tiveo.mobile.core.model.MediaItem
import com.tiveo.shared.core.plugin.TmdbResolver as SharedTmdbResolver

/** Mobile compatibility facade. TMDB ID resolution now lives in shared/core. */
object TmdbResolver {
    suspend fun resolve(
        media: MediaItem,
        apiKey: String,
    ): String? =
        SharedTmdbResolver.resolve(
            rawId = media.id,
            mediaType = media.type,
            apiKey = apiKey,
            knownTmdbId = media.tmdbId,
        )
}
