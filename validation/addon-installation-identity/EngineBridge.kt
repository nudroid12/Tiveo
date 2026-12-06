package com.tiveo.shared.core.extensions

class UnifiedMediaEngine {
    private val registry = com.tiveo.shared.core.extensions.InstalledExtensionRegistry()
    fun stremioAddons() = registry.installed()
    fun install(extension: MediaExtension, enabledState: (() -> Boolean)? = null) = registry.install(extension, enabledState)
    fun uninstall(id: String) { registry.uninstall(id) }
    fun setExtensionEnabled(id: String, enabled: Boolean) { registry.setEnabled(id, enabled) }
    fun isExtensionEnabled(id: String) = registry.isEnabled(id)
}
