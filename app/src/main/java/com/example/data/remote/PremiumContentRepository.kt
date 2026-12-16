package com.example.data.remote

import android.content.Context
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

class PremiumContentRepository(context: Context) {
  private val appContext = context.applicationContext
  private val baseUrl = BuildConfig.WORKER_BASE_URL.trim().trimEnd('/')
  private val cacheFile = File(appContext.filesDir, CACHE_FILE_NAME)
  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val payloadAdapter = moshi.adapter(PremiumContentPayload::class.java)
  private val metaAdapter = moshi.adapter(PremiumMeta::class.java)
  private val client =
    OkHttpClient.Builder()
      .connectTimeout(20, TimeUnit.SECONDS)
      .readTimeout(60, TimeUnit.SECONDS)
      .callTimeout(90, TimeUnit.SECONDS)
      .build()

  val isConfigured: Boolean
    get() = baseUrl.isNotBlank() && !baseUrl.contains("GANTI")

  fun loadCached(): PremiumContentPayload? =
    runCatching {
      if (!cacheFile.exists()) return null
      payloadAdapter.fromJson(cacheFile.readText())?.takeIf { it.version > 0 }
    }.getOrNull()

  fun clearCache() {
    runCatching { if (cacheFile.exists()) cacheFile.delete() }
  }

  suspend fun refresh(force: Boolean = false): Result<PremiumContentPayload> =
    withContext(Dispatchers.IO) {
      runCatching {
        check(isConfigured) { "WORKER_BASE_URL belum diisi di .env." }
        val token =
          Firebase.auth.currentUser?.getIdToken(false)?.await()?.token
            ?: error("Sesi login Firebase tidak ditemukan.")

        val cached = loadCached()
        if (!force && cached != null) {
          val meta = fetchMeta(token)
          if (meta.version <= cached.version) {
            return@runCatching cached
          }
        }

        val payload = fetchContent(token)
        cacheFile.writeText(payloadAdapter.toJson(payload))
        payload
      }
    }

  private fun fetchMeta(token: String): PremiumMeta {
    val body = get("$baseUrl/v1/meta", token)
    return metaAdapter.fromJson(body) ?: error("Respons versi konten tidak valid.")
  }

  private fun fetchContent(token: String): PremiumContentPayload {
    val body = get("$baseUrl/v1/content", token)
    return payloadAdapter.fromJson(body) ?: error("Respons konten premium tidak valid.")
  }

  private fun get(url: String, token: String): String {
    val request =
      Request.Builder()
        .url(url)
        .header("Authorization", "Bearer $token")
        .header("Accept", "application/json")
        .get()
        .build()

    client.newCall(request).execute().use { response ->
      val body = response.body?.string().orEmpty()
      if (!response.isSuccessful) {
        val message =
          runCatching { JSONObject(body).optString("message") }.getOrDefault("")
        if (response.code == 403) {
          throw PremiumRequiredException(message.ifBlank { "Akun belum premium." })
        }
        throw IOException(message.ifBlank { "Permintaan gagal (${response.code})." })
      }
      return body
    }
  }

  private companion object {
    const val CACHE_FILE_NAME = "premium_content.json"
  }
}

class PremiumRequiredException(message: String) : IOException(message)
