package com.example.posttopic.data.repository

import android.graphics.Bitmap
import com.example.posttopic.data.model.RedditPost
import com.example.posttopic.data.network.ImageDownloader
import com.example.posttopic.data.network.RedditFetcher
import android.util.Log


class RedditRepository {

    suspend fun fetchPost(url: String): RedditPost {
        return RedditFetcher.fetchRedditPostSuspend(url)
    }

    suspend fun fetchImage(post: RedditPost): Bitmap? {
        val imageUrl = post.url_overridden_by_dest ?: return null
        return ImageDownloader.downloadBitmap(imageUrl)
    }

    suspend fun fetchSubredditIcon(subreddit: String): Bitmap? {
        val aboutUrl = "https://www.reddit.com/r/$subreddit/about.json"
        val json = RedditFetcher.fetchRawJson(aboutUrl)?: return null
        val iconUrl = RedditFetcher.extractSubredditIcon(json)?: return null
        println("json: $json")
        println("Subreddit icon URL: $iconUrl")
//        Log.d("GeneratePostUseCase", "json: $json")
//        Log.d("GeneratePostUseCase", "Subreddit icon URL: $iconUrl")
        return try {
//            val json = RedditFetcher.fetchRawJson(aboutUrl)?: return null
//            val iconUrl = RedditFetcher.extractSubredditIcon(json)?: return null
            ImageDownloader.downloadBitmap(iconUrl)
        } catch (e: Exception) {
            println("exception $e \n")
            null
        }
    }
}
