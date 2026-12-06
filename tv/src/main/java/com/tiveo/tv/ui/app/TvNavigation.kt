package com.tiveo.tv

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import com.tiveo.shared.core.media.EpisodeItem
import com.tiveo.shared.core.media.MediaItem
import com.tiveo.shared.core.search.MediaEntityTarget
import com.tiveo.shared.core.storage.LibraryPlaybackEntry

import com.tiveo.shared.core.diagnostics.PerformanceDiagnostics
import com.tiveo.tv.home.TiveoTopBarState
import com.tiveo.tv.ui.motion.TvMotionGroup
import com.tiveo.tv.ui.motion.TvMotionStyle
import com.tiveo.tv.ui.motion.TvMotionTuning

internal enum class TvRoute {
    STARTUP,
    HOME,
    SEARCH,
    LIBRARY,
    SETTINGS,
    DNA,
    PROFILE,
    DETAIL,
    ENTITY_RESULTS,
    COLLECTION_FOLDER,
    SOURCE,
    PLAYER,
}

private data class TvEntityReturnDetailState(
    val media: MediaItem,
    val libraryEntry: LibraryPlaybackEntry?,
    val episode: EpisodeItem?,
    val initialPositionMs: Long,
    val backStack: List<MediaItem>,
    val returnRoute: TvRoute,
)

internal val TvRoute.topBarTab: String?
    get() = when (this) {
        TvRoute.HOME -> "Home"
        TvRoute.SEARCH -> "Search"
        TvRoute.LIBRARY -> "Library"
        TvRoute.SETTINGS -> "Settings"
        else -> null
    }

internal val retainedDetailParentRoutes = setOf(
    TvRoute.HOME,
    TvRoute.SEARCH,
    TvRoute.LIBRARY,
    TvRoute.ENTITY_RESULTS,
    TvRoute.COLLECTION_FOLDER,
)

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
    private var entityReturnDetailState by mutableStateOf<TvEntityReturnDetailState?>(null)
    val profileReturnRouteState = mutableStateOf(TvRoute.HOME)
    val profilePickerOpenedFromAppState = mutableStateOf(false)
    val profilePickerManageOnOpenState = mutableStateOf(false)
    val dnaReturnRouteState = mutableStateOf(TvRoute.HOME)

    private var route by routeState
    private var detailMotionClosing by detailMotionClosingState
    private var selectedMedia by selectedMediaState
    private var selectedEntityTarget by selectedEntityTargetState
    private var selectedLibraryEntry by selectedLibraryEntryState
    private var selectedEpisode by selectedEpisodeState
    private var initialPositionMs by initialPositionMsState
    private var detailBackStack by detailBackStackState
    private var detailReturnRoute by detailReturnRouteState
    private var detailReturnedFromSource by detailReturnedFromSourceState
    private var detailParentRevealTraceToken by detailParentRevealTraceTokenState
    private var detailParentRevealRoute by detailParentRevealRouteState
    private var profileReturnRoute by profileReturnRouteState
    private var profilePickerOpenedFromApp by profilePickerOpenedFromAppState
    private var profilePickerManageOnOpen by profilePickerManageOnOpenState
    private var dnaReturnRoute by dnaReturnRouteState

    fun navigate(label: String) {
        if (route.topBarTab == label) return
        if (label == "Search") PerformanceDiagnostics.captureRuntimeEvent("SEARCH_TAB_PRESS")
        route = when (label) {
            "Home" -> TvRoute.HOME
            "Search" -> TvRoute.SEARCH
            "Library" -> TvRoute.LIBRARY
            "Settings" -> TvRoute.SETTINGS
            else -> route
        }
    }

    fun returnFromTab(destination: TvRoute, topBar: TiveoTopBarState) {
        val navigationHadFocus = topBar.hasFocus
        route = destination
        if (navigationHadFocus) destination.topBarTab?.let(topBar::focus)
    }

    fun openDna(from: TvRoute) {
        dnaReturnRoute = from
        route = TvRoute.DNA
    }

    fun openProfilePicker(from: TvRoute, manage: Boolean = false) {
        profileReturnRoute = from
        profilePickerManageOnOpen = manage
        profilePickerOpenedFromApp = true
        route = TvRoute.PROFILE
    }

    fun openDetail(media: MediaItem, from: TvRoute) {
        detailReturnedFromSource = false
        selectedEntityTarget = null
        entityReturnDetailState = null
        selectedMedia = media
        selectedLibraryEntry = null
        selectedEpisode = null
        initialPositionMs = 0L
        detailBackStack = emptyList()
        detailReturnRoute = from
        route = TvRoute.DETAIL
    }

    fun openPlaybackDetail(entry: LibraryPlaybackEntry, from: TvRoute) {
        detailReturnedFromSource = false
        selectedEntityTarget = null
        entityReturnDetailState = null
        selectedMedia = entry.media
        selectedLibraryEntry = entry
        selectedEpisode = null
        initialPositionMs = 0L
        detailBackStack = emptyList()
        detailReturnRoute = from
        route = TvRoute.DETAIL
    }

    fun openEntityResults(target: MediaEntityTarget) {
        val media = selectedMedia ?: return
        entityReturnDetailState = TvEntityReturnDetailState(
            media = media,
            libraryEntry = selectedLibraryEntry,
            episode = selectedEpisode,
            initialPositionMs = initialPositionMs,
            backStack = detailBackStack,
            returnRoute = detailReturnRoute,
        )
        selectedEntityTarget = target
        route = TvRoute.ENTITY_RESULTS
    }

    fun closeEntityResults() {
        val previous = entityReturnDetailState
        selectedEntityTarget = null
        entityReturnDetailState = null
        if (previous == null) {
            route = TvRoute.DETAIL
            return
        }
        selectedMedia = previous.media
        selectedLibraryEntry = previous.libraryEntry
        selectedEpisode = previous.episode
        initialPositionMs = previous.initialPositionMs
        detailBackStack = previous.backStack
        detailReturnRoute = previous.returnRoute
        route = TvRoute.DETAIL
    }

    fun openDetailFromEntityResults(media: MediaItem) {
        detailReturnedFromSource = false
        selectedMedia = media
        selectedLibraryEntry = null
        selectedEpisode = null
        initialPositionMs = 0L
        detailBackStack = emptyList()
        detailReturnRoute = TvRoute.ENTITY_RESULTS
        route = TvRoute.DETAIL
    }

    fun finishCloseDetail() {
        detailMotionClosing = false
        val previous = detailBackStack.lastOrNull()
        if (previous != null) {
            PerformanceDiagnostics.captureRuntimeEvent(
                "DETAIL_BACK_RELATED remaining=${detailBackStack.size - 1}",
            )
            detailBackStack = detailBackStack.dropLast(1)
            selectedMedia = previous
            selectedLibraryEntry = null
            selectedEpisode = null
            initialPositionMs = 0L
        } else {
            val returnRoute = detailReturnRoute
            val retainedParent = returnRoute in retainedDetailParentRoutes && !detailReturnedFromSource
            PerformanceDiagnostics.captureRuntimeEvent(
                "DETAIL_BACK_REQUEST retainedParent=$retainedParent parent=${returnRoute.name}",
            )
            // Detach the heavy Detail payload in the same snapshot as the route
            // change. Browsing parents stay composed underneath Details, so Back
            // reveals the existing parent instead of rebuilding its grid/tree.
            selectedMedia = null
            selectedLibraryEntry = null
            selectedEpisode = null
            initialPositionMs = 0L
            detailReturnedFromSource = false
            route = returnRoute
            PerformanceDiagnostics.captureRuntimeEvent(
                "DETAIL_ROUTE_RETURN target=${returnRoute.name} retainedParent=$retainedParent",
            )
            if (retainedParent) {
                detailParentRevealRoute = returnRoute
                detailParentRevealTraceToken += 1
            }
        }
    }

    fun closeDetail() {
        if (detailMotionClosing) return
        val tunedRetainedBack = detailBackStack.isEmpty() &&
            detailReturnRoute in retainedDetailParentRoutes && !detailReturnedFromSource &&
            TvMotionTuning.active(TvMotionGroup.BACK) && !TvMotionTuning.reduceMotion &&
            TvMotionTuning.get(TvMotionGroup.BACK).style != TvMotionStyle.NONE
        if (tunedRetainedBack) detailMotionClosing = true else finishCloseDetail()
    }
}
