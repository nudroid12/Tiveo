package com.tiveo.tv.detail

import com.tiveo.tv.ui.theme.TvTabMarkerHost
import com.tiveo.tv.ui.theme.tvTabMarker

import com.tiveo.tv.ui.motion.*
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.relocation.BringIntoViewResponder
import androidx.compose.foundation.relocation.bringIntoViewResponder
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.tiveo.tv.ui.motion.TvFocusLazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.tiveo.shared.core.media.MediaCompany
import com.tiveo.shared.core.media.MediaItem
import com.tiveo.shared.core.media.MediaPerson
import com.tiveo.tv.ui.TvDesign
import com.tiveo.tv.ui.TvNetworkImage
import com.tiveo.tv.ui.motion.TvMotion

private enum class TiveoPeopleTab { CAST, RELATED, TRAILER }

private val TiveoCastCircle = 100.dp
private val TiveoCastItemWidth = 150.dp
private val TiveoRelatedWidth = 260.dp
private val TiveoRelatedHeight = 146.dp

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
internal fun TiveoDetailPeopleSwitcher(
    media: MediaItem,
    cast: List<MediaPerson>,
    related: List<MediaItem>,
    trailerAvailable: Boolean,
    tabsRequester: FocusRequester,
    castContentRequester: FocusRequester,
    relatedContentRequester: FocusRequester,
    trailerContentRequester: FocusRequester,
    upRequester: FocusRequester,
    downRequester: FocusRequester?,
    onOpenRelated: (MediaItem) -> Unit,
    onOpenCast: (MediaPerson) -> Unit,
    onTrailer: () -> Unit,
) {
    val available = remember(cast, related, trailerAvailable) {
        buildList {
            if (cast.isNotEmpty()) add(TiveoPeopleTab.CAST)
            if (related.isNotEmpty()) add(TiveoPeopleTab.RELATED)
            if (trailerAvailable) add(TiveoPeopleTab.TRAILER)
        }
    }
    if (available.isEmpty()) return

    var active by remember(available) { mutableStateOf(available.first()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (available.size > 1) {
            TiveoPeopleTabs(
                active = active,
                available = available,
                sectionRequester = tabsRequester,
                castContentRequester = castContentRequester,
                relatedContentRequester = relatedContentRequester,
                trailerContentRequester = trailerContentRequester,
                upRequester = upRequester,
                onTabFocused = { active = it },
            )
        } else {
            TiveoDetailSectionTitle(
                when (available.first()) {
                    TiveoPeopleTab.CAST -> "Cast"
                    TiveoPeopleTab.RELATED -> "More like this"
                    TiveoPeopleTab.TRAILER -> "Trailer"
                }
            )
        }

        Crossfade(
            targetState = active,
            animationSpec = tween(
                durationMillis = TvMotion.ELEMENT_MS,
                easing = TvMotion.EaseOut,
            ),
            label = "detail39PeopleTab",
        ) { tab ->
            when (tab) {
                TiveoPeopleTab.CAST -> TiveoCastRow(
                    cast = cast,
                    sectionRequester = castContentRequester,
                    upRequester = if (available.size > 1) tabsRequester else upRequester,
                    downRequester = downRequester,
                    onOpen = onOpenCast,
                )

                TiveoPeopleTab.RELATED -> TiveoRelatedRow(
                    items = related,
                    sectionRequester = relatedContentRequester,
                    upRequester = if (available.size > 1) tabsRequester else upRequester,
                    downRequester = downRequester,
                    onOpen = onOpenRelated,
                )

                TiveoPeopleTab.TRAILER -> TiveoTrailerRow(
                    media = media,
                    sectionRequester = trailerContentRequester,
                    upRequester = if (available.size > 1) tabsRequester else upRequester,
                    downRequester = downRequester,
                    onTrailer = onTrailer,
                )
            }
        }
    }
}

@Composable
private fun TiveoPeopleTabs(
    active: TiveoPeopleTab,
    available: List<TiveoPeopleTab>,
    sectionRequester: FocusRequester,
    castContentRequester: FocusRequester,
    relatedContentRequester: FocusRequester,
    trailerContentRequester: FocusRequester,
    upRequester: FocusRequester,
    onTabFocused: (TiveoPeopleTab) -> Unit,
) {
    val extraRequesters = remember(available) {
        available.drop(1).associateWith { FocusRequester() }
    }

TvTabMarkerHost {
    Row(
        modifier = Modifier.padding(horizontal = TiveoDetailHorizontalPadding, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        available.forEachIndexed { index, tab ->
            val requester = if (index == 0) sectionRequester else extraRequesters.getValue(tab)
            var focused by remember(tab) { mutableStateOf(false) }
            val label = when (tab) {
                TiveoPeopleTab.CAST -> "Cast"
                TiveoPeopleTab.RELATED -> "More like this"
                TiveoPeopleTab.TRAILER -> "Trailer"
            }
            Text(
                text = label,
                color = when {
                    focused -> TvDesign.White
                    active == tab -> TvDesign.Accent
                    else -> TvDesign.White.copy(alpha = .58f)
                },
                fontSize = 19.sp,
                lineHeight = 22.sp,
                fontWeight = if (focused) FontWeight.SemiBold else FontWeight.Medium,
                modifier = Modifier.tvTabMarker(active == tab)
                    .focusRequester(requester)
                    .focusProperties {
                        up = upRequester
                        down = when (tab) {
                            TiveoPeopleTab.CAST -> castContentRequester
                            TiveoPeopleTab.RELATED -> relatedContentRequester
                            TiveoPeopleTab.TRAILER -> trailerContentRequester
                        }
                    }
                    .onFocusChanged { state ->
                        focused = state.isFocused
                        if (state.isFocused) onTabFocused(tab)
                    }
                    .clickable { onTabFocused(tab) }
                    .focusable()
                    .padding(vertical = 4.dp),
            )
            if (index < available.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(27.dp)
                        .background(TvDesign.White.copy(alpha = .48f)),
                )
            }
        }
    }
}
}

@Composable
internal fun TiveoDetailCastSection(
    cast: List<MediaPerson>,
    sectionRequester: FocusRequester,
    upRequester: FocusRequester,
    downRequester: FocusRequester?,
    onOpen: (MediaPerson) -> Unit,
) {
    if (cast.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        TiveoDetailSectionTitle("Cast")
        TiveoCastRow(
            cast = cast,
            sectionRequester = sectionRequester,
            upRequester = upRequester,
            downRequester = downRequester,
            onOpen = onOpen,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun TiveoCastRow(
    cast: List<MediaPerson>,
    sectionRequester: FocusRequester,
    upRequester: FocusRequester,
    downRequester: FocusRequester?,
    listState: LazyListState = rememberLazyListState(),
    requesterForIndex: ((Int) -> FocusRequester)? = null,
    onCardFocused: (Int) -> Unit = {},
    blockFocusReveal: () -> Boolean = { false },
    onOpen: (MediaPerson) -> Unit,
) {
    val visible = remember(cast) { cast.take(20) }
    val requesters = remember(sectionRequester, visible.map { it.name + "|" + it.character.orEmpty() }) {
        visible.indices.associateWith { index -> if (index == 0) sectionRequester else FocusRequester() }
    }

    TvFocusLazyRow(
        framedFocus = true,
        state = listState,
        blockFocusReveal = blockFocusReveal,
        modifier = Modifier
            .fillMaxWidth()
            .focusRestorer { sectionRequester }
            .focusGroup(),
        contentPadding = PaddingValues(horizontal = TiveoDetailHorizontalPadding, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(visible, key = { index, person -> "$index:${person.name}:${person.character.orEmpty()}" }) { index, person ->
            TiveoCastMember(
                person = person,
                requester = requesterForIndex?.invoke(index) ?: requesters.getValue(index),
                onFocused = { onCardFocused(index) },
                upRequester = upRequester,
                downRequester = downRequester,
                onOpen = { onOpen(person) },
            )
        }
    }
}

@Composable
private fun TiveoCastMember(
    person: MediaPerson,
    requester: FocusRequester,
    upRequester: FocusRequester,
    downRequester: FocusRequester?,
    onOpen: () -> Unit,
    onFocused: () -> Unit,
) {
    var focused by remember(person.name, person.character) { mutableStateOf(false) }
    val role = person.character?.takeIf(String::isNotBlank)

    Column(
        modifier = Modifier
            .width(TiveoCastItemWidth)
            .focusRequester(requester)
            .focusProperties {
                up = upRequester
                downRequester?.let { down = it }
            }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(onClick = onOpen)
            .focusable(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(TiveoCastCircle)
                .clip(CircleShape)
                .background(
                    if (focused) TvDesign.Accent.copy(alpha = .13f)
                    else TvDesign.SurfaceRaised,
                )
                .tvFixedRowFrame(focused, CircleShape, TvDesign.Focus)
                .border(
                    width = if (focused && !isFixedRowFocus()) 2.dp else 0.dp,
                    color = if (focused && !isFixedRowFocus()) TvDesign.Focus else Color.Transparent,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (!person.profile.isNullOrBlank()) {
                TvNetworkImage(
                    url = person.profile,
                    contentDescription = person.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    fallback = TvDesign.SurfaceRaised,
                )
            } else {
                Text(
                    text = person.name.firstOrNull()?.uppercase() ?: "?",
                    color = TvDesign.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        Spacer(Modifier.height(9.dp))
        Text(
            text = person.name,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = TvDesign.White.copy(alpha = .82f),
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (!role.isNullOrBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = role,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = TvDesign.White.copy(alpha = .48f),
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun TiveoRelatedRow(
    items: List<MediaItem>,
    sectionRequester: FocusRequester,
    upRequester: FocusRequester?,
    downRequester: FocusRequester?,
    onOpen: (MediaItem) -> Unit,
) {
    var visible by remember { mutableStateOf(items.take(18)) }
    var rowFocused by remember { mutableStateOf(false) }
    val requesterCache = remember { mutableMapOf<String, FocusRequester>() }
    LaunchedEffect(items, rowFocused) {
        // Apply incoming results after the user leaves the rail so the
        // selected card cannot move or disappear during D-pad navigation.
        if (!rowFocused) visible = items.take(18)
    }
    val requesters = remember(visible) {
        val keys = visible.map { "${it.type}:${it.id}" }.toSet()
        requesterCache.keys.retainAll(keys)
        visible.indices.associateWith { index ->
            val item = visible[index]
            requesterCache.getOrPut("${item.type}:${item.id}") { FocusRequester() }
        }
    }

    val paintInset = 4.dp
    Box(Modifier.fillMaxWidth()
        .padding(start = TiveoDetailHorizontalPadding - paintInset)
        .clipToBounds()) {
        TvFocusLazyRow(
            framedFocus = true,
            focusInset = paintInset,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(sectionRequester)
                .onFocusChanged { rowFocused = it.hasFocus }
                .focusRestorer { requesters[0] ?: FocusRequester.Default }
                .focusGroup(),
            contentPadding = PaddingValues(start = paintInset, end = 18.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            itemsIndexed(visible, key = { _, item -> "${item.type}:${item.id}" }) { index, item ->
                TiveoRelatedCard(
                    item = item,
                    requester = requesters.getValue(index),
                    upRequester = upRequester,
                    downRequester = downRequester,
                    onOpen = { onOpen(item) },
                )
            }
        }
    }
}

@Composable
private fun TiveoRelatedCard(
    item: MediaItem,
    requester: FocusRequester,
    upRequester: FocusRequester?,
    downRequester: FocusRequester?,
    onOpen: () -> Unit,
) {
    var focused by remember(item.id, item.type) { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused && !isFixedRowFocus()) tvTunedFocusScale(1.02f) else 1f,
        animationSpec = tvFocusSpec(focused),
        label = "detail39RelatedScale",
    )

    Column(Modifier.width(TiveoRelatedWidth)) {
        Box(
            modifier = Modifier
                .width(TiveoRelatedWidth)
                .height(TiveoRelatedHeight)
                .zIndex(if (focused) 1f else 0f)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .focusRequester(requester)
                .focusProperties {
                    upRequester?.let { up = it }
                    downRequester?.let { down = it }
                }
                .onFocusChanged { focused = it.isFocused }
                .clickable(onClick = onOpen)
                .clip(TiveoDetailCardShape)
                .background(TvDesign.SurfaceRaised)
                .tvFixedRowFrame(focused, TiveoDetailCardShape, TvDesign.Focus)
                .border(
                    width = if (focused && !isFixedRowFocus()) 2.dp else 0.dp,
                    color = if (focused && !isFixedRowFocus()) TvDesign.Focus else Color.Transparent,
                    shape = TiveoDetailCardShape,
                ),
        ) {
            TvNetworkImage(
                url = item.background ?: item.poster,
                contentDescription = item.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                fallback = TvDesign.SurfaceRaised,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = item.name,
            color = if (focused) TvDesign.White else TvDesign.White.copy(alpha = .82f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        item.releaseInfo?.takeIf(String::isNotBlank)?.let { release ->
            Spacer(Modifier.height(2.dp))
            Text(
                text = release,
                color = TvDesign.White.copy(alpha = .65f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TiveoTrailerRow(
    media: MediaItem,
    sectionRequester: FocusRequester,
    upRequester: FocusRequester,
    downRequester: FocusRequester?,
    onTrailer: () -> Unit,
) {
    var focused by remember(media.id, media.type) { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TiveoDetailHorizontalPadding, vertical = 6.dp),
    ) {
        Box(
            modifier = Modifier
                .width(300.dp)
                .height(168.dp)
                .focusRequester(sectionRequester)
                .focusProperties {
                    up = upRequester
                    downRequester?.let { down = it }
                }
                .onFocusChanged { focused = it.isFocused }
                .clip(shape)
                .background(TvDesign.SurfaceRaised)
                .border(
                    width = if (focused) 2.dp else 0.dp,
                    color = if (focused) TvDesign.Focus else Color.Transparent,
                    shape = shape,
                )
                .clickable(onClick = onTrailer),
        ) {
            TvNetworkImage(
                url = media.background ?: media.poster,
                contentDescription = "Trailer",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                fallback = TvDesign.SurfaceRaised,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(TvDesign.Black.copy(alpha = .72f))
                    .border(1.dp, TvDesign.White.copy(alpha = .30f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "▶",
                    color = TvDesign.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = "Official Trailer",
            color = if (focused) TvDesign.White else TvDesign.White.copy(alpha = .82f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
internal fun TiveoDetailRelatedSection(
    items: List<MediaItem>,
    sectionRequester: FocusRequester,
    upRequester: FocusRequester?,
    usesTmdb: Boolean,
    onOpen: (MediaItem) -> Unit,
) {
    if (items.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 7.dp),
    ) {
        TiveoDetailSectionTitle("More Like This")
        Spacer(Modifier.height(5.dp))
        TiveoRelatedRow(
            items = items,
            sectionRequester = sectionRequester,
            upRequester = upRequester,
            downRequester = null,
            onOpen = onOpen,
        )
        Spacer(Modifier.height(1.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 18.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            Text(
                text = if (usesTmdb) "Powered by TMDB" else "Powered by Trakt",
                color = TvDesign.White.copy(alpha = .44f),
                fontSize = 9.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun TiveoDetailCompanies(
    title: String,
    companies: List<MediaCompany>,
    onOpenCompany: (MediaCompany) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 15.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TiveoDetailSectionTitle(title)
        TvFocusLazyRow(
            framedFocus = true,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = TiveoDetailHorizontalPadding, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(
                companies.take(14),
                key = { index, company -> "$title:$index:${company.name}:${company.logo.orEmpty()}" },
            ) { _, company ->
                TiveoCompanyCard(
                    company = company,
                    onOpen = { onOpenCompany(company) },
                )
            }
        }
    }
}

@Composable
private fun TiveoCompanyCard(
    company: MediaCompany,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit = {},
) {
    var focused by remember(company.name) { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused && !isFixedRowFocus()) tvTunedFocusScale(1.03f) else 1f,
        animationSpec = tvFocusSpec(focused),
        label = "detail39CompanyScale",
    )

    Box(
        modifier = modifier
            .width(140.dp)
            .height(70.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(onClick = onOpen)
            .focusable()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .tvFixedRowFrame(focused, RoundedCornerShape(8.dp), TvDesign.Focus)
            .border(
                width = if (focused && !isFixedRowFocus()) 2.dp else 0.dp,
                color = if (focused && !isFixedRowFocus()) TvDesign.Focus else Color.Transparent,
                shape = RoundedCornerShape(8.dp),
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (!company.logo.isNullOrBlank()) {
            TvNetworkImage(
                url = company.logo,
                contentDescription = company.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                fallback = Color.White,
            )
        } else {
            Text(
                text = company.name,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = Color.Black.copy(alpha = .72f),
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}


private enum class TiveoCompanyTab(val label: String) {
    CAST("Cast"), PRODUCTION("Production"), NETWORK("Network"),
}

/** One stable content area for the three requested tabs. */
@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
internal fun TiveoDetailCastCompanyTabs(
    mediaKey: String,
    cast: List<MediaPerson>,
    production: List<MediaCompany>,
    networks: List<MediaCompany>,
    sectionRequester: FocusRequester,
    upRequester: FocusRequester,
    downRequester: FocusRequester?,
    onMoveUp: () -> Unit,
    onMoveDown: (() -> Unit)?,
    onCenterContent: (Float, Float) -> Unit,
    onOpenCast: (MediaPerson) -> Unit,
    onOpenCompany: (MediaCompany, Boolean) -> Unit,
) {
    val available = buildList {
        if (cast.isNotEmpty()) add(TiveoCompanyTab.CAST)
        if (production.isNotEmpty()) add(TiveoCompanyTab.PRODUCTION)
        if (networks.isNotEmpty()) add(TiveoCompanyTab.NETWORK)
    }
    if (available.isEmpty()) return
    var selected by remember(mediaKey) { mutableStateOf(available.first()) }
    val active = selected.takeIf { it in available } ?: available.first()
    val tabRequesters = remember(mediaKey, available, sectionRequester) {
        available.associateWith { if (it == available.first()) sectionRequester else FocusRequester() }
    }
    val contentRequesters = remember(mediaKey) {
        TiveoCompanyTab.entries.associateWith { FocusRequester() }
    }
    val cardRequesters = remember(mediaKey) {
        TiveoCompanyTab.entries.associateWith { mutableMapOf<Int, FocusRequester>() }
    }
    val lastFocusedKeys = remember(mediaKey) { mutableStateMapOf<TiveoCompanyTab, String>() }
    val cardKeys = remember(cast, production, networks) {
        mapOf(
            TiveoCompanyTab.CAST to cast.take(20).map { "${it.name}:${it.character.orEmpty()}" },
            TiveoCompanyTab.PRODUCTION to production.take(14).map { "${it.tmdbId}:${it.name}" },
            TiveoCompanyTab.NETWORK to networks.take(14).map { "${it.tmdbId}:${it.name}" },
        )
    }
    fun requesterForCard(tab: TiveoCompanyTab, index: Int): FocusRequester =
        if (index == 0) contentRequesters.getValue(tab)
        else cardRequesters.getValue(tab).getOrPut(index) { FocusRequester() }

    // Keep each tab's row state accessible before entering its lazy content.
    val castListState = rememberLazyListState()
    val productionListState = rememberLazyListState()
    val networkListState = rememberLazyListState()
    val focusScope = rememberCoroutineScope()
    var enterContentJob by remember(mediaKey) { mutableStateOf<Job?>(null) }
    var sectionFocused by remember(mediaKey) { mutableStateOf(false) }
    var centeredForVisit by remember(mediaKey) { mutableStateOf(false) }
    var blockContentReveal by remember(mediaKey) { mutableStateOf(false) }
    var contentTop by remember(mediaKey) { mutableStateOf(0f) }
    var contentHeight by remember(mediaKey) { mutableStateOf(0f) }
    val relocationBoundary = remember(mediaKey) {
        object : BringIntoViewResponder {
            override fun calculateRectForParent(localRect: Rect): Rect = Rect.Zero
            override suspend fun bringChildIntoView(localRect: () -> Rect?) { }
        }
    }
    LaunchedEffect(sectionFocused) {
        if (!sectionFocused) {
            withFrameNanos { }
            if (!sectionFocused) {
                enterContentJob?.cancel()
                centeredForVisit = false
                blockContentReveal = false
            }
        } else if (!centeredForVisit) {
            val (top, height) = snapshotFlow { contentTop to contentHeight }.first { it.second > 0f }
            centeredForVisit = true
            onCenterContent(top, height)
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth()
            .bringIntoViewResponder(relocationBoundary)
            .onFocusChanged { sectionFocused = it.hasFocus }
            .focusGroup()
            .padding(top = 14.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
TvTabMarkerHost {
        Row(
            modifier = Modifier.padding(horizontal = TiveoDetailHorizontalPadding, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            available.forEachIndexed { index, tab ->
                var focused by remember(mediaKey, tab) { mutableStateOf(false) }
                Text(
                    text = tab.label,
                    color = if (focused) TvDesign.White else TvDesign.Muted,
                    fontSize = 19.sp,
                    lineHeight = 22.sp,
                    fontWeight = if (focused) FontWeight.SemiBold else FontWeight.Medium,
                    modifier = Modifier.tvTabMarker(active == tab)
                        .focusRequester(tabRequesters.getValue(tab))
                        .focusProperties {
                            up = upRequester
                            down = contentRequesters.getValue(active)
                            left = available.getOrNull(index - 1)?.let(tabRequesters::getValue) ?: FocusRequester.Cancel
                            right = available.getOrNull(index + 1)?.let(tabRequesters::getValue) ?: FocusRequester.Cancel
                        }
                        .onPreviewKeyEvent { event ->
                            when (event.key) {
                                Key.DirectionDown -> {
                                    if (event.type == KeyEventType.KeyDown && enterContentJob?.isActive != true) {
                                        val contentTab = active
                                        enterContentJob = focusScope.launch {
                                            val rowState = when (contentTab) {
                                                TiveoCompanyTab.CAST -> castListState
                                                TiveoCompanyTab.PRODUCTION -> productionListState
                                                TiveoCompanyTab.NETWORK -> networkListState
                                            }
                                            val keys = cardKeys.getValue(contentTab)
                                            val targetIndex = lastFocusedKeys[contentTab]?.let(keys::indexOf)?.coerceAtLeast(0) ?: 0
                                            val layout = rowState.layoutInfo
                                            val visible = layout.visibleItemsInfo.any { item ->
                                                item.index == targetIndex &&
                                                    item.offset >= layout.viewportStartOffset &&
                                                    item.offset + item.size <= layout.viewportEndOffset
                                            }
                                            if (!visible) rowState.animateScrollToItem(targetIndex)
                                            blockContentReveal = true
                                            repeat(3) {
                                                if (!focused || (selected.takeIf { it in available } ?: available.first()) != contentTab) {
                                                    blockContentReveal = false
                                                    return@launch
                                                }
                                                if (runCatching { requesterForCard(contentTab, targetIndex).requestFocus() }.getOrDefault(false)) {
                                                    return@launch
                                                }
                                                withFrameNanos { }
                                            }
                                            blockContentReveal = false
                                        }
                                    }
                                    true
                                }
                                Key.DirectionUp -> {
                                    if (event.type == KeyEventType.KeyDown) {
                                        enterContentJob?.cancel()
                                        onMoveUp()
                                    }
                                    true
                                }
                                else -> false
                            }
                        }
                        .onFocusChanged {
                            focused = it.isFocused
                            if (it.isFocused) blockContentReveal = false
                            else if (!blockContentReveal) enterContentJob?.cancel()
                        }
                        .clickable {
                            enterContentJob?.cancel()
                            blockContentReveal = false
                            selected = tab
                        }
                        .padding(vertical = 4.dp),
                )
                if (index < available.lastIndex) {
                    Box(Modifier.width(1.dp).height(27.dp).background(TvDesign.White.copy(alpha = .48f)))
                }
            }
        }
}
        // The same height prevents the page from moving when Cast changes to a shorter logo row.
        Box(
            modifier = Modifier.fillMaxWidth().height(185.dp)
                .onGloballyPositioned { coordinates ->
                    contentTop = coordinates.positionInParent().y
                    contentHeight = coordinates.size.height.toFloat()
                }.onPreviewKeyEvent { event ->
                if (event.key == Key.DirectionLeft || event.key == Key.DirectionRight) blockContentReveal = false
                if (event.key != Key.DirectionDown || onMoveDown == null) false
                else {
                    if (event.type == KeyEventType.KeyDown) onMoveDown()
                    true
                }
            },
            contentAlignment = Alignment.CenterStart,
        ) {
            when (active) {
                TiveoCompanyTab.CAST -> TiveoCastRow(
                    cast = cast,
                    sectionRequester = contentRequesters.getValue(active),
                    upRequester = tabRequesters.getValue(active),
                    downRequester = downRequester,
                    listState = castListState,
                    requesterForIndex = { requesterForCard(active, it) },
                    onCardFocused = { index -> lastFocusedKeys[active] = cardKeys.getValue(active)[index] },
                    blockFocusReveal = { blockContentReveal },
                    onOpen = onOpenCast,
                )
                TiveoCompanyTab.PRODUCTION, TiveoCompanyTab.NETWORK -> {
                    val companies = if (active == TiveoCompanyTab.PRODUCTION) production else networks
                    val firstRequester = contentRequesters.getValue(active)
                    TvFocusLazyRow(
                        framedFocus = true,
                        state = if (active == TiveoCompanyTab.PRODUCTION) productionListState else networkListState,
                        blockFocusReveal = { blockContentReveal },
                        modifier = Modifier.fillMaxWidth().focusRestorer { firstRequester }.focusGroup(),
                        contentPadding = PaddingValues(horizontal = TiveoDetailHorizontalPadding, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(companies.take(14), key = { index, company -> "$active:$index:${company.name}" }) { index, company ->
                            TiveoCompanyCard(
                                company = company,
                                onOpen = { onOpenCompany(company, active == TiveoCompanyTab.NETWORK) },
                                onFocused = { lastFocusedKeys[active] = cardKeys.getValue(active)[index] },
                                modifier = Modifier.focusRequester(requesterForCard(active, index)).focusProperties {
                                    up = tabRequesters.getValue(active)
                                    down = downRequester ?: FocusRequester.Cancel
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
