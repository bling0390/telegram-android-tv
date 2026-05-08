package com.lingbin.telegramtv.core.tdlib

internal object TdJsonNative {
    init {
        System.loadLibrary("tdjson")
        System.loadLibrary("tdjson_bridge")
    }

    external fun createClientId(): Int

    external fun send(clientId: Int, requestJson: String)

    external fun receive(timeoutSeconds: Double): String?

    external fun execute(requestJson: String): String?
}
