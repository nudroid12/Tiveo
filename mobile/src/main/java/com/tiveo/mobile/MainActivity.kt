package com.tiveo.mobile

import androidx.compose.ui.graphics.toArgb

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import com.tiveo.shared.core.diagnostics.RuntimeDiagnostics
import com.tiveo.mobile.core.extensions.normalizeStremioAddonManifestUrl
import com.tiveo.mobile.core.storage.SettingsStore
import com.tiveo.mobile.ui.TiveoApp
import com.tiveo.mobile.ui.TiveoPalette
import com.tiveo.mobile.ui.theme.TiveoTheme

class MainActivity : ComponentActivity() {
    private var appearanceObserver: AutoCloseable? = null
    private val pendingAccountReturn = mutableStateOf<String?>(null)
    private val pendingAddonManifestUrl = mutableStateOf<String?>(null)

    private fun captureAddonIntent(sourceIntent: Intent?) {
        if (sourceIntent?.action != Intent.ACTION_VIEW) return
        val uri = sourceIntent.data
        if (uri?.scheme == "tiveo" && uri.host == "account" && uri.path == "/confirmed") {
            val fragment = uri.fragment.orEmpty()
            val failed = uri.getQueryParameter("error") != null || fragment.startsWith("error=") || fragment.contains("&error=")
            pendingAccountReturn.value = if (failed) "The email link could not be confirmed. Request a fresh email link." else
                "Email link opened. Sign in with your email and password."
            // Never retain callback fragments containing credentials in Activity state.
            setIntent(Intent(sourceIntent).apply { data = null })
            return
        }
        val normalized = normalizeStremioAddonManifestUrl(sourceIntent.dataString) ?: return
        pendingAddonManifestUrl.value = normalized
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) captureAddonIntent(intent)
        RuntimeDiagnostics.install(applicationContext)

        val settingsStore = SettingsStore(applicationContext)
        appearanceObserver = settingsStore.observeAppearance { theme, accent ->
            TiveoPalette.applyTheme(theme)
            TiveoPalette.applyAccent(accent)
            // Keep native navigation chrome in the same palette where the OS permits it.
            window.navigationBarColor = TiveoPalette.Nav.toArgb()
            window.statusBarColor = TiveoPalette.Background.toArgb()
        }

        setContent {
            TiveoTheme {
                TiveoApp(
                    pendingAccountReturn = pendingAccountReturn.value,
                    onPendingAccountReturnConsumed = { pendingAccountReturn.value = null },
                    pendingAddonManifestUrl = pendingAddonManifestUrl.value,
                    onPendingAddonManifestConsumed = {
                        pendingAddonManifestUrl.value = null
                        setIntent(
                            Intent(intent).apply {
                                data = null
                            }
                        )
                    },
                )
            }
        }
    }

    override fun onDestroy() {
        appearanceObserver?.close()
        appearanceObserver = null
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureAddonIntent(intent)
    }
}
