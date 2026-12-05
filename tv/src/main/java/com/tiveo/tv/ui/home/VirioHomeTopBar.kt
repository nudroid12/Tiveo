package com.tiveo.tv.home

import com.tiveo.tv.ui.TvDesign

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tiveo.tv.R

internal val TiveoTopBarHeight = 64.dp

private val topBarTabs = listOf("Home", "Search", "Library", "Settings")

internal class TiveoTopBarState {
    private val requesters = topBarTabs.associateWith { FocusRequester() }
    private val contentFocusCallbacks = mutableMapOf<String, () -> Unit>()

    var focusedTab by mutableStateOf<String?>(null)
        private set
    val hasFocus: Boolean get() = focusedTab != null
    var focusBlocked by mutableStateOf(false)
    var settingsPanelTransition by mutableStateOf(false)

    var pendingContentTab by mutableStateOf<String?>(null)
        private set

    fun requesterFor(tab: String): FocusRequester = requesters.getValue(tab)

    fun focus(tab: String): Boolean =
        runCatching { requesterFor(tab).requestFocus() }.getOrDefault(false)

    fun updateFocus(tab: String, focused: Boolean) {
        if (focused && settingsPanelTransition) return
        if (focused) {
            focusedTab = tab
            pendingContentTab = null
        } else if (focusedTab == tab) {
            focusedTab = null
            pendingContentTab = null
        }
    }

    fun registerContent(tab: String, requestFocus: () -> Unit) {
        contentFocusCallbacks[tab] = requestFocus
    }

    fun unregisterContent(tab: String, requestFocus: () -> Unit) {
        if (contentFocusCallbacks[tab] === requestFocus) contentFocusCallbacks.remove(tab)
    }

    fun returnToContent(tab: String) {
        val requestFocus = contentFocusCallbacks[tab]
        pendingContentTab = if (requestFocus == null) tab else null
        requestFocus?.invoke()
    }
}

@Composable
internal fun TiveoPageContentFocus(
    topBar: TiveoTopBarState,
    tab: String,
    active: Boolean,
    onReturnToContent: () -> Unit,
) {
    val latestReturnToContent by rememberUpdatedState(onReturnToContent)
    DisposableEffect(topBar, tab, active) {
        val requestFocus = { latestReturnToContent() }
        if (active) topBar.registerContent(tab, requestFocus)
        onDispose { topBar.unregisterContent(tab, requestFocus) }
    }
    LaunchedEffect(topBar, tab, active, topBar.pendingContentTab) {
        if (active && topBar.pendingContentTab == tab) {
            withFrameNanos { }
            if (topBar.hasFocus && topBar.pendingContentTab == tab) topBar.returnToContent(tab)
        }
    }
}

@Composable
internal fun TiveoTopBar(
    state: TiveoTopBarState,
    selected: String,
    canFocus: Boolean,
    onNavigate: (String) -> Unit,
    onReturnToContent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var groupHasFocus by remember { mutableStateOf(false) }
    var retainedBarFocus by remember { mutableStateOf(false) }
    LaunchedEffect(groupHasFocus) {
        if (groupHasFocus) {
            retainedBarFocus = true
        } else {
            // Ignore brief focus loss while the D-pad moves between tabs.
            withFrameNanos { }
            withFrameNanos { }
            retainedBarFocus = false
        }
    }
    val barHasFocus = groupHasFocus || retainedBarFocus
    val barAlpha by animateFloatAsState(
        targetValue = if (barHasFocus) 1f else .82f,
        animationSpec = tween(durationMillis = 180),
        label = "topBarFocusAlpha",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(TiveoTopBarHeight)
            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .92f), Color.Transparent))),
    ) {
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = MODERN_HOME_CONTENT_START_PADDING)
                .graphicsLayer { alpha = barAlpha }
                .onFocusChanged { groupHasFocus = it.hasFocus }
                .focusGroup(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.virio_wordmark),
                contentDescription = "Tiveo",
                modifier = Modifier.padding(end = 14.dp).width(94.dp).height(28.dp),
            )
            topBarTabs.forEachIndexed { index, tab ->
                val isSelected = tab == selected
                val isFocused = canFocus && groupHasFocus && state.focusedTab == tab
                Column(
                    modifier = Modifier
                        .focusRequester(state.requesterFor(tab))
                        .focusProperties {
                            this.canFocus = canFocus && !state.settingsPanelTransition
                            left = topBarTabs.getOrNull(index - 1)?.let(state::requesterFor) ?: FocusRequester.Cancel
                            right = topBarTabs.getOrNull(index + 1)?.let(state::requesterFor) ?: FocusRequester.Cancel
                            up = FocusRequester.Cancel
                            down = FocusRequester.Cancel
                        }
                        .onFocusChanged { focus -> state.updateFocus(tab, focus.isFocused) }
                        .onPreviewKeyEvent { event ->
                            when (event.key) {
                                Key.DirectionLeft, Key.DirectionRight -> {
                                    if (canFocus && !state.settingsPanelTransition && event.type == KeyEventType.KeyDown) {
                                        val step = if (event.key == Key.DirectionLeft) -1 else 1
                                        val destination = topBarTabs.getOrNull(index + step)
                                        if (destination != null) state.focus(destination)
                                    }
                                    true
                                }
                                Key.DirectionDown -> {
                                    if (canFocus && !state.settingsPanelTransition && event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0) {
                                        onReturnToContent()
                                    }
                                    true
                                }
                                else -> false
                            }
                        }
                        .semantics { this.selected = isSelected }
                        .clickable(role = Role.Tab) {
                            if (state.settingsPanelTransition) return@clickable
                            when (tab) {
                                selected -> onReturnToContent()
                                else -> onNavigate(tab)
                            }
                        }
                        .width(IntrinsicSize.Max)
                        .then(tiveoTabIndicator(isSelected, isFocused))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (tab == "Library") "My List" else tab,
                        color = if (isFocused) Color.White else Color.White.copy(alpha = .76f),
                        fontSize = 16.sp,
                        fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

    }
}

private enum class TabIndicator { Hidden, Focused, Selected }

@Composable
private fun tiveoTabIndicator(selected: Boolean, focused: Boolean): Modifier {
    val indicator = when {
        selected -> TabIndicator.Selected
        focused -> TabIndicator.Focused
        else -> TabIndicator.Hidden
    }
    val transition = updateTransition(indicator, label = "topBarTabIndicator")
    val lineFraction by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 210) },
        label = "topBarTabLine",
    ) { if (it == TabIndicator.Selected) 1f else 0f }
    val dotFraction by transition.animateFloat(
        transitionSpec = {
            if (initialState == TabIndicator.Selected || targetState == TabIndicator.Selected) {
                tween(durationMillis = 210)
            } else {
                snap()
            }
        },
        label = "topBarTabDot",
    ) { if (it == TabIndicator.Focused) 1f else 0f }

    return Modifier.drawBehind {
        val lineWidth = (size.width - 20.dp.toPx()).coerceAtLeast(0f) * .60f
        val width = lineWidth * lineFraction + 4.dp.toPx() * dotFraction
        if (width <= 0f) return@drawBehind

        val center = Offset(size.width / 2f, size.height - 3.dp.toPx())
        val strokeWidth = 2.dp.toPx() * (1f + dotFraction)
        if (width <= strokeWidth) {
            drawCircle(color = TvDesign.Accent, radius = width / 2f, center = center)
        } else {
            val halfLength = (width - strokeWidth) / 2f
            drawLine(
                color = TvDesign.Accent,
                start = center.copy(x = center.x - halfLength),
                end = center.copy(x = center.x + halfLength),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}
