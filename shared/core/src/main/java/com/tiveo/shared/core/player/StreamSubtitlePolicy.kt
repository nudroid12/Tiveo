package com.tiveo.shared.core.player

import com.tiveo.shared.core.media.StreamSource
import com.tiveo.shared.core.media.SubtitleTrack

/** Shares sidecars only within the current episode discovery result. */
object StreamSubtitlePolicy {
    /** No global storage: each episode uses its own discovered sources.
     * Caller places fresh sources first to retain current sidecar credentials.
     */
    fun forEpisode(sources: List<StreamSource>, addonTracks: List<SubtitleTrack>): List<SubtitleTrack> =
        (sources.flatMap { it.subtitles } + addonTracks).distinctBy { it.url }


    fun forPlayback(source: StreamSource, addonTracks: List<SubtitleTrack>): List<SubtitleTrack> =
        (source.subtitles + addonTracks).distinctBy { it.url }
}
