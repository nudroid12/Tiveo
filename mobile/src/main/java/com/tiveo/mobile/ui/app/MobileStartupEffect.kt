package com.tiveo.mobile.ui

import com.tiveo.mobile.core.MobileRuntime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.tiveo.mobile.core.extensions.SourceDiscoveryCache
import com.tiveo.mobile.core.extensions.CatalogDiscoveryCache
import com.tiveo.mobile.core.storage.TiveoDataMigration
import com.tiveo.mobile.core.update.TiveoUpdateManager
import kotlinx.coroutines.launch

@Composable
internal fun MobileStartupEffect(
    runtime: MobileRuntime,
    reloadConfiguredAddons: suspend () -> Unit,
    onProfileReady: () -> Unit,
    onLocalStartupComplete: () -> Unit,
    onAddonsPrepared: () -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        TiveoDataMigration.migrateIfNeeded(
            context.applicationContext
        )

        runtime.profileStore.ensureDefaultProfile()
        onProfileReady()

        CatalogDiscoveryCache
            .restoreHome(
                context.applicationContext
            )

        SourceDiscoveryCache
            .clearExpired()

        if (
            runtime.settingsStore
                .automaticUpdateChecksEnabled()
        ) {
            launch {
                TiveoUpdateManager.check(
                    context = context.applicationContext,
                    force = false,
                )
            }
        }

        runtime.store.seedDevelopmentDefaultsIfNeeded()

        launch {
            runtime.pluginStore.seedDevelopmentDefaultsIfNeeded()
            runtime.providerCodeSync.syncMissing(
                runtime.pluginStore.repositories()
            )
        }

        // Local startup is complete at this point. Do not hold the entire app on
        // remote addon manifests; cached Home can render while addon preparation
        // runs through the same bounded coordinator as account/import reloads.
        onLocalStartupComplete()

        launch {
            reloadConfiguredAddons()

            // Trigger one catalog/search refresh after the configured addon set
            // has settled. Avoid restarting Home once per manifest.
            onAddonsPrepared()
        }
    }
}
