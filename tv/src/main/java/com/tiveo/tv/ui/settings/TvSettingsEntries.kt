package com.tiveo.tv.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.tiveo.shared.core.dna.UserDnaPreferences
import com.tiveo.shared.core.dna.UserDnaSnapshot
import com.tiveo.shared.core.extensions.CatalogDiscoveryCache
import com.tiveo.shared.core.enrichment.MdblistClient
import com.tiveo.shared.core.enrichment.TmdbEnhancementClient
import com.tiveo.shared.core.plugin.PluginRepositoryDescriptor
import com.tiveo.shared.core.plugin.PluginHealthStore
import com.tiveo.shared.core.plugin.PluginProviderDescriptor
import com.tiveo.shared.core.plugin.ProviderCodeStore
import com.tiveo.shared.core.plugin.providerHealthSortKey
import com.tiveo.shared.core.profile.ProfileAvatarCatalog
import com.tiveo.shared.core.source.SourceDiscoveryCache
import com.tiveo.shared.core.storage.AppAccent
import com.tiveo.shared.core.storage.AppTheme
import com.tiveo.shared.core.storage.PlayerVideoFit
import com.tiveo.shared.core.storage.PreferredQuality
import com.tiveo.shared.core.storage.SubtitleLanguage
import com.tiveo.shared.core.storage.SubtitleSize
import com.tiveo.shared.core.storage.SubtitleVisibility
import com.tiveo.shared.core.storage.TiveoBackupManager
import com.tiveo.tv.BuildConfig
import com.tiveo.tv.core.TvRuntime
import com.tiveo.tv.ui.TvDesign
import com.tiveo.tv.ui.TvSidebarPreferences
import com.tiveo.tv.ui.TvSidebarStyle
import com.tiveo.tv.update.TvUpdateManager
import com.tiveo.tv.update.TvUpdateRelease
import kotlinx.coroutines.launch
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal fun toggleEntry(
    id: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onChanged: (Boolean) -> Unit,
): TvSettingsEntry = TvSettingsEntry(
    id = id,
    title = title,
    subtitle = subtitle,
    value = if (checked) "On" else "Off",
    enabled = enabled,
    onActivate = { onChanged(!checked) },
)

internal fun choiceEntry(
    id: String,
    title: String,
    subtitle: String,
    value: String,
    previous: () -> Unit,
    next: () -> Unit,
): TvSettingsEntry = TvSettingsEntry(
    id = id,
    title = title,
    subtitle = subtitle,
    value = value,
    onPrevious = previous,
    onNext = next,
    onActivate = next,
)

internal fun configuredLabel(value: String): String = if (value.isBlank()) "Not configured" else "Configured"

internal fun shortUrl(value: String): String = runCatching {
    URI(value).host?.removePrefix("www.")?.takeIf(String::isNotBlank) ?: value
}.getOrDefault(value).take(44)

internal fun backupFileName(): String {
    val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
    return "Tiveo-TV-backup-$stamp.json"
}
