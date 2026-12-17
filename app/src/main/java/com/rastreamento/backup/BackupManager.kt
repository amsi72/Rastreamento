package com.rastreamento.backup

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.rastreamento.data.PackageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object BackupManager {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    fun toJson(packages: List<PackageEntity>): String {
        return gson.toJson(packages)
    }

    fun fromJson(json: String): Result<List<PackageEntity>> {
        if (json.isBlank()) {
            return Result.success(emptyList())
        }
        return runCatching {
            val type = object : TypeToken<List<PackageEntity>>() {}.type
            gson.fromJson<List<PackageEntity>>(json, type) ?: emptyList()
        }
    }

    suspend fun writeToUri(
        context: Context,
        uri: Uri,
        packages: List<PackageEntity>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val content = toJson(packages)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: error("Não foi possível abrir o arquivo para gravação.")
        }
    }

    suspend fun readFromUri(
        context: Context,
        uri: Uri
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            } ?: error("Não foi possível abrir o arquivo selecionado.")
        }
    }
}
