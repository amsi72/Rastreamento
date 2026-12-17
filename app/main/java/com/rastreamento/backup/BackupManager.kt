package com.rastreamento.backup

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rastreamento.data.PackageEntity

class BackupManager(private val context: Context) {
    private val gson = Gson()

    fun exportToJson(packages: List<PackageEntity>): String =
        gson.toJson(packages)

    fun importFromJson(json: String): List<PackageEntity> {
        val type = object : TypeToken<List<PackageEntity>>() {}.type
        return try { gson.fromJson(json, type) ?: emptyList() } catch (_: Exception) { emptyList() }
    }

    fun writeToUri(uri: Uri, json: String) {
        context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
    }

    fun readFromUri(uri: Uri): String =
        context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText() ?: ""
}