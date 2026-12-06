package com.tiveo.tv

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import com.tiveo.shared.core.media.EpisodeItem
import com.tiveo.shared.core.media.MediaItem
import com.tiveo.shared.core.search.MediaEntityTarget
import com.tiveo.shared.core.storage.LibraryPlaybackEntry

internal class TvNavigation {
    val routeState = mutableStateOf(TvRoute.STARTUP)
    val detailMotionClosingState = mutableStateOf(false)
    val selectedMediaState = mutableStateOf<MediaItem?>(null)
    val selectedEntityTargetState = mutableStateOf<MediaEntityTarget?>(null)
    val selectedLibraryEntryState = mutableStateOf<LibraryPlaybackEntry?>(null)
    val selectedEpisodeState = mutableStateOf<EpisodeItem?>(null)
    val initialPositionMsState = mutableLongStateOf(0L)
    val detailBackStackState = mutableStateOf<List<MediaItem>>(emptyList())
    val detailReturnRouteState = mutableStateOf(TvRoute.HOME)
    val sourceReturnRouteState = mutableStateOf(TvRoute.DETAIL)
    val detailReturnedFromSourceState = mutableStateOf(false)
    val playerReturnRouteState = mutableStateOf(TvRoute.SOURCE)
    val detailParentRevealTraceTokenState = mutableIntStateOf(0)
    val detailParentRevealRouteState = mutableStateOf<TvRoute?>(null)
}
