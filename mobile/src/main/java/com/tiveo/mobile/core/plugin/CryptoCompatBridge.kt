package com.tiveo.mobile.core.plugin

/** Mobile compatibility facade. CryptoJS compatibility lives in shared/core. */
object CryptoCompatBridge {
    fun execute(requestJson: String): String =
        com.tiveo.shared.core.plugin.CryptoCompatBridge.execute(requestJson)
}
