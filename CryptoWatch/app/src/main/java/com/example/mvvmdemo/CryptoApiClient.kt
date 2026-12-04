package com.example.mvvmdemo

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CryptoApiClient(
    private val apiKey: String = DEFAULT_API_KEY
) {

    suspend fun fetchQuote(crypto: String, fiat: String): Result<Quote> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val fsym = URLEncoder.encode(crypto.trim().uppercase(Locale.US), "UTF-8")
            val tsym = URLEncoder.encode(fiat.trim().uppercase(Locale.US), "UTF-8")
            val urlString = "$BASE_URL?fsym=$fsym&tsyms=$tsym&api_key=$apiKey"

            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
            }

            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream ?: throw IllegalStateException("HTTP $statusCode")
            }

            val body = BufferedReader(InputStreamReader(stream)).use { it.readText() }
            if (statusCode !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException("Ошибка сервера ($statusCode): $body")
                )
            }

            val json = JSONObject(body)
            if (json.optString("Response").equals("Error", ignoreCase = true)) {
                val message = json.optString("Message", "Неизвестная ошибка API")
                return@withContext Result.failure(IllegalStateException(message))
            }

            if (!json.has(tsym)) {
                return@withContext Result.failure(
                    IllegalStateException("Валюта $tsym не найдена в ответе API")
                )
            }

            val price = json.getDouble(tsym)
            val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            Result.success(
                Quote(
                    crypto = fsym,
                    fiat = tsym,
                    price = price,
                    timestamp = timestamp
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        private const val BASE_URL = "https://min-api.cryptocompare.com/data/price"
        private const val DEFAULT_API_KEY =
            "5208bf63c63ba915540200e8d9b5a2610a28bbd07f07cd2940878a4e7c8a25a7"
        private const val TIMEOUT_MS = 10_000
    }
}
