package com.tiveo.tv

import com.tiveo.tv.ui.TvDesign

import com.tiveo.shared.core.storage.SettingsStore

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.tiveo.tv.ui.TvBottomNotice
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.tiveo.tv.watchnext.TvWatchNextDeepLink
import com.tiveo.tv.watchnext.TvWatchNextPublisher
import androidx.compose.ui.Modifier
import com.tiveo.shared.core.diagnostics.RuntimeDiagnostics
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    private var appearanceObserver: AutoCloseable? = null
    private val exitHandler = Handler(Looper.getMainLooper())
    private var pendingChannelLink by mutableStateOf<String?>(null)
    private var pendingWatchNextMediaKey by mutableStateOf<String?>(null)
    private var lastExitPressMs: Long? = null
    private var showExitPrompt by mutableStateOf(false)
    private val clearExitPrompt = Runnable {
        showExitPrompt = false
        lastExitPressMs = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        RuntimeDiagnostics.install(applicationContext)
        appearanceObserver = SettingsStore(applicationContext).observeAppearance { theme, accent ->
            TvDesign.applyTheme(theme)
            TvDesign.applyAccent(accent)
        }
        pendingWatchNextMediaKey = TvWatchNextDeepLink.parseMediaKey(intent?.data)
        pendingChannelLink = intent?.data?.takeIf(com.tiveo.tv.channels.TvHomeChannels::accepts)?.toString()

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        setContent {
            Box(Modifier.fillMaxSize()) {
                TiveoTvApp(
                    onExit = ::requestExit,
                    channelLink = pendingChannelLink,
                    onChannelConsumed = { if (pendingChannelLink == it) pendingChannelLink = null },
                    watchNextMediaKey = pendingWatchNextMediaKey,
                    onWatchNextConsumed = { consumed ->
                        if (pendingWatchNextMediaKey == consumed) {
                            pendingWatchNextMediaKey = null
                        }
                    },
                )
                if (showExitPrompt) {
                    TvBottomNotice("Press Back again to exit")
                }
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
        pendingChannelLink = intent.data?.takeIf(com.tiveo.tv.channels.TvHomeChannels::accepts)?.toString()
        TvWatchNextDeepLink.parseMediaKey(intent.data)?.let { mediaKey ->
            pendingWatchNextMediaKey = mediaKey
        }
    }

    private fun requestExit() {
        val now = SystemClock.elapsedRealtime()
        val previousPress = lastExitPressMs
        if (previousPress != null && now - previousPress < 2_000L) {
            exitHandler.removeCallbacks(clearExitPrompt)
            clearExitPrompt.run()
            finish()
            return
        }
        lastExitPressMs = now
        showExitPrompt = true
        exitHandler.removeCallbacks(clearExitPrompt)
        exitHandler.postDelayed(clearExitPrompt, 2_000L)
    }

    override fun onPause() {
        exitHandler.removeCallbacks(clearExitPrompt)
        clearExitPrompt.run()
        TvWatchNextPublisher.schedule(applicationContext)
        com.tiveo.tv.channels.TvHomeChannels.schedule(applicationContext)
        super.onPause()
    }

}
