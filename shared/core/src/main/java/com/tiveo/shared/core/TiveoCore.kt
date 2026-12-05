package com.tiveo.shared.core

enum class TiveoClient {
    MOBILE,
    TV,
}

data class CoreHandshake(
    val client: TiveoClient,
    val coreName: String,
    val coreApi: Int,
) {
    val message: String
        get() = "${client.name} connected to $coreName API $coreApi"
}

object TiveoCore {
    const val NAME = "TIVEO Shared Core"
    const val API = 1

    fun handshake(client: TiveoClient): CoreHandshake =
        CoreHandshake(
            client = client,
            coreName = NAME,
            coreApi = API,
        )
}
