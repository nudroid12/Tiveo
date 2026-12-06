package com.tiveo.mobile.core

import android.content.Context
import com.tiveo.mobile.core.extensions.ExtensionInstaller
import com.tiveo.shared.core.extensions.AddonConfigurationReloader
import com.tiveo.mobile.core.extensions.UnifiedMediaEngine
import com.tiveo.mobile.core.plugin.PluginStore
import com.tiveo.mobile.core.plugin.ProviderCodeSyncManager
import com.tiveo.mobile.core.storage.AddonStore
import com.tiveo.mobile.core.storage.LibraryStore
import com.tiveo.mobile.core.storage.ProfileStore
import com.tiveo.mobile.core.storage.SettingsStore

internal class MobileRuntime(context: Context) {
    private val appContext = context.applicationContext
    val profileStore = ProfileStore(appContext)
    val engine = UnifiedMediaEngine { profileStore.kidsAgeLimit() }
    val store = AddonStore(appContext)
    val addonConfigurationReloader = AddonConfigurationReloader(engine, store, platform = "Mobile", loadManifest = ExtensionInstaller::installStremioAddon)
    val pluginStore = PluginStore(appContext)
    val libraryStore = LibraryStore(appContext)
    val settingsStore = SettingsStore(appContext)
    val providerCodeSync = ProviderCodeSyncManager(appContext)
}
