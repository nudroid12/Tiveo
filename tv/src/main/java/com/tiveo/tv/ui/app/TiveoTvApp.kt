package com.tiveo.tv

import com.tiveo.shared.ui.appearance.AppAppearance

import com.tiveo.tv.ui.TvPosterGridReveal
import com.tiveo.tv.ui.motion.*
import com.tiveo.shared.core.diagnostics.AppCrashReport
import com.tiveo.tv.settings.TvRuntimeDiagnosticsDialog
import com.tiveo.shared.core.diagnostics.CrashReportStore
import com.tiveo.shared.core.diagnostics.RuntimeDiagnostics
import com.tiveo.shared.core.diagnostics.PerformanceDiagnostics

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.collect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.tiveo.shared.core.media.EpisodeItem
import com.tiveo.shared.core.media.MediaItem
import com.tiveo.shared.core.media.StreamSource
import com.tiveo.shared.core.search.MediaEntityTarget
import com.tiveo.shared.core.storage.LibraryPlaybackEntry
import com.tiveo.tv.core.TvRuntime
import com.tiveo.tv.detail.TvDetailScreen
import com.tiveo.tv.home.TiveoTopBar
import com.tiveo.tv.home.TiveoTopBarState
import com.tiveo.tv.home.TvHomeFocusMemory
import com.tiveo.tv.home.TvHomeScreen
import com.tiveo.tv.home.rememberTvHomeRetainedState
import com.tiveo.tv.library.TvLibraryScreen
import com.tiveo.tv.player.TvPlayerScreen
import com.tiveo.tv.player.TvEpisodeSwitchOverlay
import com.tiveo.tv.profile.TvProfilePickerScreen
import com.tiveo.tv.profile.TvUserDnaScreen
import com.tiveo.tv.search.TvSearchScreen
import com.tiveo.tv.search.TvSearchSession
import com.tiveo.tv.search.TvEntityResultsScreen
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import com.tiveo.tv.settings.TvSettingsScreen
import com.tiveo.tv.source.TvSourceScreen
import com.tiveo.tv.ui.LocalTvModalFocusHost
import com.tiveo.tv.ui.TvModalFocusHost
import com.tiveo.tv.ui.TvDesign
import com.tiveo.tv.ui.motion.tvImmediateCut
import com.tiveo.tv.ui.motion.tvPlayerFadeThrough
import com.tiveo.tv.ui.motion.tvScreenBackTransition
import com.tiveo.tv.ui.motion.tvScreenFadeThrough
import com.tiveo.tv.ui.motion.tvTabCrossTransition
import com.tiveo.tv.update.TvUpdatePrompt
import com.tiveo.tv.update.TvUpdateRelease
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

private val TvRoute.topBarTab: String?
    get() = when (this) {
        TvRoute.HOME -> "Home"
        TvRoute.SEARCH -> "Search"
        TvRoute.LIBRARY -> "Library"
        TvRoute.SETTINGS -> "Settings"
        else -> null
    }

private val retainedDetailParentRoutes = setOf(
    TvRoute.HOME,
    TvRoute.SEARCH,
    TvRoute.LIBRARY,
    TvRoute.ENTITY_RESULTS,
    TvRoute.COLLECTION_FOLDER,
)

@Composable
fun TiveoTvApp(
    onExit: () -> Unit = {},
    channelLink: String? = null,
    onChannelConsumed: (String) -> Unit = {},
    watchNextMediaKey: String? = null,
    onWatchNextConsumed: (String) -> Unit = {},
) {
    val context = LocalContext.current
    var pendingCrash by remember { mutableStateOf<AppCrashReport?>(null) }
    var showCrashDiagnostics by remember { mutableStateOf(false) }
    var crashRecoveryLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        pendingCrash = withContext(Dispatchers.IO) {
            runCatching { CrashReportStore.pending(context.applicationContext) }.getOrNull()
        }
        crashRecoveryLoaded = true
    }

    val runtime = remember {
        // New app session starts at the first Home card. Route changes within
        // this session keep the existing row/card focus memory.
        TvHomeFocusMemory.activeRowKey = null
        TvHomeFocusMemory.focusedIndexByRow.clear()
        TvRuntime(context.applicationContext)
    }
    val homeRetainedState = rememberTvHomeRetainedState(runtime)
    val homeSaveableState = androidx.compose.runtime.saveable.rememberSaveableStateHolder()

    val navigation = remember { TvNavigation() }
    var route by navigation.routeState
    var detailMotionClosing by navigation.detailMotionClosingState
    val refreshTokenState = remember { mutableIntStateOf(0) }
    var refreshToken by refreshTokenState
    val watchNextSyncTokenState = remember { mutableIntStateOf(0) }
    var watchNextSyncToken by watchNextSyncTokenState
    var collectionId by remember { mutableStateOf<String?>(null) }
    var collectionFolderId by remember { mutableStateOf<String?>(null) }
    val collectionSaveableState = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    var selectedMedia by navigation.selectedMediaState
    var selectedEntityTarget by navigation.selectedEntityTargetState
    var selectedLibraryEntry by navigation.selectedLibraryEntryState
    var selectedEpisode by navigation.selectedEpisodeState
    val sourceDiscoveryScope = rememberCoroutineScope()
    val playerSessionIdState = remember { mutableIntStateOf(0) }
    val sourceDiscovery = remember(runtime, navigation, sourceDiscoveryScope, playerSessionIdState) {
        TvSourceDiscoverySession(runtime, navigation, sourceDiscoveryScope, playerSessionIdState)
    }
    val sourceBundleState = sourceDiscovery.sourceBundleState
    var sourceBundle by sourceBundleState
    var selectedSource by sourceDiscovery.selectedSourceState
    var initialPositionMs by navigation.initialPositionMsState
    var playerSessionId by playerSessionIdState
    var manualSourceSessionId by remember { mutableIntStateOf(-1) }
    var updatePromptRelease by remember { mutableStateOf<TvUpdateRelease?>(null) }
    var detailBackStack by navigation.detailBackStackState
    var entityReturnDetailState by remember { mutableStateOf<TvEntityReturnDetailState?>(null) }

    var profileReturnRoute by remember { mutableStateOf(TvRoute.HOME) }
    var profilePickerOpenedFromApp by remember { mutableStateOf(false) }
    var profilePickerManageOnOpen by remember { mutableStateOf(false) }
    var dnaReturnRoute by remember { mutableStateOf(TvRoute.HOME) }
    var detailReturnRoute by navigation.detailReturnRouteState
    var sourceReturnRoute by navigation.sourceReturnRouteState
    // After Sources -> Details, render Details directly instead of revealing/recreating
    // the Home parent beneath a Detail layer that initially has alpha=0.
    // Normal Home -> Details navigation keeps its retained-parent behavior.
    var detailReturnedFromSource by navigation.detailReturnedFromSourceState
    var playerReturnRoute by navigation.playerReturnRouteState
    val searchSession = remember(runtime.profileStore.activeProfileId(), runtime.profileStore.kidsAgeLimit()) { TvSearchSession() }
    val topBar = remember { TiveoTopBarState() }
    val backgroundFocus = remember { FocusRequester() }
    val backgroundFocusManager = LocalFocusManager.current
    var modalDepth by remember { mutableIntStateOf(0) }
    val modalFocusHost = remember(backgroundFocus, backgroundFocusManager, sourceDiscoveryScope) {
        TvModalFocusHost(
            open = {
                if (modalDepth == 0) {
                    runCatching { backgroundFocus.saveFocusedChild() }
                    backgroundFocusManager.clearFocus(force = true)
                }
                modalDepth += 1
            },
            close = {
                modalDepth = (modalDepth - 1).coerceAtLeast(0)
                sourceDiscoveryScope.launch {
                    withFrameNanos { }
                    if (modalDepth == 0) {
                        val restored = runCatching { backgroundFocus.restoreFocusedChild() }.getOrDefault(false)
                        if (!restored) {
                            if (route == TvRoute.SETTINGS) topBar.returnToContent("Settings")
                            else runCatching { backgroundFocus.requestFocus() }
                        }
                    }
                }
            },
        )
    }
    var sourceDiscoverySnapshot by sourceDiscovery.sourceDiscoverySnapshotState
    var sourceOpenFailureKey by sourceDiscovery.sourceOpenFailureKeyState
    var sourceDiscoveryError by sourceDiscovery.sourceDiscoveryErrorState
    var sourceDiscoveryKey by sourceDiscovery.sourceDiscoveryKeyState
    // Keep the final Sources frame alive while AnimatedContent fades the route out.
    // Operational discovery state can be cleared immediately without flashing an empty state.
    var sourceExitSnapshot by sourceDiscovery.sourceExitSnapshotState
    var sourceExitError by sourceDiscovery.sourceExitErrorState
    var sourceExitKey by sourceDiscovery.sourceExitKeyState
    var sourceExitRunning by sourceDiscovery.sourceExitRunningState
    var sourceDiscoveryJob by sourceDiscovery.sourceDiscoveryJobState
    var sourceDiscoveryGeneration by sourceDiscovery.sourceDiscoveryGenerationState
    var sourceDiscoveryControl by sourceDiscovery.sourceDiscoveryControlState
    var failedSourceKeys by sourceDiscovery.failedSourceKeysState
    val episodeSwitch = remember(runtime, navigation, sourceDiscoveryScope, sourceDiscovery, playerSessionIdState) {
        TvEpisodeSwitchSession(runtime, navigation, sourceDiscoveryScope, sourceDiscovery, playerSessionIdState)
    }
    val subtitleRefresh = remember(runtime, navigation, sourceDiscovery, playerSessionIdState) {
        TvSubtitleRefresh(runtime, navigation, sourceDiscovery, playerSessionIdState)
    }
    var launcherAutoPlayKey by sourceDiscovery.launcherAutoPlayKeyState
    var detailParentRevealTraceToken by navigation.detailParentRevealTraceTokenState
    var detailParentRevealRoute by navigation.detailParentRevealRouteState


    TvStartupEffect(
        runtime = runtime,
        onDestinationReady = { destination ->
            route = destination
            profileReturnRoute = TvRoute.HOME
        },
        onHomeCacheRestored = { refreshToken++ },
        onUpdateAvailable = { updatePromptRelease = it },
    )
    TvSyncEffects(runtime, navigation, refreshTokenState, watchNextSyncTokenState)

    fun notifyLibraryChanged() {
        refreshToken++
        watchNextSyncToken++
    }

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

    fun returnFromTab(destination: TvRoute) {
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

    LaunchedEffect(channelLink, route) {
        val link = channelLink ?: return@LaunchedEffect
        if (route == TvRoute.STARTUP || route == TvRoute.PROFILE) return@LaunchedEffect
        val media = withContext(Dispatchers.IO) { com.tiveo.tv.channels.TvHomeChannels.resolve(context.applicationContext, link) }
        onChannelConsumed(link)
        if (media != null) openDetail(media, TvRoute.HOME)
        else {
            val uri = android.net.Uri.parse(link)
            if (uri.getQueryParameter("media") == null && com.tiveo.tv.channels.TvHomeChannels.accepts(uri)) {
                route = if (uri.getQueryParameter("kind") == "watchlist") TvRoute.LIBRARY else TvRoute.HOME
            }
        }
    }

    LaunchedEffect(watchNextMediaKey, route) {
        val mediaKey = watchNextMediaKey?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        if (route == TvRoute.STARTUP || route == TvRoute.PROFILE) return@LaunchedEffect

        val entry = withContext(Dispatchers.IO) {
            (runtime.libraryStore.continueWatching() +
                runtime.libraryStore.continueWatchingPlaybackEntries())
                .firstOrNull { it.mediaKey == mediaKey }
        }
        onWatchNextConsumed(mediaKey)
        if (entry == null) {
            launcherAutoPlayKey = null
            return@LaunchedEffect
        }

        val resumeSeason = entry.season
        val resumeEpisode = entry.episode
        val targetEpisode =
            if (resumeSeason != null && resumeEpisode != null) {
                entry.media.episodes.firstOrNull { candidate ->
                    candidate.season == resumeSeason && candidate.episode == resumeEpisode
                } ?: EpisodeItem(
                    id = entry.videoId,
                    title = entry.episodeTitle ?: "Episode $resumeEpisode",
                    season = resumeSeason,
                    episode = resumeEpisode,
                )
            } else {
                null
            }

        selectedMedia = entry.media
        selectedLibraryEntry = entry
        selectedEpisode = targetEpisode
        initialPositionMs = entry.positionMs.coerceAtLeast(0L)
        detailBackStack = emptyList()
        detailReturnRoute = TvRoute.HOME
        sourceReturnRoute = TvRoute.HOME
        playerReturnRoute = TvRoute.HOME
        launcherAutoPlayKey = mediaKey
        route = TvRoute.SOURCE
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

    LaunchedEffect(route, selectedMedia?.id, selectedMedia?.type, selectedEpisode?.id) {
        if (route != TvRoute.PLAYER) episodeSwitch.cancelEpisodePrefetch()
        when (route) {
            TvRoute.SOURCE -> selectedMedia?.let { media ->
                if (launcherAutoPlayKey != null) {
                    runtime.awaitConfiguredAddonsReady()
                }
                if (route == TvRoute.SOURCE && selectedMedia?.id == media.id) {
                    sourceDiscovery.startSourceDiscovery(media, selectedEpisode, cancelEpisodePrefetch = episodeSwitch::cancelEpisodePrefetch)
                }
            }
            TvRoute.PLAYER -> Unit
            else -> if (sourceDiscoveryJob?.isActive == true) {
                sourceDiscovery.stopSourceDiscovery(markStopped = false)
            }
        }
    }

    LaunchedEffect(detailParentRevealTraceToken) {
        if (detailParentRevealTraceToken <= 0) return@LaunchedEffect
        val parent = detailParentRevealRoute ?: return@LaunchedEffect
        if (route != parent) return@LaunchedEffect
        PerformanceDiagnostics.captureRuntimeEvent(
            "DETAIL_PARENT_REVEALED parent=${parent.name} retained=true",
        )
        if (parent == TvRoute.HOME) {
            PerformanceDiagnostics.captureRuntimeEvent("HOME_REVEALED retained=true")
        }
        withFrameNanos { }
        PerformanceDiagnostics.captureRuntimeEvent(
            "DETAIL_PARENT_FIRST_FRAME parent=${parent.name} retained=true",
        )
        if (parent == TvRoute.HOME) {
            PerformanceDiagnostics.captureRuntimeEvent("HOME_FIRST_FRAME retained=true")
        }
    }

    val retainedDetailParentRoute = detailReturnRoute.takeIf { parent ->
        route == TvRoute.DETAIL && selectedMedia != null &&
            !detailReturnedFromSource && parent in retainedDetailParentRoutes
    }
    val retainedDetailActive = retainedDetailParentRoute != null
    val displayedRootRoute = retainedDetailParentRoute ?: route

    // Read-only route/layer instrumentation; do not change targetState or animations.
    LaunchedEffect(route, displayedRootRoute, retainedDetailActive, detailReturnedFromSource) {
        if (!PerformanceDiagnostics.isCollecting()) return@LaunchedEffect
        PerformanceDiagnostics.captureRuntimeEvent(
            "NAV_ROUTE_STATE route=${route.name} root=${displayedRootRoute.name} " +
                "retainedDetail=$retainedDetailActive sourceReturn=$detailReturnedFromSource " +
                "detailParent=${detailReturnRoute.name}"
        )
        withFrameNanos { }
        PerformanceDiagnostics.captureRuntimeEvent(
            "NAV_ROUTE_NEXT_FRAME route=${route.name} root=${displayedRootRoute.name} " +
                "retainedDetail=$retainedDetailActive"
        )
    }

    MaterialTheme(
        colorScheme = AppAppearance.colorScheme(),
    ) {
        CompositionLocalProvider(
            LocalTvModalFocusHost provides modalFocusHost,
        ) {
        Box(
            modifier = Modifier.fillMaxSize().background(TvDesign.Black)
                .onPreviewKeyEvent { detailMotionClosing },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(backgroundFocus)
                    .focusProperties {
                        onEnter = { if (modalDepth > 0) cancelFocusChange() }
                    }
                    .focusGroup(),
            ) {
            AnimatedContent(
                modifier = Modifier.fillMaxSize()
                    .focusProperties {
                        onEnter = { if (retainedDetailActive) cancelFocusChange() }
                    }
                    .focusGroup(),
                targetState = displayedRootRoute,
                transitionSpec = {
                    val initialIsTab = initialState.topBarTab != null
                    val targetIsTab = targetState.topBarTab != null
                    val isBackTransition =
                        (initialState == TvRoute.DETAIL && targetIsTab) ||
                            (initialState == TvRoute.PROFILE && targetState != TvRoute.PROFILE) ||
                            (initialState == TvRoute.ENTITY_RESULTS && targetState == TvRoute.DETAIL) ||
                            (initialState == TvRoute.SOURCE && targetState == TvRoute.DETAIL)

                    when {
                        // A retained Details layer disappears in this composition.
                        // Sources must be opaque immediately; fading the parent tab
                        // underneath would reveal Home/Search/Library between pages.
                        targetState == TvRoute.SOURCE && sourceReturnRoute == TvRoute.DETAIL &&
                            (initialState == TvRoute.DETAIL || initialState in retainedDetailParentRoutes) ->
                            tvTunedContent(TvMotionGroup.FORWARD, tvImmediateCut())
                        initialState == TvRoute.PLAYER || targetState == TvRoute.PLAYER ->
                            tvPlayerFadeThrough()
                        initialIsTab && targetIsTab ->
                            tvTabCrossTransition()
                        isBackTransition ->
                            tvScreenBackTransition()
                        else ->
                            tvScreenFadeThrough()
                    }
                },
                label = "vueoRootRoute",
            ) { displayedRoute ->
                DisposableEffect(displayedRoute) {
                    PerformanceDiagnostics.captureRuntimeEvent(
                        "NAV_ROOT_NODE_ATTACH node=${displayedRoute.name} logicalRoute=${route.name}"
                    )
                    onDispose {
                        PerformanceDiagnostics.captureRuntimeEvent(
                            "NAV_ROOT_NODE_DETACH node=${displayedRoute.name}"
                        )
                    }
                }
                when (displayedRoute) {
                TvRoute.STARTUP -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(R.drawable.virio_wordmark),
                            contentDescription = "Tiveo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.width(320.dp).aspectRatio(1075f / 210f),
                        )
                    }
                }

                TvRoute.HOME -> {
                    homeSaveableState.SaveableStateProvider("home:${runtime.profileStore.activeProfileId()}") {
                    TvHomeScreen(
                        runtime = runtime,
                        retainedState = homeRetainedState,
                        refreshToken = refreshToken,
                        active = route == TvRoute.HOME,
                        topBar = topBar,
                        onOpenMedia = { openDetail(it, TvRoute.HOME) },
                        onOpenCollection = { collection, folder ->
                            collectionId = collection; collectionFolderId = folder
                            route = TvRoute.COLLECTION_FOLDER
                        },
                        onResume = { openPlaybackDetail(it, TvRoute.HOME) },
                        onBack = onExit,
                    )
                    }
                }

                TvRoute.SEARCH -> {
                    DisposableEffect(Unit) {
                        PerformanceDiagnostics.captureRuntimeEvent("SEARCH_COMPOSE_ENTER")
                        onDispose {
                            PerformanceDiagnostics.captureRuntimeEvent("SEARCH_COMPOSE_DISPOSE")
                        }
                    }
                    TvSearchScreen(
                        runtime = runtime,
                        contentVersion = refreshToken,
                        session = searchSession,
                        active = route == TvRoute.SEARCH,
                        topBar = topBar,
                        onOpenMedia = { openDetail(it, TvRoute.SEARCH) },
                        onBack = { returnFromTab(TvRoute.HOME) },
                    )
                }

                TvRoute.LIBRARY -> {
                    DisposableEffect(Unit) {
                        PerformanceDiagnostics.captureRuntimeEvent("LIBRARY_COMPOSE_ENTER")
                        onDispose {
                            PerformanceDiagnostics.captureRuntimeEvent("LIBRARY_COMPOSE_DISPOSE")
                        }
                    }
                    TvLibraryScreen(
                        runtime = runtime,
                        refreshToken = refreshToken,
                        active = route == TvRoute.LIBRARY,
                        topBar = topBar,
                        onOpenMedia = { openDetail(it, TvRoute.LIBRARY) },
                        onResume = { openPlaybackDetail(it, TvRoute.LIBRARY) },
                        onBack = { returnFromTab(TvRoute.HOME) },
                    )
                }

                TvRoute.SETTINGS -> {
                    TvSettingsScreen(
                        runtime = runtime,
                        active = route == TvRoute.SETTINGS,
                        dataVersion = refreshToken,
                        onManageProfiles = { openProfilePicker(TvRoute.SETTINGS) },
                        topBar = topBar,
                        onNavigate = ::navigate,
                        onProfile = { openDna(TvRoute.SETTINGS) },
                        onBack = { returnFromTab(TvRoute.HOME) },
                        onDataChanged = { notifyLibraryChanged() },
                        onResetComplete = { openProfilePicker(TvRoute.HOME) },
                    )
                }

                TvRoute.DNA -> {
                    TvUserDnaScreen(
                        runtime = runtime,
                        dataVersion = refreshToken,
                        active = route == TvRoute.DNA,
                        onSwitchProfiles = { openProfilePicker(TvRoute.DNA) },
                        onBack = { returnFromTab(dnaReturnRoute) },
                    )
                }

                TvRoute.PROFILE -> {
                    // Explicit preservation exception for the clean TV rebuild:
                    // Who’s Watching, Manage Profiles and Add/Edit Profile keep
                    // the approved TV experience while the app runtime around
                    // them is rebuilt from Mobile/Shared Core behavior.
                    TvProfilePickerScreen(
                        profileStore = runtime.profileStore,
                        startInManage = profilePickerManageOnOpen,
                        onProfileSelected = {
                            notifyLibraryChanged()
                            profilePickerOpenedFromApp = false
                            route = profileReturnRoute
                        },
                        onProfilesChanged = {
                            notifyLibraryChanged()
                        },
                        onBack = {
                            if (profilePickerOpenedFromApp) {
                                profilePickerOpenedFromApp = false
                                route = profileReturnRoute
                            } else {
                                onExit()
                            }
                        },
                    )
                }

                TvRoute.DETAIL -> {
                    val media = selectedMedia
                    if (media == null) {
                        route = detailReturnRoute
                    } else {
                        TvDetailScreen(
                            runtime = runtime,
                            initial = media,
                            initialLibraryEntry = selectedLibraryEntry,
                            active = route == TvRoute.DETAIL,
                            onBack = ::closeDetail,
                            onWatch = { enriched, episode, startPositionMs ->
                                selectedMedia = enriched
                                selectedEpisode = episode
                                initialPositionMs = startPositionMs
                                sourceReturnRoute = TvRoute.DETAIL
                                route = TvRoute.SOURCE
                            },
                            onOpenRelated = { related ->
                                selectedMedia?.let { current ->
                                    detailBackStack = detailBackStack + current
                                }
                                selectedMedia = related
                                selectedLibraryEntry = null
                                selectedEpisode = null
                                initialPositionMs = 0L
                            },
                            onOpenEntity = ::openEntityResults,
                            onLibraryChanged = { notifyLibraryChanged() },
                        )
                    }
                }

                TvRoute.COLLECTION_FOLDER -> {
                    val currentCollection = collectionId
                    val currentFolder = collectionFolderId
                    if (currentCollection != null && currentFolder != null) {
                        collectionSaveableState.SaveableStateProvider("${runtime.profileStore.activeProfileId()}:$currentCollection:$currentFolder") {
                            TvPosterGridReveal {
                                com.tiveo.shared.collections.ui.CollectionFolderScreen(
                                    engine = runtime.engine, profileId = runtime.profileStore.activeProfileId(),
                                    collectionId = currentCollection, folderId = currentFolder, contentRevision = refreshToken,
                                    active = route == TvRoute.COLLECTION_FOLDER,
                                    fixedPosterTitleHeight = true,
                                    image = { url, label, modifier -> com.tiveo.tv.ui.TvNetworkImage(url, label, modifier) },
                                    onBack = { route = TvRoute.HOME },
                                    onMedia = { openDetail(it, TvRoute.COLLECTION_FOLDER) },
                                )
                            }
                        }
                    }
                }

                TvRoute.ENTITY_RESULTS -> {
                    val target = selectedEntityTarget
                    if (target == null) {
                        route = TvRoute.DETAIL
                    } else {
                        DisposableEffect(target.kind, target.tmdbId, target.name) {
                            PerformanceDiagnostics.captureRuntimeEvent(
                                "ENTITY_RESULTS_COMPOSE_ENTER kind=${target.kind} tmdb=${target.tmdbId ?: 0} name=${target.name}",
                            )
                            onDispose {
                                PerformanceDiagnostics.captureRuntimeEvent(
                                    "ENTITY_RESULTS_COMPOSE_DISPOSE kind=${target.kind} tmdb=${target.tmdbId ?: 0} name=${target.name}",
                                )
                            }
                        }
                        TvEntityResultsScreen(
                            runtime = runtime,
                            target = target,
                            active = route == TvRoute.ENTITY_RESULTS,
                            onBack = ::closeEntityResults,
                            onOpenMedia = ::openDetailFromEntityResults,
                        )
                    }
                }

                TvRoute.SOURCE -> {
                    val media = selectedMedia
                    if (media == null) {
                        route = sourceReturnRoute
                    } else {
                        val sessionKey = sourceDiscovery.sourceSessionKey(media, selectedEpisode)
                        val leavingSource = route != TvRoute.SOURCE
                        val holdingExit = leavingSource && sourceExitKey == sessionKey
                        val displayedSnapshot = if (holdingExit) {
                            sourceExitSnapshot
                        } else {
                            sourceDiscoverySnapshot.takeIf { sourceDiscoveryKey == sessionKey }
                        }
                        val displayedError = if (holdingExit) {
                            sourceExitError
                        } else {
                            sourceDiscoveryError.takeIf { sourceDiscoveryKey == sessionKey }
                        }
                        val displayedRunning = if (holdingExit) {
                            sourceExitRunning
                        } else {
                            sourceDiscoveryJob?.isActive == true && sourceDiscoveryKey == sessionKey
                        }

                        DisposableEffect(sessionKey) {
                            onDispose {
                                if (sourceExitKey == sessionKey) {
                                    sourceExitSnapshot = null
                                    sourceExitError = null
                                    sourceExitKey = null
                                    sourceExitRunning = false
                                }
                            }
                        }

                        TvSourceScreen(
                            active = !leavingSource,
                            runtime = runtime,
                            media = media,
                            episode = selectedEpisode,
                            discovery = displayedSnapshot,
                            discoveryRunning = displayedRunning,
                            discoveryError = displayedError,
                            sourceOpenFailed = sourceOpenFailureKey == sessionKey,
                            onBack = {
                                launcherAutoPlayKey = null
                                sourceDiscovery.holdSourceExitState(sessionKey)
                                sourceDiscovery.stopSourceDiscovery(markStopped = false)
                                detailReturnedFromSource = sourceReturnRoute == TvRoute.DETAIL
                                if (detailReturnedFromSource) {
                                    PerformanceDiagnostics.captureRuntimeEvent(
                                        "SOURCE_DETAIL_HANDOFF mode=direct",
                                    )
                                }
                                route = sourceReturnRoute
                            },
                            onRefresh = {
                                sourceOpenFailureKey = null
                                sourceDiscovery.startSourceDiscovery(media, selectedEpisode, force = true, cancelEpisodePrefetch = episodeSwitch::cancelEpisodePrefetch)
                            },
                            onStop = {
                                sourceDiscovery.stopSourceDiscovery(markStopped = true)
                            },
                            onPlay = play@{ bundle, source ->
                                if (route != TvRoute.SOURCE) return@play
                                sourceOpenFailureKey = null
                                sourceDiscovery.holdSourceExitState(sessionKey)
                                sourceBundle = bundle
                                selectedSource = source
                                sourceDiscoveryControl?.stopPlugins()
                                playerReturnRoute = TvRoute.SOURCE
                                playerSessionId += 1
                                manualSourceSessionId = playerSessionId
                                route = TvRoute.PLAYER
                            },
                        )
                    }
                }

                TvRoute.PLAYER -> {
                    val media = selectedMedia
                    val bundle = sourceBundle
                    val source = selectedSource
                    if (media == null || bundle == null || source == null) {
                        route = TvRoute.SOURCE
                    } else {
                        val playbackSession = playerSessionId
                        key(bundle.videoId, playbackSession) {
                            TvPlayerScreen(
                                runtime = runtime,
                                media = media,
                                episode = selectedEpisode,
                                bundle = bundle,
                                bundleState = sourceBundleState,
                                sourcesSearching = sourceDiscoverySnapshot?.searching == true,
                                pluginsStopped = sourceDiscoverySnapshot?.pluginsStopped == true,
                                onRefreshSources = { sourceDiscovery.startSourceDiscovery(media, selectedEpisode, force = true, cancelEpisodePrefetch = episodeSwitch::cancelEpisodePrefetch) },
                                sourcesStopped = sourceDiscoverySnapshot?.sourcesStopped == true,
                                onStopSources = { sourceDiscoveryControl?.stopSources() },
                                onRefreshSubtitles = {
                                    subtitleRefresh.refreshPlayerSubtitles(
                                        media = media,
                                        episode = selectedEpisode,
                                        expectedVideoId = bundle.videoId,
                                        expectedSession = playbackSession,
                                    )
                                },
                                source = source,
                                initialPositionMs = initialPositionMs,
                                playerSessionId = playbackSession,
                                manualSourceSelection = playbackSession == manualSourceSessionId,
                                onBack = {
                                    episodeSwitch.cancelEpisodeSwitch()
                                    route = playerReturnRoute
                                },
                                onSourceOpenFailed = if (playerReturnRoute == TvRoute.SOURCE) {
                                    { sourceOpenFailureKey = sourceDiscovery.sourceSessionKey(media, selectedEpisode) }
                                } else {
                                    null
                                },
                                onLibraryChanged = { notifyLibraryChanged() },
                                onPlayNextEpisode = { target, current -> episodeSwitch.startEpisodeSwitch(target, preferredSource = current) },
                                onPrefetchNextEpisode = { target, current -> episodeSwitch.startEpisodePrefetch(target, current) },
                                onValidateNextEpisodePrefetch = { target, current, checkpointSeconds ->
                                    episodeSwitch.validateEpisodePrefetch(target, current, checkpointSeconds)
                                },
                                onActiveSourceChanged = episodeSwitch::onActiveSourceChanged,
                                episodeSwitching = episodeSwitch.switchingEpisode != null,
                                onEpisodeFrameReady = {
                                    episodeSwitch.onEpisodeFrameReady(playbackSession, bundle.videoId)
                                },
                                onEpisodePlaybackFailed = { message ->
                                    episodeSwitch.onEpisodePlaybackFailed(playbackSession, bundle.videoId, message)
                                },
                            )
                        }
                        episodeSwitch.switchingEpisode?.let { target ->
                            TvEpisodeSwitchOverlay(
                                episode = target,
                                fallbackImage = media.background,
                                error = episodeSwitch.switchingError,
                                showSources = episodeSwitch.switchingShowSources,
                                sources = episodeSwitch.switchingBundle?.sources.orEmpty().filter { it.isDirectPlayable },
                                onRetry = { episodeSwitch.retryEpisodeSwitch(target) },
                                onShowSources = episodeSwitch::showEpisodeSources,
                                onSelectSource = { candidate ->
                                    episodeSwitch.selectEpisodeSource(target, candidate)
                                },
                                onCancel = episodeSwitch::cancelEpisodeSwitch,
                            )
                        }
                    }
                }
                }
            }

            val hideCatalogTopBar = displayedRootRoute == TvRoute.HOME &&
                homeRetainedState.catalogOnlyProfileId == runtime.profileStore.activeProfileId()
            displayedRootRoute.topBarTab?.takeUnless { hideCatalogTopBar }?.let { selected ->
                TiveoTopBar(
                    state = topBar,
                    selected = selected,
                    canFocus = route.topBarTab != null && modalDepth == 0 && !topBar.focusBlocked &&
                        (route != TvRoute.HOME || homeRetainedState.routeFocusAnchor == null),
                    onNavigate = { tab ->
                        if (route.topBarTab != null && modalDepth == 0 && !topBar.focusBlocked) navigate(tab)
                    },
                    onReturnToContent = {
                        if (!topBar.focusBlocked) route.topBarTab?.let(topBar::returnToContent)
                    },
                    modifier = Modifier.align(Alignment.TopStart).graphicsLayer {
                        alpha = if (topBar.focusBlocked) .28f else 1f
                    },
                )
            }

            if (retainedDetailActive) {
                val media = selectedMedia
                val parent = retainedDetailParentRoute
                if (media != null && parent != null) {
                    RetainedDetailLayer(
                        mediaKey = "${media.type}:${media.id}",
                        parentRoute = parent,
                        closing = detailMotionClosing,
                        onExitFinished = ::finishCloseDetail,
                    ) {
                        DisposableEffect(media.id, media.type, media.sourceExtensionId, parent) {
                            PerformanceDiagnostics.captureRuntimeEvent(
                                "DETAIL_RETAINED_ATTACH parent=${parent.name} media=${media.type}:${media.id}",
                            )
                            onDispose {
                                PerformanceDiagnostics.captureRuntimeEvent(
                                    "DETAIL_DETACHED retainedParent=true parent=${parent.name} media=${media.type}:${media.id}",
                                )
                            }
                        }
                        TvDetailScreen(
                            runtime = runtime,
                            initial = media,
                            initialLibraryEntry = selectedLibraryEntry,
                            active = route == TvRoute.DETAIL,
                            onBack = ::closeDetail,
                            onWatch = { enriched, episode, startPositionMs ->
                                selectedMedia = enriched
                                selectedEpisode = episode
                                initialPositionMs = startPositionMs
                                sourceReturnRoute = TvRoute.DETAIL
                                route = TvRoute.SOURCE
                            },
                            onOpenRelated = { related ->
                                selectedMedia?.let { current ->
                                    detailBackStack = detailBackStack + current
                                }
                                selectedMedia = related
                                selectedLibraryEntry = null
                                selectedEpisode = null
                                initialPositionMs = 0L
                            },
                            onOpenEntity = ::openEntityResults,
                            onLibraryChanged = { notifyLibraryChanged() },
                        )
                    }
                }
            }
            }

            if (route != TvRoute.STARTUP && route != TvRoute.PROFILE) {
                pendingCrash?.let { report ->
                    TvCrashRecoveryPopup(
                        report = report,
                        onClosed = { pendingCrash = null },
                        onOpenDiagnostics = {
                            pendingCrash = null
                            showCrashDiagnostics = true
                        },
                    )
                }
            }
            if (showCrashDiagnostics) {
                DisposableEffect(modalFocusHost) {
                    modalFocusHost.open()
                    onDispose { modalFocusHost.close() }
                }
                TvRuntimeDiagnosticsDialog(onDismiss = { showCrashDiagnostics = false })
            }
            updatePromptRelease?.takeIf {
                route != TvRoute.PLAYER && crashRecoveryLoaded && pendingCrash == null && !showCrashDiagnostics
            }?.let { release ->
                TvUpdatePrompt(
                    release = release,
                    onLater = { updatePromptRelease = null },
                )
            }

        }
        }
    }
}

@Composable
private fun RetainedDetailLayer(
    mediaKey: String,
    parentRoute: TvRoute,
    closing: Boolean,
    onExitFinished: () -> Unit,
    content: @Composable () -> Unit,
) {
    val motionGroup = if (closing) TvMotionGroup.BACK else TvMotionGroup.FORWARD
    var entered by remember(mediaKey, parentRoute) { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (entered && !closing) 1f else tvTunedAlpha(motionGroup, 0f),
        animationSpec = tvTunedSpec(motionGroup, !closing, tween(durationMillis = 175)),
        label = "retainedDetailAlpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (entered && !closing) 1f else tvTunedScale(motionGroup, .990f),
        animationSpec = tvTunedSpec(motionGroup, !closing, tween(durationMillis = 190)),
        label = "retainedDetailScale",
    )

    val travel = remember(mediaKey, parentRoute) { androidx.compose.animation.core.Animatable(1f) }
    val latestExitFinished by androidx.compose.runtime.rememberUpdatedState(onExitFinished)
    LaunchedEffect(mediaKey, parentRoute, closing) {
        if (closing || TvMotionTuning.active(motionGroup)) {
            travel.animateTo(
                if (closing) 1f else 0f,
                tvTunedSpec(motionGroup, !closing, tween(durationMillis = 175)),
            )
        } else travel.snapTo(0f)
        if (closing) latestExitFinished()
    }
    LaunchedEffect(mediaKey, parentRoute) { entered = true }

    LaunchedEffect(mediaKey, parentRoute) {
        if (!PerformanceDiagnostics.isCollecting()) return@LaunchedEffect
        var lastLoggedAt = 0L
        snapshotFlow { alpha }.collect { visibleAlpha ->
            val now = android.os.SystemClock.uptimeMillis()
            if (visibleAlpha >= 0.999f || lastLoggedAt == 0L || now - lastLoggedAt >= 55L) {
                PerformanceDiagnostics.captureRuntimeEvent(
                    "NAV_DETAIL_LAYER_ALPHA parent=${parentRoute.name} alpha=" +
                        String.format(java.util.Locale.US, "%.3f", visibleAlpha)
                )
                lastLoggedAt = now
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                this.alpha = alpha.coerceIn(0f, 1f)
                scaleX = scale
                scaleY = scale
                if (!TvMotionTuning.reduceMotion && TvMotionTuning.active(motionGroup)) {
                    val value = TvMotionTuning.get(motionGroup)
                    if (value.style in setOf(TvMotionStyle.SLIDE_X, TvMotionStyle.FADE_SLIDE_X)) translationX = size.width * value.travelPercent / 100f * travel.value
                    if (value.style in setOf(TvMotionStyle.SLIDE_Y, TvMotionStyle.FADE_SLIDE_Y)) translationY = size.height * value.travelPercent / 100f * travel.value
                }
            },
    ) {
        content()
    }
}
