package com.tiveo.mobile.ui

import com.tiveo.shared.core.player.SubtitleFlowDiagnostics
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
import com.tiveo.shared.core.player.SubtitleFormat
import com.tiveo.shared.core.player.SubtitleFormatPolicy
import com.tiveo.shared.core.language.LanguagePolicy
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

internal fun friendlyPlaybackError(
    error: PlaybackException,
): String {
    val message =
        error.message
            ?.takeIf {
                it.isNotBlank()
            }
    val diagnostic = generateSequence<Throwable>(error) {
        it.cause
    }.take(6)
        .joinToString(" ") { cause ->
            "${cause.javaClass.simpleName} ${cause.message.orEmpty()}"
        }

    return when {
        diagnostic
            .contains(
                "403",
                ignoreCase = true,
            ) ->
            "The stream server rejected this request. Try another source."

        diagnostic
            .contains(
                "404",
                ignoreCase = true,
            ) ->
            "This stream is no longer available. Try another source."

        diagnostic
            .contains(
                "timeout",
                ignoreCase = true,
            ) ->
            "The stream took too long to respond. Retry or choose another source."

        diagnostic.contains(
            "UnknownHost",
            ignoreCase = true,
        ) || diagnostic.contains(
            "Network is unreachable",
            ignoreCase = true,
        ) ->
            "Tiveo could not reach the stream server. Check your connection or choose another source."

        diagnostic
            .contains(
                "decoder",
                ignoreCase = true,
            ) ||
            diagnostic
                .contains(
                    "codec",
                    ignoreCase = true,
                ) ->
            "This device may not support the stream codec. Try another source."

        else ->
            message
                ?: "Playback failed. Retry or choose another source."
    }
}

internal fun formatPlaybackTime(
    positionMs: Long,
): String {
    val totalSeconds =
        (
            positionMs /
                1_000L
        ).coerceAtLeast(0L)

    val hours =
        totalSeconds / 3_600L

    val minutes =
        (
            totalSeconds %
                3_600L
        ) / 60L

    val seconds =
        totalSeconds % 60L

    return if (hours > 0L) {
        "%d:%02d:%02d".format(
            hours,
            minutes,
            seconds,
        )
    } else {
        "%d:%02d".format(
            minutes,
            seconds,
        )
    }
}

internal fun buildPlayerMediaItem(
    sourceUrl: String,
    mediaMimeType: String? = null,
    subtitles: List<SubtitleTrack>,
    preferredLanguageCode: String?,
    secondaryLanguageCode: String?,
    subtitlesOnByDefault: Boolean,
    autoSelectPreferred: Boolean,
    embeddedPriority: Boolean,
): Media3MediaItem {
    val normalizedPreferred =
        LanguagePolicy.canonicalCode(preferredLanguageCode)

    val normalizedSecondary =
        LanguagePolicy.canonicalCode(secondaryLanguageCode)

    val orderedSubtitles =
        subtitles
            .filter {
                it.url.startsWith(
                    "https://"
                )
            }
            .distinctBy {
                it.url
            }
            .sortedBy {
                subtitle ->

                subtitleLanguagePriority(
                    language =
                        subtitle.language,
                    preferred =
                        normalizedPreferred,
                    secondary =
                        normalizedSecondary,
                )
            }

    val subtitleConfigurations =
        orderedSubtitles
            .filterNot(com.tiveo.shared.core.player.LiveSmartSubs::isSmart)
            .mapIndexed {
                index,
                subtitle ->

                val builder =
                    Media3MediaItem
                        .SubtitleConfiguration
                        .Builder(
                            Uri.parse(
                                subtitle.url
                            )
                        )
                        .setId(
                            PlayerTrackPolicy.externalSubtitleSelectionId(subtitle)
                        )
                        .setLabel(
                            PlayerTrackPolicy.externalSubtitleLabel(subtitle)
                        )
                        .setLanguage(
                            LanguagePolicy.canonicalCode(subtitle.language)
                        )
                        .setMimeType(
                            subtitleMimeType(
                                url = subtitle.url,
                                declaredMimeType = subtitle.mimeType,
                            )
                        )

                val shouldMarkDefault =
                    subtitlesOnByDefault &&
                        autoSelectPreferred &&
                        !embeddedPriority &&
                        (
                            subtitleLanguagePriority(
                                language =
                                    subtitle.language,
                                preferred =
                                    normalizedPreferred,
                                secondary =
                                    normalizedSecondary,
                            ) == 0 ||
                                (
                                    normalizedPreferred == null &&
                                        index == 0
                                )
                        )

                if (shouldMarkDefault) {
                    builder.setSelectionFlags(
                        C.SELECTION_FLAG_DEFAULT
                    )
                }

                builder.build()
            }

    SubtitleFlowDiagnostics.handoff("Mobile", sourceUrl, subtitles, subtitleConfigurations.map { it.uri.toString() })

    return Media3MediaItem
        .Builder()
        .setUri(
            Uri.parse(sourceUrl)
        )
        .setMimeType(mediaMimeType)
        .setSubtitleConfigurations(
            subtitleConfigurations
        )
        .build()
}

internal fun subtitleLanguagePriority(
    language: String,
    preferred: String?,
    secondary: String?,
): Int {
    val normalized =
        LanguagePolicy.canonicalOrUnknown(language)

    return when {
        preferred != null &&
            (
                normalized == preferred ||
                    normalized.startsWith(
                        "$preferred-"
                    )
            ) -> 0

        secondary != null &&
            (
                normalized == secondary ||
                    normalized.startsWith(
                        "$secondary-"
                    )
            ) -> 1

        else -> 2
    }
}

internal fun subtitleMimeType(
    url: String,
    declaredMimeType: String? = null,
): String =
    when (SubtitleFormatPolicy.detect(url, declaredMimeType)) {
        SubtitleFormat.WEBVTT -> MimeTypes.TEXT_VTT
        SubtitleFormat.SSA -> MimeTypes.TEXT_SSA
        SubtitleFormat.TTML -> MimeTypes.APPLICATION_TTML
        SubtitleFormat.SUBRIP -> MimeTypes.APPLICATION_SUBRIP
    }

internal fun selectedVideoId(
    media: MediaItem,
    episode: EpisodeItem?,
): String? =
    if (MediaTypePolicy.isSeries(media.type)) {
        episode?.id
    } else {
        media.id
    }

internal fun playbackTitle(
    media: MediaItem,
    episode: EpisodeItem?,
): String =
    if (episode == null) {
        media.name
    } else {
        "${media.name} • S${episode.season}E${episode.episode} • ${episode.title}"
    }
