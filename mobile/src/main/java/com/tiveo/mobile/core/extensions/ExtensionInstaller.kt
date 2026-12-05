package com.tiveo.mobile.core.extensions

import com.tiveo.mobile.core.stremio.StremioAddonProvider

object ExtensionInstaller {
    suspend fun installStremioAddon(manifestUrl: String): MediaExtension {
        val url = com.tiveo.shared.core.stremio.StremioUrls.normalizeManifest(manifestUrl)
        return StremioAddonProvider.fromManifestUrlWithRetry(url)
    }
}
