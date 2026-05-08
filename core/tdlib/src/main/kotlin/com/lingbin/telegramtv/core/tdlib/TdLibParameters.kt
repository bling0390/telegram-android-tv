package com.lingbin.telegramtv.core.tdlib

import org.json.JSONObject

data class TdLibParameters(
    val apiId: Int,
    val apiHash: String,
    val databaseDirectory: String,
    val filesDirectory: String,
    val systemLanguageCode: String,
    val deviceModel: String,
    val applicationVersion: String,
    val useMessageDatabase: Boolean = true,
    val useFileDatabase: Boolean = true,
    val useChatInfoDatabase: Boolean = true,
    val useSecretChats: Boolean = false,
) {
    fun toSetTdlibParametersRequest(): JSONObject {
        return JSONObject()
            .put("@type", "setTdlibParameters")
            .put("api_id", apiId)
            .put("api_hash", apiHash)
            .put("database_directory", databaseDirectory)
            .put("files_directory", filesDirectory)
            .put("system_language_code", systemLanguageCode)
            .put("device_model", deviceModel)
            .put("application_version", applicationVersion)
            .put("use_message_database", useMessageDatabase)
            .put("use_file_database", useFileDatabase)
            .put("use_chat_info_database", useChatInfoDatabase)
            .put("use_secret_chats", useSecretChats)
    }
}
