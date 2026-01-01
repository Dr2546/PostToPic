package com.example.posttopic

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI

object RedditFetcher {

    private val client = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    private fun normalizeRedditUrl(url: String): String {
        val uri = URI(url.trim())

        val host = when {
            uri.host == null -> "www.reddit.com"
            uri.host.startsWith("www.") -> uri.host
            else -> "www.${uri.host}"
        }

        val path = uri.path.trimEnd('/')

        return "https://$host$path/.json"
    }

    suspend fun fetchRedditPostSuspend(redditUrl: String): RedditPost? =
        withContext(Dispatchers.IO) {

            val jsonUrl = normalizeRedditUrl(redditUrl)

            val request = Request.Builder()
                .url(jsonUrl)
                .header("User-Agent", "PostToPic/1.0")
                .build()

            try {
                val response = client.newCall(request).execute()
                val body = response.body?.string() ?: return@withContext null

                if (body.startsWith("<")) {
                    println("ERROR = HTML instead of JSON")
                    return@withContext null
                }

                val parsed =
                    json.decodeFromString<List<RedditResponse>>(body)

                parsed[0].data.children[0].data
            } catch (e: Exception) {
                println("ERROR = ${e.message}")
                null
            }
        }
}
