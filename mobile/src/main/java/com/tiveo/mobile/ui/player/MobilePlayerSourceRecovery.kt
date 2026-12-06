package com.tiveo.mobile.ui

import com.tiveo.shared.core.media.StreamSource
import com.tiveo.shared.core.player.PlayerSourceRecoverySession

internal fun selectMobileRecoverySource(
    sourceRecoverySession: PlayerSourceRecoverySession,
    playableSources: List<StreamSource>,
    originalLanguage: String?,
    automaticRecoveryEnabled: Boolean,
): StreamSource? {
    return if (
        automaticRecoveryEnabled
    ) {
        sourceRecoverySession.next(
            rankedSources = playableSources,
            originalLanguage = originalLanguage,
        )
    } else {
        null
    }
}
