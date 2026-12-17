package com.rastreamento.ml

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.jsoup.Jsoup
import java.util.concurrent.TimeUnit

/**
 * Integração com Mercado Livre.
 * - Modo 1 (recomendado): API oficial de envios (requer clientId/clientSecret de parceiro ML).
 * - Modo 2 (fallback): consulta pública via HTML da página de rastreamento.
 */
class MercadoLivreService(
    private val clientId: String? = null,
    private val clientSecret: String? = null
) {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    data class TrackingResult(
        val code: String,
        val status: String,
        val carrier: String,
        val events: List<String>
    )

    /**
     * Consulta o status de um envio do Mercado Livre.
     * Para usar a API oficial, informe clientId/clientSecret e o shipmentId.
     */
    fun trackByShipmentId(shipmentId: String): TrackingResult? {
        if (clientId.isNullOrBlank() || clientSecret.isNullOrBlank()) {
            return trackViaWeb(shipmentId)
        }
        val token = getAccessToken() ?: return trackViaWeb(shipmentId)
        val url = "https://api.mercadolibre.com/shipments/$shipmentId"
        val req = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $token")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val body = resp.body?.string() ?: return null
            val json = JSONObject(body)
            val status = json.optString("status")
            val substatus = json.optString("substatus")
            val trackingNumber = json.optString("tracking_number")
            return TrackingResult(
                code = trackingNumber.ifBlank { shipmentId },
                status = "$status${if (substatus.isNotBlank()) " / $substatus" else ""}",
                carrier = json.optString("logistic_type", "Mercado Livre"),
                events = listOf(status, substatus).filter { it.isNotBlank() }
            )
        }
    }

    private fun getAccessToken(): String? {
        val url = "https://api.mercadolibre.com/oauth/token"
        val body = "grant_type=client_credentials&client_id=$clientId&client_secret=$clientSecret"
        val req = Request.Builder()
            .url(url)
            .post(okhttp3.RequestBody.create("application/x-www-form-urlencoded".toMediaTypeOrNull(), body))
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val json = JSONObject(resp.body?.string() ?: return null)
            return json.optString("access_token").takeIf { it.isNotBlank() }
        }
    }

    /** Fallback: consulta pública via página de rastreamento do ML. */
    fun trackViaWeb(code: String): TrackingResult? {
        val url = "https://www.mercadolivre.com.br/envios/$code"
        val req = Request.Builder().url(url)
            .header("User-Agent", "Mozilla/5.0 (Android) Rastreamento/1.0")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val html = resp.body?.string() ?: return null
            val doc = Jsoup.parse(html)
            val status = doc.selectFirst("[data-testid=status]")?.text()
                ?: doc.selectFirst("h2")?.text()
                ?: "Status indisponível"
            val events = doc.select("[class*=event], [class*=step]").map { it.text() }.take(10)
            return TrackingResult(code = code, status = status, carrier = "Mercado Livre", events = events)
        }
    }
}