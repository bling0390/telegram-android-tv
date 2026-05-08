package com.lingbin.telegramtv.core.tdlib

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.Closeable

class TdJsonClient(
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : Closeable {
    val clientId: Int = TdJsonNative.createClientId()

    fun send(request: JSONObject) {
        TdJsonNative.send(clientId, request.toString())
    }

    fun send(type: String, params: JSONObject = JSONObject()) {
        params.put("@type", type)
        send(params)
    }

    suspend fun receive(timeoutSeconds: Double = DEFAULT_RECEIVE_TIMEOUT_SECONDS): JSONObject? {
        return withContext(ioDispatcher) {
            TdJsonNative.receive(timeoutSeconds)?.let(::JSONObject)
        }
    }

    fun execute(request: JSONObject): JSONObject? {
        return TdJsonNative.execute(request.toString())?.let(::JSONObject)
    }

    override fun close() {
        send("close")
    }

    companion object {
        private const val DEFAULT_RECEIVE_TIMEOUT_SECONDS = 10.0
    }
}
