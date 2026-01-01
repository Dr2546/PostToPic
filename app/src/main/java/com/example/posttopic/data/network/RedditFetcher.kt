package com.example.posttopic.data.network

import com.example.posttopic.data.model.RedditPost
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
object RedditFetcher {

    private val client = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    // ✅ Fix: normalize URL properly and always append .json
    private fun normalizeRedditUrl(url: String): String {

        val fullurl = resolveRedditShortlink(url)
//        val fullurl = url

        val trimmed = fullurl.trim().removeSuffix("/")

        // Remove double www if present
        val cleanUrl = trimmed.replace("://www.www.", "://www.")

        return if (cleanUrl.endsWith(".json")) cleanUrl else "$cleanUrl/.json"
    }

    private fun resolveRedditShortlink(shortlink: String): String {
        val url = URL(shortlink)
        val connection = url.openConnection() as HttpURLConnection
        connection.instanceFollowRedirects = false // catch redirect manually
        connection.requestMethod = "GET"
        connection.connect()

        // Reddit responds with 302 redirect for shortlink
        val redirectedUrl = connection.getHeaderField("Location")
        connection.disconnect()

        // Use redirect if available, else original
        val canonicalUrl = redirectedUrl ?: shortlink

        // Strip query parameters (anything after '?')
        return canonicalUrl.split("?", limit = 2)[0].trimEnd('/')
    }

    suspend fun fetchRedditPostSuspend(url: String): RedditPost = withContext(Dispatchers.IO) {
        val jsonUrl = normalizeRedditUrl(url)
        println("url is $jsonUrl")
        val request = Request.Builder()
            .url(jsonUrl)
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) PostToPic/1.0")
            .build()

        val response = client.newCall(request).execute() // synchronous
        val body = response.body?.string() ?: throw Exception("Empty response")

        if (body.startsWith("<")) throw Exception("HTML returned instead of JSON")
//        println("json is $body")
        val parsed = json.decodeFromString<List<RedditResponse>>(body)
        parsed[0].data.children[0].data
    }

    suspend fun fetchRawJson(url: String): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val client = OkHttpClient()
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "PostToPic/1.0")
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: return@withContext null

            if (body.trim().startsWith("{")) {
                JSONObject(body)
            } else {
                println("Response is not JSON, maybe HTML")
                null
            }
        } catch (e: Exception) {
            println("Exception fetching JSON: $e")
            null
        }
    }

    fun extractSubredditIcon(json: JSONObject): String? {
        val communityIcon = json.optJSONObject("data")?.optString("community_icon") ?: return null
        return communityIcon.substringBefore("?")  // remove ?width=...&s=...
    }

}

