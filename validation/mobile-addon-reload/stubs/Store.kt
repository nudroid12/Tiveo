package com.tiveo.shared.core.storage
import java.util.concurrent.ConcurrentHashMap
class ContentManagerStore {
    fun migrateAddonCatalogIdentity(descriptor: com.tiveo.shared.core.extensions.Descriptor) = Unit
    val urls = ConcurrentHashMap.newKeySet<String>()
    val disabled = ConcurrentHashMap.newKeySet<String>()
    fun manifestUrls() = urls.toList().sorted()
    fun isAddonEnabled(url: String) = url !in disabled
}
