package com.tiveo.mobile.ui

import android.app.Activity
import android.net.Uri
import android.content.Context
import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.graphics.Typeface
import android.util.TypedValue
import android.os.Build
import android.os.SystemClock
import android.widget.Toast
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.media3.ui.PlayerView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.ForwardingRenderer
import androidx.media3.exoplayer.Renderer
import androidx.media3.exoplayer.text.TextOutput
import androidx.media3.common.C
import androidx.media3.common.AudioAttributes
import androidx.media3.common.text.Cue
import androidx.media3.common.text.CueGroup
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.MediaItem as Media3MediaItem
import com.tiveo.mobile.core.extensions.AddonCategory
import com.tiveo.mobile.core.extensions.ExtensionInstaller
import com.tiveo.mobile.core.extensions.primaryAddonCategory
import com.tiveo.mobile.core.extensions.ExtensionKind
import com.tiveo.mobile.core.extensions.MediaExtension
import com.tiveo.mobile.core.extensions.UnifiedMediaEngine
import com.tiveo.mobile.core.extensions.SourceRanker
import com.tiveo.mobile.core.extensions.SourceDiscoveryCache
import com.tiveo.mobile.core.extensions.CatalogDiscoveryCache
import com.tiveo.mobile.core.enrichment.MdblistClient
import com.tiveo.mobile.core.enrichment.MediaRating
import com.tiveo.mobile.core.enrichment.TmdbEnhancementClient
import com.tiveo.shared.core.enrichment.ContentWarning
import com.tiveo.shared.core.enrichment.ContentWarningRepository
import com.tiveo.shared.core.detail.DetailPeoplePolicy
import com.tiveo.shared.core.detail.DetailUpstreamPolicy
import com.tiveo.shared.core.home.HomeCatalogPolicy
import com.tiveo.shared.core.home.HomeRecommendationPolicy
import com.tiveo.shared.core.search.DiscoverCatalogPolicy
import com.tiveo.shared.core.search.DiscoverSortMode
import com.tiveo.shared.core.search.SearchResultOrderPolicy
import com.tiveo.shared.core.search.SearchMediaFilter
import com.tiveo.shared.core.recommendation.RelatedContentOrchestrator
import com.tiveo.shared.core.search.SearchOrchestrator
import com.tiveo.shared.core.search.MediaEntityKind
import com.tiveo.shared.core.search.MediaEntityTarget
import com.tiveo.shared.core.source.SourceDiscoveryEngine
import com.tiveo.shared.core.source.SourceDiscoveryRequest
import com.tiveo.mobile.core.dna.UserDnaEngine
import com.tiveo.mobile.core.dna.UserDnaPreferences
import com.tiveo.mobile.core.model.CatalogRow
import com.tiveo.mobile.BuildConfig
import com.tiveo.mobile.R
import com.tiveo.mobile.core.storage.PlaybackStore
import com.tiveo.mobile.core.storage.LibraryStore
import com.tiveo.mobile.core.storage.ProfileStore
import com.tiveo.mobile.core.storage.TiveoProfile
import com.tiveo.mobile.core.storage.LibraryPlaybackEntry
import com.tiveo.mobile.core.storage.PreferredQuality
import com.tiveo.mobile.core.storage.PlayerOrientation
import com.tiveo.mobile.core.storage.PlayerVideoFit
import com.tiveo.mobile.core.storage.SettingsStore
import com.tiveo.mobile.core.player.PlayerSkipKind
import com.tiveo.mobile.core.player.PlayerSkipRepository
import com.tiveo.mobile.core.player.PlayerSkipSegment
import com.tiveo.mobile.core.player.PlayerPlaybackPhase
import com.tiveo.mobile.core.player.PlayerSourceAssessment
import com.tiveo.mobile.core.player.PlayerSourceAudioMatch
import com.tiveo.mobile.core.player.PlayerSourcePolicy
import com.tiveo.shared.core.player.PlayerTrackPolicy
import com.tiveo.mobile.core.player.PlayerSourceRecoverySession
import com.tiveo.mobile.core.player.PLAYER_REBUFFER_TIMEOUT_MS
import com.tiveo.mobile.core.player.PLAYER_RECOVERY_SOURCE_TIMEOUT_MS
import com.tiveo.mobile.core.player.PLAYER_STARTUP_TIMEOUT_MS
import com.tiveo.mobile.core.storage.TiveoDataMigration
import com.tiveo.mobile.core.update.TiveoUpdateManager
import com.tiveo.mobile.core.model.SubtitleTrack
import com.tiveo.mobile.core.plugin.PluginStore
import com.tiveo.mobile.core.plugin.ProviderCodeSyncManager
import com.tiveo.mobile.core.plugin.ProviderCodeStore
import com.tiveo.mobile.core.plugin.ProviderHealthStatus
import com.tiveo.mobile.core.plugin.ProviderHealthRecord
import com.tiveo.mobile.core.plugin.PluginHealthStore
import com.tiveo.mobile.core.plugin.PluginSourceEngine
import com.tiveo.mobile.core.plugin.PluginRepositoryDescriptor
import com.tiveo.mobile.core.plugin.PluginRepositoryClient
import com.tiveo.mobile.core.model.EpisodeItem
import com.tiveo.mobile.core.model.MediaCompany
import com.tiveo.mobile.core.model.MediaItem
import com.tiveo.shared.core.media.MediaTypePolicy
import com.tiveo.mobile.core.model.MediaPerson
import com.tiveo.mobile.core.model.StreamSource
import com.tiveo.mobile.core.storage.AddonStore
import com.tiveo.mobile.ui.components.NetworkImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
internal fun HomeContinueWatchingSection(
    entries: List<LibraryPlaybackEntry>,
    onPlaybackClick: (LibraryPlaybackEntry) -> Unit,
    onHold: (LibraryPlaybackEntry, IntOffset) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HomeSectionHeader(title = "Continue Watching")

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cardWidth = (maxWidth * .60f).coerceAtMost(360.dp)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = entries, key = { it.mediaKey }) { entry ->
                    HomeContinueWatchingCard(
                        entry = entry,
                        cardWidth = cardWidth,
                        onClick = { onPlaybackClick(entry) },
                        onHold = { anchor -> onHold(entry, anchor) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeContinueWatchingCard(
    entry: LibraryPlaybackEntry,
    cardWidth: Dp,
    onClick: () -> Unit,
    onHold: (IntOffset) -> Unit,
) {
    val remainingLabel = homeRemainingTimeLabel(entry)
    val episodeLabel = homeEpisodeLabel(entry)
    val episodeTitle = entry.episodeTitle?.trim()?.takeIf { title ->
        title.isNotEmpty() && (episodeLabel == null || !Regex(
            """S0*${entry.season}\s*E0*${entry.episode}""",
            RegexOption.IGNORE_CASE,
        ).matches(title))
    }
    val episodeDetails = listOfNotNull(episodeLabel, episodeTitle).joinToString(" • ")

    Surface(
        modifier = Modifier
            .width(cardWidth)
            .aspectRatio(16f / 9f)
            .clickOrHoldForMenu(
                onClick = onClick,
                onHold = onHold,
            ),
        shape = RoundedCornerShape(15.dp),
        color = TiveoPalette.Surface,
    ) {
        Box {
            NetworkImage(
                url = entry.media.background ?: entry.media.poster,
                contentDescription = entry.media.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                fallbackText = entry.media.name,
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = .04f),
                                Color.Black.copy(alpha = .18f),
                                Color.Black.copy(alpha = .84f),
                            ),
                        ),
                    ),
            )

            remainingLabel?.let {
                Box(Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                    ContinueWatchingBadge(it)
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = entry.media.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 18.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (episodeDetails.isNotEmpty()) {
                        Text(
                            text = episodeDetails,
                            color = Color.White.copy(alpha = .78f),
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { entry.progressFraction.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = TiveoPalette.Accent,
                    trackColor = Color.White.copy(alpha = .38f),
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                )
            }
        }
    }
}

@Composable
private fun ContinueWatchingBadge(label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = .60f),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            color = Color.White,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

private fun homeEpisodeLabel(
    entry: LibraryPlaybackEntry,
): String? =
    if (
        entry.season != null &&
        entry.episode != null
    ) {
        "S${entry.season} E${entry.episode}"
    } else {
        null
    }

internal fun homeRemainingTimeLabel(
    entry: LibraryPlaybackEntry,
): String? {
    if (
        entry.durationMs <= 0L
    ) {
        return null
    }

    val remainingMs =
        (
            entry.durationMs -
                entry.positionMs
        )
            .coerceAtLeast(0L)

    val totalMinutes =
        remainingMs /
            (
                60L *
                    1000L
            )

    return if (
        totalMinutes >= 60L
    ) {
        val hours =
            totalMinutes / 60L

        val minutes =
            totalMinutes % 60L

        "${hours}h ${minutes}m left"
    } else {
        "${totalMinutes.coerceAtLeast(1L)}m left"
    }
}

@Composable
internal fun HomeSectionHeader(
    title: String,
    contextLabel: String? = null,
    subtitle: String? = null,
    onTrailingClick:
        (() -> Unit)? = null,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp
                ),
        verticalAlignment =
            Alignment.CenterVertically,
    ) {
        Row(
            modifier =
                Modifier.weight(1f),
            verticalAlignment =
                Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                color =
                    Color.White,
                fontWeight =
                    FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 1,
                overflow =
                    TextOverflow.Ellipsis,
            )

            contextLabel
                ?.takeIf {
                    it.isNotBlank()
                }
                ?.let {
                    label ->
                    Text(
                        text =
                            " · $label",
                        color =
                            TiveoPalette.Muted,
                        fontWeight =
                            FontWeight.Medium,
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
        }

        subtitle
            ?.takeIf {
                it.isNotBlank()
            }
            ?.let {
                trailing ->
                Text(
                    text =
                        trailing,
                    color =
                        if (
                            trailing ==
                                "See All"
                        ) {
                            TiveoPalette
                                .Accent
                        } else {
                            TiveoPalette
                                .Muted
                        },
                    fontSize =
                        if (
                            trailing ==
                                "See All"
                        ) {
                            12.sp
                        } else {
                            10.sp
                        },
                    fontWeight =
                        if (
                            trailing ==
                                "See All"
                        ) {
                            FontWeight
                                .SemiBold
                        } else {
                            FontWeight
                                .Normal
                        },
                    maxLines = 1,
                    modifier =
                        if (
                            onTrailingClick !=
                                null
                        ) {
                            Modifier
                                .clip(
                                    RoundedCornerShape(
                                        50
                                    )
                                )
                                .clickable(
                                    onClick =
                                        onTrailingClick
                                )
                                .padding(
                                    horizontal =
                                        8.dp,
                                    vertical =
                                        6.dp,
                                )
                        } else {
                            Modifier
                        },
                )
            }
    }
}

@Composable
internal fun HomeLoadingState() {
    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                12.dp
            ),
    ) {
        HomeSectionHeader(
            title =
                "Loading Tiveo",
            subtitle =
                "Refreshing catalogs",
        )

        LazyRow(
            contentPadding =
                PaddingValues(
                    horizontal = 16.dp
                ),
            horizontalArrangement =
                Arrangement.spacedBy(
                    12.dp
                ),
        ) {
            items(
                listOf(
                    1,
                    2,
                    3,
                )
            ) {
                Surface(
                    modifier =
                        Modifier
                            .width(122.dp)
                            .aspectRatio(
                                2f / 3f
                            ),
                    shape =
                        RoundedCornerShape(
                            15.dp
                        ),
                    color =
                        TiveoPalette
                            .SurfaceElevated,
                ) {}
            }
        }

        LinearProgressIndicator(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal =
                            16.dp
                    ),
            color =
                TiveoPalette.Accent,
            trackColor =
                TiveoPalette
                    .SurfaceStrong,
        )
    }
}

@Composable
internal fun EmptyHomeCard(
    hasAddons: Boolean,
    error: String?,
    onOpenContentManager:
        () -> Unit,
) {
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp
                ),
        shape =
            RoundedCornerShape(
                20.dp
            ),
        colors =
            CardDefaults
                .cardColors(
                    containerColor =
                        TiveoPalette
                            .SurfaceElevated
                ),
    ) {
        Column(
            modifier =
                Modifier.padding(
                    20.dp
                ),
            verticalArrangement =
                Arrangement.spacedBy(
                    10.dp
                ),
        ) {
            Text(
                text =
                    "CONTENT",
                color =
                    TiveoPalette.Accent,
                fontWeight =
                    FontWeight.Black,
                fontSize = 11.sp,
                letterSpacing =
                    1.4.sp,
            )

            Text(
                text =
                    if (
                        hasAddons
                    ) {
                        "No catalog loaded"
                    } else {
                        "Connect your first content source"
                    },
                color =
                    Color.White,
                fontSize = 22.sp,
                fontWeight =
                    FontWeight.Black,
            )

            Text(
                text =
                    when {
                        error != null ->
                            "Tiveo could not load a catalog right now. Open Content Manager to review your addon."

                        hasAddons ->
                            "The installed addon does not expose a catalog that can load without extra filters."

                        else ->
                            "Install an addon in Content Manager. Available catalogs will appear here automatically."
                    },
                color =
                    TiveoPalette.Muted,
            )

            Spacer(
                Modifier.height(
                    4.dp
                )
            )

            Button(
                onClick =
                    onOpenContentManager,
            ) {
                Text(
                    text =
                        "Open Content Manager"
                )
            }
        }
    }
}

private fun homeCatalogTypeLabel(
    row: CatalogRow,
): String? {
    val type =
        row.items
            .asSequence()
            .map {
                it.type
                    .trim()
                    .lowercase()
            }
            .firstOrNull {
                it.isNotBlank()
            }
            ?: return null

    return when (type) {
        "movie",
        "movies" ->
            "Movies"

        "series",
        "tv",
        "show",
        "shows" ->
            "Series"

        else ->
            type.replaceFirstChar {
                it.uppercase()
            }
    }
}

@Composable
internal fun HomePersonalizedSection(
    title: String,
    contextLabel: String,
    items: List<MediaItem>,
    onMediaClick:
        (MediaItem) -> Unit,
    onMediaHold:
        (MediaItem, IntOffset) -> Unit,
    episodeBadges: Map<String, String> = emptyMap(),
) {
    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                10.dp
            ),
    ) {
        HomeSectionHeader(
            title = title,
            contextLabel =
                contextLabel,
        )

        LazyRow(
            contentPadding =
                PaddingValues(
                    horizontal =
                        16.dp
                ),
            horizontalArrangement =
                Arrangement.spacedBy(
                    10.dp
                ),
        ) {
            items(
                items = items,
                key = {
                    "personalized:${it.type}:${it.id}"
                },
            ) {
                item ->
                MediaPoster(
                    item = item,
                    newEpisodeLabel = episodeBadges["${item.type}:${item.id}"],
                    onClick = {
                        onMediaClick(
                            item
                        )
                    },
                    onHold = {
                        anchor ->
                        onMediaHold(
                            item,
                            anchor,
                        )
                    },
                )
            }
        }
    }
}

@Composable
internal fun CatalogSection(
    row: CatalogRow,
    onMediaClick:
        (MediaItem) -> Unit,
    onMediaHold:
        (MediaItem, IntOffset) -> Unit,
    onSeeAll: () -> Unit,
) {
    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                10.dp
            ),
    ) {
        HomeSectionHeader(
            title = row.title,
            contextLabel =
                homeCatalogTypeLabel(
                    row
                ),
            subtitle = "See All",
            onTrailingClick =
                onSeeAll,
        )

        LazyRow(
            contentPadding =
                PaddingValues(
                    horizontal = 16.dp
                ),
            horizontalArrangement =
                Arrangement.spacedBy(
                    10.dp
                ),
        ) {
            items(
                items = row.items,
                key = {
                    "${row.id}:${it.id}"
                },
            ) {
                item ->
                MediaPoster(
                    item = item,
                    onClick = {
                        onMediaClick(
                            item
                        )
                    },
                    onHold = {
                        anchor ->
                        onMediaHold(
                            item,
                            anchor,
                        )
                    },
                )
            }
        }
    }
}

