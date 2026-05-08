package com.lingbin.telegramtv.core.tdlib

import com.lingbin.telegramtv.core.model.AuthState
import com.lingbin.telegramtv.core.model.QrLoginSession
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.Closeable

class TdAuthGateway(
    private val client: TdJsonClient,
    private val parameters: TdLibParameters,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : Closeable {
    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
    private val authState = MutableStateFlow<AuthState>(AuthState.Checking)
    private val qrLoginSession = MutableStateFlow<QrLoginSession?>(null)
    private var receiveJob: Job? = null

    fun observeAuthState(): StateFlow<AuthState> = authState

    fun observeQrLoginSession(): StateFlow<QrLoginSession?> = qrLoginSession

    fun start() {
        if (receiveJob != null) return

        receiveJob = scope.launch {
            try {
                client.send("getAuthorizationState")
                while (true) {
                    val update = client.receive(timeoutSeconds = RECEIVE_TIMEOUT_SECONDS) ?: continue
                    handleUpdate(update)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                authState.value = AuthState.Error(error.message ?: "TDLib authorization failed.")
            }
        }
    }

    suspend fun hasActiveSession(timeoutMs: Long = DEFAULT_AUTH_CHECK_TIMEOUT_MS): Boolean {
        start()
        val settledState = withTimeoutOrNull(timeoutMs) {
            authState.first { it != AuthState.Checking }
        }
        return settledState == AuthState.LoggedIn
    }

    suspend fun requestQrLogin(): QrLoginSession {
        start()
        authState.value = AuthState.Checking
        qrLoginSession.value = null
        client.send(
            type = "requestQrCodeAuthentication",
            params = JSONObject().put("other_user_ids", JSONArray()),
        )
        return withTimeoutOrNull(DEFAULT_QR_LOGIN_TIMEOUT_MS) {
            qrLoginSession.first { it != null }
        } ?: error("Timed out while waiting for a TDLib QR login session.")
    }

    fun logout() {
        start()
        client.send("logOut")
    }

    private fun handleUpdate(update: JSONObject) {
        when (update.optString("@type")) {
            "updateAuthorizationState" -> handleAuthorizationState(
                update.optJSONObject("authorization_state"),
            )
            "error" -> authState.value = AuthState.Error(
                update.optString("message", "TDLib request failed."),
            )
        }
    }

    private fun handleAuthorizationState(state: JSONObject?) {
        when (val type = state?.optString("@type").orEmpty()) {
            "authorizationStateWaitTdlibParameters" -> {
                authState.value = AuthState.Checking
                client.send(parameters.toSetTdlibParametersRequest())
            }
            "authorizationStateWaitEncryptionKey" -> {
                authState.value = AuthState.Checking
                client.send(
                    type = "checkDatabaseEncryptionKey",
                    params = JSONObject().put("encryption_key", ""),
                )
            }
            "authorizationStateWaitPhoneNumber" -> {
                authState.value = AuthState.LoggedOut
            }
            "authorizationStateWaitOtherDeviceConfirmation" -> {
                val link = state?.optString("link").orEmpty()
                if (link.isBlank()) {
                    authState.value = AuthState.Error("TDLib did not provide a QR login link.")
                    return
                }
                qrLoginSession.value = QrLoginSession(
                    link = link,
                    expiresAtEpochMs = System.currentTimeMillis() + QR_REFRESH_WINDOW_MS,
                )
                authState.value = AuthState.LoggedOut
            }
            "authorizationStateReady" -> {
                qrLoginSession.value = null
                authState.value = AuthState.LoggedIn
            }
            "authorizationStateLoggingOut",
            "authorizationStateClosing" -> authState.value = AuthState.Checking
            "authorizationStateClosed" -> {
                qrLoginSession.value = null
                authState.value = AuthState.LoggedOut
            }
            "authorizationStateWaitCode",
            "authorizationStateWaitPassword",
            "authorizationStateWaitRegistration" -> {
                authState.value = AuthState.Error("Unsupported Telegram authorization state: $type")
            }
            else -> authState.value = AuthState.Error("Unknown Telegram authorization state: $type")
        }
    }

    override fun close() {
        scope.cancel()
        client.close()
    }

    companion object {
        private const val RECEIVE_TIMEOUT_SECONDS = 1.0
        private const val DEFAULT_AUTH_CHECK_TIMEOUT_MS = 5_000L
        private const val DEFAULT_QR_LOGIN_TIMEOUT_MS = 10_000L
        private const val QR_REFRESH_WINDOW_MS = 55_000L
    }
}
