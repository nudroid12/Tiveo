package com.tiveo.mobile.core.plugin

/** Mobile compatibility facade. WHATWG URL compatibility lives in shared/core. */
object UrlCompatBridge {
    fun execute(requestJson: String): String =
        com.tiveo.shared.core.plugin.UrlCompatBridge.execute(requestJson)
}
