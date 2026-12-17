package com.rastreamento.ml

import android.content.Context
import com.google.gson.JsonParser
import com.rastreamento.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

data class TrackingResult(
    val status: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

class MercadoLivreService(
    private val context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
) {
    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getAccessToken(): String {
        val saved = prefs.getString(KEY_ACCESS_TOKEN, null)?.trim()
        if (!saved.isNullOrEmpty()) return saved
        return BuildConfig.ML_ACCESS_TOKEN.trim()
    }

    fun saveAccessToken(token: String) {
        prefs.edit().putString(KEY_ACCESS_TOKEN, token.trim()).apply()
    }

    suspend fun trackByShipmentId(shipmentId: String): Result<TrackingResult> =
        withContext(Dispatchers.IO) {
            val cleanId = shipmentId.trim()
            if (cleanId.isEmpty()) {
                return@withContext Result.failure(
                    IllegalArgumentException("Shipment ID não informado.")
                )
            }

            val token = getAccessToken()
            if (token.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException("Credencial do Mercado Livre não configurada.")
                )
            }

            val request = Request.Builder()
                .url("https://api.mercadolibre.com/shipments/$cleanId")
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Accept", "application/json")
                .get()
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val message = when (response.code) {
                            401 -> "Token do Mercado Livre inválido ou expirado (401)."
                            403 -> "Acesso negado ao envio $cleanId (403)."
                            404 -> "Envio $cleanId não encontrado (404)."
                            else -> "Erro ao consultar Mercado Livre (HTTP ${response.code})."
                        }
                        return@withContext Result.failure(IOException(message))
                    }

                    val json = JsonParser.parseString(body).asJsonObject
                    val status = json.get("status")?.asString ?: "desconhecido"
                    val substatus = json.get("substatus")?.takeIf { !it.isJsonNull }?.asString
                    val description = if (!substatus.isNullOrBlank()) {
                        "Status: $status ($substatus)"
                    } else {
                        "Status: $status"
                    }
                    Result.success(TrackingResult(status = status, description = description))
                }
            } catch (e: IOException) {
                Result.failure(IOException("Falha de rede ao consultar Mercado Livre: ${e.message}", e))
            } catch (e: Exception) {
                Result.failure(IllegalStateException("Erro ao processar resposta: ${e.message}", e))
            }
        }

    companion object {
        private const val PREFS_NAME = "ml_credentials"
        private const val KEY_ACCESS_TOKEN = "access_token"
    }
}
