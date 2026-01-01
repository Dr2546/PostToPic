package com.example.posttopic.domain

import android.graphics.Bitmap
import com.example.posttopic.data.model.RedditPost
import com.example.posttopic.data.repository.RedditRepository
import com.example.posttopic.data.network.BitmapComposer

data class GeneratedResult(
    val post: RedditPost,
    val bitmap: Bitmap?,
)

class GeneratePostUseCase(
    private val repository: RedditRepository = RedditRepository()
) {
    suspend fun execute(url: String): GeneratedResult {
        val post = repository.fetchPost(url)
        val subredditIcon = repository.fetchSubredditIcon(post.subreddit ?: "")
        println("Subreddit icon bitmap is null? ${subredditIcon == null}")
        val bitmap = repository.fetchImage(post)?.let {
            BitmapComposer.composePostImage(
                it,
                post.title ?: "",
                post.author ?: "",
                post.subreddit ?: "",
                subredditIcon = subredditIcon
            )
        }
        return GeneratedResult(post, bitmap)
    }

}
