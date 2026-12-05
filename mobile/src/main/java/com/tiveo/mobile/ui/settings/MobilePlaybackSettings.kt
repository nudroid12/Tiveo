package com.tiveo.mobile.ui

import com.tiveo.shared.ui.appearance.AppAppearance

// VUEO DNA OPTIONAL SETTINGS PATCH - 2026-08-29

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tiveo.mobile.BuildConfig
import com.tiveo.mobile.core.extensions.CatalogDiscoveryCache
import com.tiveo.mobile.core.extensions.SourceDiscoveryCache
import com.tiveo.mobile.core.extensions.UnifiedMediaEngine
import com.tiveo.mobile.core.enrichment.MdblistClient
import com.tiveo.mobile.core.enrichment.TmdbEnhancementClient
import com.tiveo.mobile.core.dna.UserDnaEngine
import com.tiveo.mobile.core.dna.UserDnaPreferences
import com.tiveo.mobile.core.dna.UserDnaSnapshot
import com.tiveo.mobile.core.plugin.PluginStore
import com.tiveo.mobile.core.storage.AppAccent
import com.tiveo.mobile.core.storage.AppTheme
import com.tiveo.mobile.core.storage.LibraryStore
import com.tiveo.mobile.core.storage.ProfileStore
import com.tiveo.mobile.core.storage.PreferredQuality
import com.tiveo.mobile.core.storage.PlayerOrientation
import com.tiveo.mobile.core.storage.SettingsStore
import com.tiveo.mobile.core.storage.SubtitleLanguage
import com.tiveo.mobile.core.storage.SubtitleSize
import com.tiveo.mobile.core.storage.SubtitleVisibility
import com.tiveo.shared.core.storage.TiveoBackupManager
import com.tiveo.mobile.core.update.TiveoUpdateManager
import com.tiveo.mobile.core.update.TiveoUpdateStore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun PlaybackSettingsScreen(
    settingsStore: SettingsStore,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var resume by remember {
        mutableStateOf(settingsStore.resumePlaybackEnabled())
    }
    var quality by remember {
        mutableStateOf(settingsStore.preferredQuality())
    }
    var showQualityDialog by remember {
        mutableStateOf(false)
    }
    var orientation by remember {
        mutableStateOf(
            settingsStore.playerOrientation()
        )
    }
    var autoRecovery by remember {
        mutableStateOf(
            settingsStore.autoSourceRecoveryEnabled()
        )
    }
    var autoPlayNextEpisode by remember {
        mutableStateOf(
            settingsStore.autoPlayNextEpisodeEnabled()
        )
    }
    var skipSegments by remember {
        mutableStateOf(settingsStore.skipSegmentsEnabled())
    }
    var showOrientationDialog by remember {
        mutableStateOf(false)
    }
    var seekSensitivity by remember {
        mutableStateOf(context.seekGestureSensitivity())
    }
    var showSeekSensitivityDialog by remember {
        mutableStateOf(false)
    }
    var contentWarnings by remember(settingsStore) {
        context.migrateLegacyContentWarningsToShared(settingsStore)
        mutableStateOf(settingsStore.contentWarningsEnabled())
    }

    if (showQualityDialog) {
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            title = { Text("Preferred Quality") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    PreferredQuality.values().forEach { option ->
                        TiveoChoiceRow(
                            label = option.label,
                            selected = quality == option,
                            onClick = {
                                quality = option
                                settingsStore.setPreferredQuality(option)
                                showQualityDialog = false
                            },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) {
                    Text("Close")
                }
            },
        )
    }

    if (showOrientationDialog) {
        AlertDialog(
            onDismissRequest = {
                showOrientationDialog = false
            },
            title = {
                Text("Player Orientation")
            },
            text = {
                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(4.dp),
                ) {
                    PlayerOrientation.values()
                        .forEach { option ->
                            TiveoChoiceRow(
                                label = option.label,
                                selected =
                                    orientation == option,
                                onClick = {
                                    orientation = option
                                    settingsStore
                                        .setPlayerOrientation(
                                            option
                                        )
                                    showOrientationDialog =
                                        false
                                },
                            )
                        }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showOrientationDialog = false
                    },
                ) {
                    Text("Close")
                }
            },
        )
    }

    if (showSeekSensitivityDialog) {
        AlertDialog(
            onDismissRequest = {
                showSeekSensitivityDialog = false
            },
            title = {
                Text("Seek Gesture Sensitivity")
            },
            text = {
                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(4.dp),
                ) {
                    SeekGestureSensitivity.values()
                        .forEach { option ->
                            TiveoChoiceRow(
                                label = when (option) {
                                    SeekGestureSensitivity.LOW ->
                                        "Low • precise"
                                    SeekGestureSensitivity.NORMAL ->
                                        "Normal • balanced"
                                    SeekGestureSensitivity.HIGH ->
                                        "High • faster"
                                },
                                selected =
                                    seekSensitivity == option,
                                onClick = {
                                    seekSensitivity = option
                                    context
                                        .setSeekGestureSensitivity(
                                            option
                                        )
                                    showSeekSensitivityDialog =
                                        false
                                },
                            )
                        }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSeekSensitivityDialog = false
                    },
                ) {
                    Text("Close")
                }
            },
        )
    }

    TiveoSettingsPage(
        title = "Playback",
        subtitle = "Player behavior and quality preference.",
        onBack = onBack,
    ) {
        item {
            TiveoSettingsToggleCard(
                title = "Resume Playback",
                subtitle = "Ask to continue from a saved position when reopening a title.",
                checked = resume,
                onCheckedChange = {
                    resume = it
                    settingsStore.setResumePlaybackEnabled(it)
                },
            )
        }

        item {
            TiveoSettingsValueCard(
                title = "Preferred Quality",
                subtitle = "Prefer this resolution. Auto ranking avoids known quality below 720p unless you choose it manually.",
                value = quality.label,
                onClick = { showQualityDialog = true },
            )
        }

        item {
            TiveoSettingsValueCard(
                title = "Player Orientation",
                subtitle = "Choose how Tiveo enters playback on mobile.",
                value = orientation.label,
                onClick = {
                    showOrientationDialog = true
                },
            )
        }

        item {
            TiveoSettingsValueCard(
                title = "Seek Gesture Sensitivity",
                subtitle = "Control how far horizontal swipes seek through a video.",
                value = seekSensitivity.label,
                onClick = {
                    showSeekSensitivityDialog = true
                },
            )
        }

        item {
            TiveoSettingsToggleCard(
                title = "Content Warnings",
                subtitle = "Show available parental guidance briefly when playback starts.",
                checked = contentWarnings,
                onCheckedChange = { enabled ->
                    contentWarnings = enabled
                    settingsStore.setContentWarningsEnabled(enabled)
                },
            )
        }

        item {
            TiveoSettingsToggleCard(
                title = "Skip Intro & Ending",
                subtitle = "Show contextual skip controls when verified intro, recap, or ending timestamps are available.",
                checked = skipSegments,
                onCheckedChange = { enabled ->
                    skipSegments = enabled
                    settingsStore.setSkipSegmentsEnabled(enabled)
                },
            )
        }

        item {
            TiveoSettingsToggleCard(
                title = "Auto-play Next Episode",
                subtitle = "Start the next episode after an 8-second countdown when playback ends.",
                checked = autoPlayNextEpisode,
                onCheckedChange = { enabled ->
                    autoPlayNextEpisode = enabled
                    settingsStore
                        .setAutoPlayNextEpisodeEnabled(enabled)
                },
            )
        }

        item {
            TiveoSettingsToggleCard(
                title = "Auto Source Recovery",
                subtitle = "Try up to two ranked alternatives after an error or timeout while keeping the same timestamp.",
                checked = autoRecovery,
                onCheckedChange = { enabled ->
                    autoRecovery = enabled
                    settingsStore
                        .setAutoSourceRecoveryEnabled(
                            enabled
                        )
                },
            )
        }

        item {
            TiveoInfoCard(
                title = "Deterministic source selection",
                text = "Tiveo prioritises direct 1080p and 720p streams, accepts Auto or Unknown quality, and keeps lower known resolutions for manual selection.",
            )
        }
    }
}

@Composable
internal fun SubtitleSettingsScreen(
    settingsStore: SettingsStore,
    onBack: () -> Unit,
) {
    var font by remember { mutableStateOf(settingsStore.subtitleFontFamily()) }
    var showFontDialog by remember { mutableStateOf(false) }
    var preferred by remember {
        mutableStateOf(settingsStore.preferredSubtitleLanguage())
    }
    var secondary by remember {
        mutableStateOf(settingsStore.secondarySubtitleLanguage())
    }
    var defaultOn by remember {
        mutableStateOf(settingsStore.subtitlesOnByDefault())
    }
    var autoSelect by remember {
        mutableStateOf(settingsStore.autoSelectPreferredSubtitle())
    }
    var embeddedPriority by remember {
        mutableStateOf(settingsStore.embeddedSubtitlePriority())
    }
    var size by remember {
        mutableStateOf(settingsStore.subtitleSize())
    }
    var visibility by remember {
        mutableStateOf(settingsStore.subtitleVisibility())
    }
    var languageDialog by remember {
        mutableStateOf<SubtitleLanguageTarget?>(null)
    }
    var showSizeDialog by remember {
        mutableStateOf(false)
    }
    var showVisibilityDialog by remember {
        mutableStateOf(false)
    }
    var backgroundEnabled by remember {
        mutableStateOf(settingsStore.subtitleBackgroundEnabled())
    }
    var backgroundColor by remember {
        mutableStateOf(settingsStore.subtitleBackgroundColor())
    }
    var backgroundOpacity by remember {
        mutableStateOf(settingsStore.subtitleBackgroundOpacityPercent())
    }
    var showBackgroundColorDialog by remember {
        mutableStateOf(false)
    }
    var showBackgroundOpacityDialog by remember {
        mutableStateOf(false)
    }
    val backgroundColours = listOf(
        "Black" to 0xFF000000.toInt(),
        "Charcoal" to 0xFF202124.toInt(),
        "Blue Black" to 0xFF263238.toInt(),
        "Wine Black" to 0xFF3B1F2B.toInt(),
    )

    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = { Text("Subtitle Font") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.tiveo.shared.core.player.SubtitleFonts.ids.forEach { option ->
                        TiveoChoiceRow(
                            label = com.tiveo.shared.core.player.SubtitleFonts.label(option),
                            selected = font == option,
                            onClick = { font = option; settingsStore.setSubtitleFontFamily(option) },
                        )
                    }
                    SubtitleFontPreview(PlayerSubtitleStyleState(
                        fontFamily = font, fontSizeSp = settingsStore.subtitleFontSizeSp(),
                        bold = settingsStore.subtitleBold(), textColor = settingsStore.subtitleTextColor(),
                        outlineEnabled = settingsStore.subtitleOutlineEnabled(), outlineColor = settingsStore.subtitleOutlineColor(),
                        backgroundEnabled = backgroundEnabled, backgroundColor = backgroundColor,
                        backgroundOpacityPercent = backgroundOpacity,
                    ))
                }
            },
            confirmButton = { TextButton(onClick = { showFontDialog = false }) { Text("Close") } },
        )
    }

    languageDialog?.let { target ->
        AlertDialog(
            onDismissRequest = { languageDialog = null },
            title = {
                Text(
                    if (target == SubtitleLanguageTarget.PRIMARY) {
                        "Preferred Language"
                    } else {
                        "Secondary Language"
                    }
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    SubtitleLanguage.values().forEach { option ->
                        val selected = if (target == SubtitleLanguageTarget.PRIMARY) {
                            preferred == option
                        } else {
                            secondary == option
                        }

                        TiveoChoiceRow(
                            label = option.label,
                            selected = selected,
                            onClick = {
                                if (target == SubtitleLanguageTarget.PRIMARY) {
                                    preferred = option
                                    settingsStore.setPreferredSubtitleLanguage(option)
                                } else {
                                    secondary = option
                                    settingsStore.setSecondarySubtitleLanguage(option)
                                }
                                languageDialog = null
                            },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { languageDialog = null }) {
                    Text("Close")
                }
            },
        )
    }

    if (showVisibilityDialog) {
        AlertDialog(
            onDismissRequest = { showVisibilityDialog = false },
            title = { Text("Subtitle Visibility") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SubtitleVisibility.values().forEach { option ->
                        TiveoChoiceRow(
                            label = option.label,
                            selected = visibility == option,
                            onClick = {
                                visibility = option
                                settingsStore.setSubtitleVisibility(option)
                                showVisibilityDialog = false
                            },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVisibilityDialog = false }) {
                    Text("Close")
                }
            },
        )
    }

    if (showSizeDialog) {
        AlertDialog(
            onDismissRequest = { showSizeDialog = false },
            title = { Text("Subtitle Size") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SubtitleSize.values().forEach { option ->
                        TiveoChoiceRow(
                            label = option.label,
                            selected = size == option,
                            onClick = {
                                size = option
                                settingsStore.setSubtitleSize(option)
                                showSizeDialog = false
                            },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSizeDialog = false }) {
                    Text("Close")
                }
            },
        )
    }

    if (showBackgroundColorDialog) {
        AlertDialog(
            onDismissRequest = { showBackgroundColorDialog = false },
            title = { Text("Subtitle Background Color") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    backgroundColours.forEach { (label, colour) ->
                        TiveoChoiceRow(
                            label = label,
                            selected = (backgroundColor and 0x00FFFFFF) ==
                                (colour and 0x00FFFFFF),
                            onClick = {
                                backgroundColor = colour
                                settingsStore.setSubtitleBackgroundColor(colour)
                                showBackgroundColorDialog = false
                            },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBackgroundColorDialog = false }) {
                    Text("Close")
                }
            },
        )
    }

    if (showBackgroundOpacityDialog) {
        AlertDialog(
            onDismissRequest = { showBackgroundOpacityDialog = false },
            title = { Text("Background Opacity") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(20, 40, 60, 80, 100).forEach { option ->
                        TiveoChoiceRow(
                            label = "$option%",
                            selected = backgroundOpacity == option,
                            onClick = {
                                backgroundOpacity = option
                                settingsStore.setSubtitleBackgroundOpacityPercent(option)
                                showBackgroundOpacityDialog = false
                            },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBackgroundOpacityDialog = false }) {
                    Text("Close")
                }
            },
        )
    }

    TiveoSettingsPage(
        title = "Subtitles",
        subtitle = "Subtitle behavior is separate from subtitle providers in Content Manager.",
        onBack = onBack,
    ) {
        item {
            TiveoSettingsValueCard(
                title = "Preferred Language",
                subtitle = "First language Tiveo should prefer when subtitle tracks are available.",
                value = preferred.label,
                onClick = {
                    languageDialog = SubtitleLanguageTarget.PRIMARY
                },
            )
        }

        item {
            TiveoSettingsValueCard(
                title = "Secondary Language",
                subtitle = "Fallback language when the preferred language is unavailable.",
                value = secondary.label,
                onClick = {
                    languageDialog = SubtitleLanguageTarget.SECONDARY
                },
            )
        }

        item {
            TiveoSettingsValueCard(
                title = "Subtitle Visibility",
                subtitle = "Choose whether the player lists only your preferred language or every discovered subtitle language.",
                value = visibility.label,
                onClick = { showVisibilityDialog = true },
            )
        }

        item {
            TiveoSettingsToggleCard(
                title = "Subtitles On by Default",
                subtitle = "Prefer showing subtitles automatically when a suitable track exists.",
                checked = defaultOn,
                onCheckedChange = {
                    defaultOn = it
                    settingsStore.setSubtitlesOnByDefault(it)
                },
            )
        }

        item {
            TiveoSettingsToggleCard(
                title = "Auto Select Preferred Language",
                subtitle = "Prioritize your preferred subtitle language automatically.",
                checked = autoSelect,
                onCheckedChange = {
                    autoSelect = it
                    settingsStore.setAutoSelectPreferredSubtitle(it)
                },
            )
        }

        item {
            TiveoSettingsToggleCard(
                title = "Embedded Subtitle Priority",
                subtitle = "Prefer subtitle tracks already included in the stream before external tracks when possible.",
                checked = embeddedPriority,
                onCheckedChange = {
                    embeddedPriority = it
                    settingsStore.setEmbeddedSubtitlePriority(it)
                },
            )
        }

        item {
            TiveoSettingsValueCard(
                title = "Subtitle Font", subtitle = "Choose a font and preview subtitle text.",
                value = com.tiveo.shared.core.player.SubtitleFonts.label(font),
                onClick = { showFontDialog = true },
            )
        }
        item {
            TiveoSettingsValueCard(
                title = "Subtitle Size",
                subtitle = "Saved display size preference for the Tiveo player.",
                value = size.label,
                onClick = { showSizeDialog = true },
            )
        }

        item {
            TiveoSettingsToggleCard(
                title = "Subtitle Background",
                subtitle = "Show a solid background behind subtitle text for stronger contrast.",
                checked = backgroundEnabled,
                onCheckedChange = {
                    backgroundEnabled = it
                    settingsStore.setSubtitleBackgroundEnabled(it)
                },
            )
        }

        if (backgroundEnabled) {
            item {
                TiveoSettingsValueCard(
                    title = "Background Color",
                    subtitle = "Choose the subtitle background colour.",
                    value = backgroundColours.firstOrNull {
                        (it.second and 0x00FFFFFF) ==
                            (backgroundColor and 0x00FFFFFF)
                    }?.first ?: "Custom",
                    onClick = { showBackgroundColorDialog = true },
                )
            }

            item {
                TiveoSettingsValueCard(
                    title = "Background Opacity",
                    subtitle = "Control how strongly the video is darkened behind subtitle text.",
                    value = "$backgroundOpacity%",
                    onClick = { showBackgroundOpacityDialog = true },
                )
            }
        }

        item {
            TiveoInfoCard(
                title = "Subtitle sources",
                text = "OpenSubtitles and other subtitle addons remain in Content Manager. This page only controls how Tiveo chooses and displays discovered subtitle tracks.",
            )
        }
    }
}

@Composable
internal fun SourceSettingsScreen(
    settingsStore: SettingsStore,
    onBack: () -> Unit,
) {
    var technicalDetails by remember {
        mutableStateOf(settingsStore.showSourceTechnicalDetails())
    }

    TiveoSettingsPage(
        title = "Sources",
        subtitle = "Discovery and Smart Source behavior.",
        onBack = onBack,
    ) {
        item {
            TiveoStatusCard(
                title = "Smart Source Ranking",
                value = "Active",
                text = "Tiveo ranks direct playability, resolution, HDR, codec information, provider health, response latency, and your preferred quality.",
            )
        }

        item {
            TiveoStatusCard(
                title = "Provider Health Influence",
                value = "Active",
                text = "Healthy and responsive providers receive a ranking advantage without blocking other available sources.",
            )
        }

        item {
            TiveoSettingsToggleCard(
                title = "Technical Source Details",
                subtitle = "Show codec, HDR, and audio information on Source Picker cards.",
                checked = technicalDetails,
                onCheckedChange = {
                    technicalDetails = it
                    settingsStore.setShowSourceTechnicalDetails(it)
                },
            )
        }

        item {
            TiveoInfoCard(
                title = "Progressive discovery",
                text = "The Source Picker opens immediately and updates while providers continue searching. Slow providers do not need to block fast ones.",
            )
        }
    }
}

@Composable
internal fun AppearanceSettingsScreen(
    settingsStore: SettingsStore,
    onBack: () -> Unit,
) {
    val theme = TiveoPalette.Theme
    val accent = TiveoPalette.AccentChoice

    TiveoSettingsPage(
        title = "Appearance",
        subtitle = "Choose a dark Tiveo palette, then tune the interactive accent.",
        onBack = onBack,
    ) {
        item {
            TiveoSectionLabel("THEME")
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "All three themes stay dark and cinematic. Only the surface temperature changes.",
                    color = TiveoPalette.Muted,
                    fontSize = 11.sp,
                    maxLines = 3,
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    items(
                        count = AppTheme.entries.size,
                        key = { index -> AppTheme.entries[index].name },
                    ) { index ->
                        val option = AppTheme.entries[index]
                        TiveoThemeOption(
                            theme = option,
                            selected = theme == option,
                            onClick = {

                                settingsStore.setAppTheme(option)
                                TiveoPalette.applyTheme(option)
                            },
                        )
                    }
                }
            }
        }

        item {
            TiveoStatusCard(
                title = "Selected Theme",
                value = theme.label,
                text = when (theme) {
                    AppTheme.CHARCOAL -> "Neutral graphite charcoal. The default Tiveo cinematic look."
                    AppTheme.MIDNIGHT -> "Cool deep navy surfaces with a premium night-screen feel."
                    AppTheme.DEEP_TEAL -> "Dark petrol teal surfaces with a distinctive Tiveo character."
                },
            )
        }

        item {
            TiveoSectionLabel("ACCENT COLOR")
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Accent changes buttons, focus, progress and interactive highlights. The Tiveo logo keeps its gradient.",
                    color = TiveoPalette.Muted,
                    fontSize = 11.sp,
                    maxLines = 3,
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    items(
                        count = AppAccent.entries.size,
                        key = { index -> AppAccent.entries[index].name },
                    ) { index ->
                        val option = AppAccent.entries[index]
                        TiveoAccentOption(
                            accent = option,
                            selected = accent == option,
                            onClick = {

                                settingsStore.setAppAccent(option)
                                TiveoPalette.applyAccent(option)
                            },
                        )
                    }
                }
            }
        }

        item {
            TiveoStatusCard(
                title = "Selected Accent",
                value = accent.label,
                text = "Accent applies immediately to navigation, buttons, focus states, progress and toggles.",
            )
        }

        item {
            TiveoInfoCard(
                title = "Tiveo identity stays consistent",
                text = "The Tiveo gradient logo keeps its colors across themes and accents.",
            )
        }
    }
}

@Composable
private fun TiveoThemeOption(
    theme: AppTheme,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = AppAppearance.paletteFor(theme)
    val preview = listOf(palette.background, palette.profile)

    Card(
        modifier = Modifier.width(116.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) TiveoPalette.SurfaceStrong else TiveoPalette.Surface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Brush.linearGradient(preview))
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) TiveoPalette.Accent else Color.White.copy(alpha = .08f),
                        shape = RoundedCornerShape(11.dp),
                    )
            )

            Text(
                theme.label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )

            Text(
                if (selected) "Selected" else "Tap to use",
                color = if (selected) TiveoPalette.Accent else TiveoPalette.Muted,
                fontSize = 9.sp,
            )
        }
    }
}

@Composable
private fun TiveoAccentOption(
    accent: AppAccent,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val swatch =
        accent.composeColor()

    Card(
        modifier = Modifier
            .width(92.dp)
            .clickable(
                onClick = onClick
            ),
        shape =
            RoundedCornerShape(
                16.dp
            ),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (selected) {
                        swatch.copy(
                            alpha = .12f
                        )
                    } else {
                        TiveoPalette.Surface
                    },
            ),
    ) {
        Column(
            modifier =
                Modifier.padding(
                    14.dp
                ),
            horizontalAlignment =
                Alignment.CenterHorizontally,
            verticalArrangement =
                Arrangement.spacedBy(
                    9.dp
                ),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(
                        RoundedCornerShape(
                            50
                        )
                    )
                    .background(swatch),
            )

            Text(
                text = accent.label,
                color =
                    if (selected) {
                        TiveoPalette.Accent
                    } else {
                        Color.White
                    },
                fontSize = 12.sp,
                fontWeight =
                    if (selected) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
            )

            Text(
                text =
                    if (selected) {
                        "Selected"
                    } else {
                        "Tap to use"
                    },
                color =
                    TiveoPalette.Muted,
                fontSize = 9.sp,
            )
        }
    }
}

@Composable
internal fun SubtitleFontPreview(style: PlayerSubtitleStyleState) {
    androidx.compose.ui.viewinterop.AndroidView(
        modifier = Modifier.fillMaxWidth().height(64.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(TiveoPalette.Surface)
            .border(1.dp, Color.White.copy(alpha = .10f), RoundedCornerShape(9.dp)),
        factory = { context -> androidx.media3.ui.SubtitleView(context).apply {
            isFocusable = false
            importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO
            setApplyEmbeddedStyles(false)
            setApplyEmbeddedFontSizes(false)
            setBottomPaddingFraction(0f)
            setCues(listOf(androidx.media3.common.text.Cue.Builder()
                .setText("Contoh sari kata.")
                .setLine(.5f, androidx.media3.common.text.Cue.LINE_TYPE_FRACTION)
                .setLineAnchor(androidx.media3.common.text.Cue.ANCHOR_TYPE_MIDDLE)
                .setPosition(.5f).setPositionAnchor(androidx.media3.common.text.Cue.ANCHOR_TYPE_MIDDLE)
                .setSize(.9f).build()))
        } },
        update = { view ->
            view.setFixedTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, style.fontSizeSp.coerceIn(16, 26).toFloat())
            val background = if (style.backgroundEnabled) {
                (style.backgroundColor and 0x00FFFFFF) or
                    ((style.backgroundOpacityPercent * 255 / 100) shl 24)
            } else android.graphics.Color.TRANSPARENT
            view.setStyle(androidx.media3.ui.CaptionStyleCompat(
                style.textColor, background, android.graphics.Color.TRANSPARENT,
                if (style.outlineEnabled) androidx.media3.ui.CaptionStyleCompat.EDGE_TYPE_OUTLINE
                else androidx.media3.ui.CaptionStyleCompat.EDGE_TYPE_NONE,
                style.outlineColor,
                com.tiveo.shared.core.player.SubtitleFonts.resolve(view.context, style.fontFamily, style.bold),
            ))
        },
    )
}
