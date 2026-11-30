package com.vueo.tv.detail

import com.vueo.tv.ui.motion.tvFixedRowFocus
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.focusable
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedVisibility
import androidx.activity.compose.BackHandler
import com.vueo.tv.ui.motion.*
import androidx.compose.animation.core.animateFloatAsState
import android.os.SystemClock
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.relocation.BringIntoViewResponder
import androidx.compose.foundation.relocation.bringIntoViewResponder
import androidx.compose.ui.geometry.Rect
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.unit.dp
import com.vueo.shared.core.detail.DetailPeoplePolicy
import com.vueo.shared.core.search.MediaEntityKind
import com.vueo.shared.core.search.MediaEntityTarget
import com.vueo.tv.ui.TvDesign
import com.vueo.tv.ui.motion.TvMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** TV Details composition and remote focus map. */
@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
internal fun TvDetailPresentation(
    active: Boolean = true,
    state: TvDetailPresentationState,
    onPlay: () -> Unit,
    onToggleList: () -> Unit,
    onToggleWatched: () -> Unit,
    onSeasonSelected: (Int) -> Unit,
    onEpisodeFocused: (com.vueo.shared.core.media.EpisodeItem) -> Unit,
    onEpisodeSelected: (com.vueo.shared.core.media.EpisodeItem) -> Unit,
    onManageEpisodes: (List<com.vueo.shared.core.media.EpisodeItem>, Boolean) -> Unit,
    onOpenRelated: (com.vueo.shared.core.media.MediaItem) -> Unit,
    onOpenEntity: (MediaEntityTarget) -> Unit,
) {
    val mediaKey = "${state.item.type}:${state.item.id}"
    val listState = rememberLazyListState()
    var movingBetweenSections by remember(mediaKey) { mutableStateOf(false) }
    var detailHasFocus by remember(mediaKey) { mutableStateOf(false) }
    var heroFocused by remember(mediaKey) { mutableStateOf(false) }
    var episodeToolbarFocused by remember(mediaKey) { mutableStateOf(false) }
    var lastVerticalRepeat by remember(mediaKey) { mutableStateOf(0L) }
    // Same row relocation boundary as Nuvio: the horizontal list handles its
    // child animation without re-running the parent's vertical relocation.
    val episodeRowResponder = remember(mediaKey) {
        object : BringIntoViewResponder {
            override fun calculateRectForParent(localRect: Rect): Rect = localRect
            override suspend fun bringChildIntoView(localRect: () -> Rect?) { }
        }
    }
    val detailInsetPx = with(LocalDensity.current) { TvCatalogMotion.verticalInset.toPx() }
    val parentReveal = LocalBringIntoViewSpec.current
    val fixed = tvFixedRowFocus()
    val detailBringIntoView = remember(mediaKey, detailInsetPx, parentReveal, fixed) {
        if (fixed) {
            TvCatalogMotion.verticalReveal(detailInsetPx, parentReveal) { movingBetweenSections || heroFocused }
        } else {
            parentReveal
        }
    }

    val playRequester = remember(mediaKey) { FocusRequester() }
    val listRequester = remember(mediaKey) { FocusRequester() }
    val synopsisRequester = remember(mediaKey) { FocusRequester() }
    val synopsis = state.item.description?.trim()?.takeIf { it.isNotBlank() }
    var synopsisOpen by remember(mediaKey) { mutableStateOf(false) }

    LaunchedEffect(active, synopsis) {
        if (!active || synopsis == null) synopsisOpen = false
    }
    BackHandler(enabled = active && synopsisOpen) {
        synopsisOpen = false
        playRequester.requestFocus()
    }
    val seasonRequester = remember(mediaKey) { FocusRequester() }
    val episodeRequester = remember(mediaKey) { FocusRequester() }
    val peopleContentRequester = remember(mediaKey) { FocusRequester() }
    val lastPeopleCardRequester = remember(mediaKey) { FocusRequester() }
    val relatedContentRequester = remember(mediaKey) { FocusRequester() }

    val people = remember(state.item) {
        DetailPeoplePolicy.cast(state.item)
    }
    val hasCast = people.isNotEmpty()
    val hasRelated = state.related.isNotEmpty()
    val hasCompanies = state.item.networks.isNotEmpty() || state.item.productionCompanies.isNotEmpty()
    val hasPeopleTabs = hasCast || hasCompanies
    val hasSeasons = state.item.isDetailSeries() && state.seasons.isNotEmpty()
    val hasEpisodes = state.item.isDetailSeries() && state.episodes.isNotEmpty()

    val hasEpisodeMessage = state.item.isDetailSeries() && !state.loading && state.item.episodes.isEmpty()
    val peopleIndex = 1 + (if (hasSeasons) 1 else 0) + (if (hasEpisodes || hasEpisodeMessage) 1 else 0)
    val relatedIndex = peopleIndex + (if (hasPeopleTabs) 1 else 0)
    fun belowIndex(target: FocusRequester): Int = when (target) {
        seasonRequester -> 1
        episodeRequester -> if (hasSeasons) 2 else 1
        peopleContentRequester -> peopleIndex
        else -> relatedIndex
    }

    val firstBelowHero = when {
        hasSeasons -> seasonRequester
        hasEpisodes -> episodeRequester
        hasPeopleTabs -> peopleContentRequester
        hasRelated -> relatedContentRequester
        else -> null
    }
    val navigationScope = rememberCoroutineScope()
    var navigationJob by remember(mediaKey) { mutableStateOf<Job?>(null) }
    var navigationGeneration by remember(mediaKey) { mutableStateOf(0L) }
    LaunchedEffect(active) {
        if (!active) navigationJob?.cancel()
    }
    suspend fun requestSectionFocus(target: FocusRequester, attempts: Int = 8): Boolean {
        repeat(attempts) {
            if (runCatching { target.requestFocus() }.getOrDefault(false)) return true
            withFrameNanos { }
        }
        return false
    }

    fun revealAndFocus(index: Int, target: FocusRequester, forceReveal: Boolean = false) {
        // Cast and recommendations own their horizontal relocation. Place their
        // whole section before moving focus so the tabs and headings stay visible.
        val enteringPeople = target == peopleContentRequester
        val topAligned = enteringPeople || target == relatedContentRequester
        val explicitReveal = forceReveal || topAligned
        val generation = ++navigationGeneration
        navigationJob?.cancel()
        movingBetweenSections = false
        if (!explicitReveal && index != 0 && runCatching { target.requestFocus() }.getOrDefault(false)) return
        movingBetweenSections = true
        navigationJob = navigationScope.launch {
            try {
                val viewport = listState.layoutInfo.viewportEndOffset - listState.layoutInfo.viewportStartOffset
                val visibleItem = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                if (topAligned) {
                    listState.scrollToItem(index)
                } else if (visibleItem != null) {
                    val destinationOffset = if (index == 0) 0 else
                        (viewport * .42f - visibleItem.size / 2f).toInt()
                    // Place the row before focusing it, without waiting for a scroll animation.
                    listState.scrollBy((visibleItem.offset - destinationOffset).toFloat())
                } else {
                    listState.scrollToItem(index, if (index == 0) 0 else -viewport / 2)
                }
                val restored = enteringPeople && forceReveal && requestSectionFocus(lastPeopleCardRequester, 3)
                val focused = restored || requestSectionFocus(target)
                if (!focused && explicitReveal && navigationGeneration == generation) {
                    // Metadata may have shifted the section while the row was
                    // being revealed. Retry after an explicit lazy-list placement.
                    listState.scrollToItem(index)
                    if (!requestSectionFocus(target) && navigationGeneration == generation) {
                        // A removed or unloaded row must not leave the remote
                        // trapped on a detached focus node.
                        listState.scrollToItem(0)
                        if (!requestSectionFocus(playRequester, 4)) {
                            requestSectionFocus(listRequester, 4)
                        }
                    }
                }
            } finally {
                if (navigationGeneration == generation) movingBetweenSections = false
            }
        }
    }
    fun sectionNavigation(
        up: Pair<Int, FocusRequester>?,
        down: Pair<Int, FocusRequester>?,
        episodeRanges: Boolean = false,
        relatedBoundary: Boolean = false,
    ): Modifier = Modifier.onPreviewKeyEvent { event ->
        if (episodeRanges && state.episodes.size > 50 &&
            ((event.key == Key.DirectionUp && !episodeToolbarFocused) ||
                (event.key == Key.DirectionDown && episodeToolbarFocused))) return@onPreviewKeyEvent false
        // No section below More Like This. Prevent spatial search from
        // sending focus into a detached or retained background screen.
        if (relatedBoundary && event.key == Key.DirectionDown && down == null) {
            return@onPreviewKeyEvent true
        }
        val destination = when (event.key) {
            Key.DirectionDown -> down
            Key.DirectionUp -> up
            else -> null
        } ?: return@onPreviewKeyEvent false
        if (event.type == KeyEventType.KeyDown) {
            val now = SystemClock.uptimeMillis()
            if (event.nativeKeyEvent.repeatCount > 0 && now - lastVerticalRepeat < 80L) {
                return@onPreviewKeyEvent true
            }
            lastVerticalRepeat = now
            revealAndFocus(destination.first, destination.second, forceReveal = relatedBoundary)
        }
        true
    }

    val firstBelowSeasons = when {
        hasEpisodes -> episodeRequester
        hasPeopleTabs -> peopleContentRequester
        hasRelated -> relatedContentRequester
        else -> null
    }
    val firstBelowEpisodes = when {
        hasPeopleTabs -> peopleContentRequester
        hasRelated -> relatedContentRequester
        else -> null
    }
    val peopleUp = when {
        hasEpisodes -> episodeRequester
        hasSeasons -> seasonRequester
        else -> playRequester
    }
    val relatedUpRequester = when {
        hasPeopleTabs -> peopleContentRequester
        hasEpisodes -> episodeRequester
        hasSeasons -> seasonRequester
        else -> playRequester
    }

    val backdropScrolled = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 190
    val backdropAlpha by animateFloatAsState(
        targetValue = if (backdropScrolled) .55f else 1f,
        animationSpec = tvTunedSpec(TvMotionGroup.HERO, !backdropScrolled, tween(
            durationMillis = if (backdropScrolled) 180 else TvMotion.BACKDROP_MS,
            easing = if (backdropScrolled) TvMotion.EaseInOut else TvMotion.EaseOut,
        )),
        label = "detail39BackdropAlpha",
    )
    val scrimAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tvTunedSpec(TvMotionGroup.HERO, !backdropScrolled, tween(
            durationMillis = if (backdropScrolled) 180 else TvMotion.BACKDROP_MS,
            easing = if (backdropScrolled) TvMotion.EaseInOut else TvMotion.EaseOut,
        )),
        label = "detail39ScrimAlpha",
    )

    // Choose one destination per activation. Later metadata updates must not
    // move focus away from a control the user has already reached.
    LaunchedEffect(mediaKey, active) {
        if (!active || detailHasFocus) return@LaunchedEffect

        fun tryFocus(target: FocusRequester): Boolean =
            runCatching { target.requestFocus() }.getOrDefault(false)

        val rememberedEpisode = VueoDetailFocusMemory.episodeId
            .takeIf { VueoDetailFocusMemory.mediaKey == mediaKey }
        val restoreEpisode = hasEpisodes && rememberedEpisode != null &&
            rememberedEpisode == state.selectedEpisode?.id
        if (restoreEpisode) {
            listState.scrollToItem(if (hasSeasons) 2 else 1)
            repeat(8) {
                if (detailHasFocus || tryFocus(episodeRequester)) return@LaunchedEffect
                withFrameNanos { }
            }
        }

        if (detailHasFocus) return@LaunchedEffect
        if (listState.firstVisibleItemIndex != 0 || listState.firstVisibleItemScrollOffset != 0) {
            listState.scrollToItem(0)
        }
        repeat(8) {
            if (detailHasFocus || tryFocus(playRequester)) return@LaunchedEffect
            withFrameNanos { }
        }
        if (!detailHasFocus) tryFocus(listRequester)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(TvDesign.Black),
    ) {
        val heroHeight = maxHeight
        val alignedSectionMinHeight = (maxHeight - 24.dp).coerceAtLeast(0.dp)
        VueoDetailBackdrop(
            item = state.item,
            imageAlpha = backdropAlpha,
            scrimAlpha = scrimAlpha,
        )

        CompositionLocalProvider(LocalBringIntoViewSpec provides detailBringIntoView) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().onFocusChanged { detailHasFocus = it.hasFocus }.focusGroup(),
            state = listState,
            contentPadding = PaddingValues(bottom = when {
                hasRelated || hasPeopleTabs -> 24.dp
                else -> 88.dp
            }),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "vueo-hero:$mediaKey") {
                Box(Modifier.onFocusChanged { heroFocused = it.hasFocus }.focusGroup()
                    .then(sectionNavigation(null, firstBelowHero?.let { belowIndex(it) to it }))) {
                VueoDetailHero(
                    state = state,
                    heroHeight = heroHeight,
                    playRequester = playRequester,
                    listRequester = listRequester,
                    downRequester = firstBelowHero,
                    onPlay = onPlay,
                    onOpenSynopsis = if (active && synopsis != null) ({ synopsisOpen = true }) else null,
                    onToggleList = onToggleList,
                    onToggleWatched = onToggleWatched,
                )
                }
            }

            if (hasSeasons) {
                item(key = "vueo-seasons:$mediaKey") {
                    Box(sectionNavigation(0 to playRequester, firstBelowSeasons?.let { belowIndex(it) to it })) {
                    VueoDetailSeasonTabs(
                        seasons = state.seasons,
                        selectedSeason = state.selectedSeason,
                        sectionRequester = seasonRequester,
                        upRequester = playRequester,
                        downRequester = firstBelowSeasons,
                        onSelect = onSeasonSelected,
                    )
                    }
                }
            }

            if (hasEpisodes) {
                item(key = "vueo-episodes:$mediaKey:${state.selectedSeason}") {
                    Box(sectionNavigation(
                        if (hasSeasons) 1 to seasonRequester else 0 to playRequester,
                        firstBelowEpisodes?.let { belowIndex(it) to it },
                        episodeRanges = true,
                    ).bringIntoViewResponder(episodeRowResponder)) {
                    VueoDetailEpisodes(
                        media = state.item,
                        episodes = state.episodes,
                        episodeRatings = state.episodeRatings,
                        selectedEpisode = state.selectedEpisode,
                        history = state.history,
                        watchedEpisodeKeys = state.watchedEpisodeKeys,
                        onManageEpisodes = onManageEpisodes,
                        sectionRequester = episodeRequester,
                        upRequester = if (hasSeasons) seasonRequester else playRequester,
                        downRequester = firstBelowEpisodes,
                        onFocused = onEpisodeFocused,
                        onOpen = onEpisodeSelected,
                        onToolbarFocus = { episodeToolbarFocused = it },
                    )
                    }
                }
            } else if (state.item.isDetailSeries() && !state.loading && state.item.episodes.isEmpty()) {
                item(key = "vueo-episodes-empty:$mediaKey") {
                    VueoDetailMessage("Episodes are not available for this title yet.")
                }
            }

            if (hasPeopleTabs) {
                item(key = "vueo-people-tabs:$mediaKey") {
                    val upIndex = when {
                        hasEpisodes -> if (hasSeasons) 2 else 1
                        hasSeasons -> 1
                        else -> 0
                    }
                    Box(
                        if (hasRelated) Modifier else Modifier.heightIn(min = alignedSectionMinHeight),
                    ) {
                        VueoDetailCastCompanyTabs(
                            mediaKey = mediaKey,
                            cast = people,
                            production = state.item.productionCompanies,
                            networks = state.item.networks,
                            sectionRequester = peopleContentRequester,
                            lastCardRequester = lastPeopleCardRequester,
                            upRequester = peopleUp,
                            downRequester = if (hasRelated) relatedContentRequester else null,
                            onMoveUp = { revealAndFocus(upIndex, peopleUp) },
                            onMoveDown = if (hasRelated) ({ revealAndFocus(relatedIndex, relatedContentRequester) }) else null,
                            onOpenCast = { person ->
                                onOpenEntity(MediaEntityTarget(kind = MediaEntityKind.ACTOR, name = person.name))
                            },
                            onOpenCompany = { company, isNetwork ->
                                onOpenEntity(MediaEntityTarget(
                                    kind = if (isNetwork) MediaEntityKind.NETWORK else MediaEntityKind.COMPANY,
                                    name = company.name,
                                    tmdbId = company.tmdbId,
                                ))
                            },
                        )
                    }
                }
            }

            if (hasRelated) {
                item(key = "vueo-related:$mediaKey") {
                    val relatedUpIndex = when {
                        hasPeopleTabs -> peopleIndex
                        hasEpisodes -> if (hasSeasons) 2 else 1
                        hasSeasons -> 1
                        else -> 0
                    }
                    Box(
                        Modifier.heightIn(min = alignedSectionMinHeight)
                            .then(sectionNavigation(relatedUpIndex to relatedUpRequester, null, relatedBoundary = true))
                            .bringIntoViewResponder(episodeRowResponder),
                    ) {
                        VueoDetailRelatedSection(
                            items = state.related,
                            sectionRequester = relatedContentRequester,
                            upRequester = relatedUpRequester,
                            usesTmdb = state.tmdbMoreLikeThisEnabled,
                            onOpen = onOpenRelated,
                        )
                    }
                }
            }

        }

        }

        if (state.loading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 28.dp, end = 36.dp)
                    .size(22.dp),
                color = TvDesign.Accent,
                strokeWidth = 2.dp,
            )
        }

        AnimatedVisibility(
            visible = active && synopsisOpen && synopsis != null,
            modifier = Modifier.align(Alignment.CenterEnd),
            enter = fadeIn(tween(180)) + slideInHorizontally(tween(180, easing = TvMotion.EaseOut)) { it / 8 },
            exit = fadeOut(tween(130)) + slideOutHorizontally(tween(130)) { it / 8 },
        ) {
            if (synopsis != null) {
                TvDetailSynopsisPanel(synopsis, synopsisRequester, active && synopsisOpen)
            }
        }
    }
}

@Composable
private fun TvDetailSynopsisPanel(synopsis: String, requester: FocusRequester, active: Boolean) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val scrollStep = with(LocalDensity.current) { 56.dp.toPx() }
    LaunchedEffect(active) {
        if (active) requester.requestFocus()
    }
    Column(
        modifier = Modifier
            .fillMaxWidth(.44f)
            .fillMaxHeight()
            .background(TvDesign.SurfaceElevated.copy(alpha = .97f))
            .focusRequester(requester)
            .focusProperties {
                up = FocusRequester.Cancel
                down = FocusRequester.Cancel
                left = FocusRequester.Cancel
                right = FocusRequester.Cancel
            }
            .onPreviewKeyEvent { event ->
                val direction = when (event.key) {
                    Key.DirectionUp -> -1
                    Key.DirectionDown -> 1
                    else -> return@onPreviewKeyEvent false
                }
                if (active && event.type == KeyEventType.KeyDown) {
                    scope.launch { scroll.animateScrollBy(direction * scrollStep, TvCatalogMotion.scrollAnimation()) }
                }
                true
            }
            .focusable(active)
            .padding(horizontal = 30.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Sinopsis", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
        Text(
            synopsis,
            modifier = Modifier.verticalScroll(scroll),
            color = Color.White.copy(alpha = .90f),
            fontSize = 16.sp,
            lineHeight = 24.sp,
        )
    }
}
