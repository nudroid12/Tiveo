package com.tiveo.mobile.ui

import kotlinx.coroutines.flow.collect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.tiveo.mobile.core.extensions.SourceDiscoveryCache
import com.tiveo.mobile.core.extensions.CatalogDiscoveryCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun MobileSyncEffects(
    onLibraryChanged: () -> Unit,
    onProfileChanged: () -> Unit,
    onContentChanged: () -> Unit,
    reloadConfiguration: suspend () -> Unit,
) {
    val context = LocalContext.current
    val tiveoSync = remember { com.tiveo.shared.core.sync.TiveoSyncService.get(context) }
    DisposableEffect(tiveoSync) { tiveoSync.setForeground(true); onDispose { tiveoSync.setForeground(false) } }
    LaunchedEffect(tiveoSync) {
        tiveoSync.dataRevision.collect { revision ->
            if (revision > 0) onLibraryChanged()
        }
    }
    LaunchedEffect(tiveoSync) {
        tiveoSync.profileRevision.collect { revision -> if (revision > 0) onProfileChanged() }
    }
    LaunchedEffect(tiveoSync) {
        tiveoSync.integrationRevision.collect { revision ->
            if (revision > 0) {
                withContext(Dispatchers.IO) {
                    CatalogDiscoveryCache.clearAll(context.applicationContext)
                    SourceDiscoveryCache.clearAll()
                }
                onContentChanged()
            }
        }
    }
    LaunchedEffect(tiveoSync) {
        tiveoSync.configurationRevision.collect { revision ->
            if (revision > 0) {
                withContext(Dispatchers.IO) {
                    reloadConfiguration()
                    CatalogDiscoveryCache.clearAll(context.applicationContext)
                    SourceDiscoveryCache.clearAll()
                }
                onContentChanged()
            }
        }
    }
}
