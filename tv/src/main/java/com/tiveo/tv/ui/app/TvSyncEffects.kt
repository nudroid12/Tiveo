package com.tiveo.tv

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.tiveo.shared.core.diagnostics.RuntimeDiagnostics
import com.tiveo.tv.core.TvRuntime
import com.tiveo.tv.watchnext.TvWatchNextPublisher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext

@Composable
internal fun TvSyncEffects(
    runtime: TvRuntime,
    navigation: TvNavigation,
    refreshTokenState: MutableIntState,
    watchNextSyncTokenState: MutableIntState,
) {
    val context = LocalContext.current
    val route by navigation.routeState
    var refreshToken by refreshTokenState
    var watchNextSyncToken by watchNextSyncTokenState

    val tiveoSync = remember { com.tiveo.shared.core.sync.TiveoSyncService.get(context) }
    DisposableEffect(tiveoSync) { tiveoSync.setForeground(true); onDispose { tiveoSync.setForeground(false) } }
    LaunchedEffect(tiveoSync) {
        tiveoSync.dataRevision.collect { revision ->
            if (revision > 0) { refreshToken++; watchNextSyncToken++ }
        }
    }
    LaunchedEffect(tiveoSync) {
        tiveoSync.profileRevision.collect { revision -> if (revision > 0) refreshToken++ }
    }
    LaunchedEffect(tiveoSync) {
        tiveoSync.integrationRevision.collect { revision ->
            if (revision > 0) {
                withContext(Dispatchers.IO) {
                    com.tiveo.shared.core.extensions.CatalogDiscoveryCache.clearAll(context.applicationContext)
                    com.tiveo.shared.core.source.SourceDiscoveryCache.clearAll()
                }
                refreshToken++
            }
        }
    }
    LaunchedEffect(tiveoSync) {
        tiveoSync.configurationRevision.collect { revision ->
            if (revision > 0) {
                withContext(Dispatchers.IO) { runtime.reloadPersistentConfiguration() }
                refreshToken++
            }
        }
    }
    LaunchedEffect(route) { tiveoSync.setPlayerActive(route == TvRoute.PLAYER) }

    LaunchedEffect(route) {
        RuntimeDiagnostics.recordScreen("TV ${route.name}")
    }

    val channelProfileId = runtime.profileStore.activeProfileId()
    LaunchedEffect(channelProfileId, refreshToken, route == TvRoute.STARTUP || route == TvRoute.PROFILE) {
        if (route != TvRoute.STARTUP && route != TvRoute.PROFILE) {
            com.tiveo.tv.channels.TvHomeChannels.schedule(context.applicationContext)
        }
    }

    LaunchedEffect(watchNextSyncToken) {
        if (watchNextSyncToken <= 0) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            TvWatchNextPublisher(context.applicationContext).sync()
        }
    }
}
