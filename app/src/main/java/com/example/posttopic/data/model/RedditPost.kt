package com.example.posttopic.data.model

import kotlinx.serialization.Serializable

@Serializable
data class RedditPost(
    val subreddit: String? = null,
    val author: String? = null,
    val title: String? = null,  // <-- make nullable and optional
    val url_overridden_by_dest: String? = null
)
