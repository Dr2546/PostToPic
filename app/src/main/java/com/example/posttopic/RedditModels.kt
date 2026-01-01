package com.example.posttopic

import kotlinx.serialization.Serializable

@Serializable
data class RedditResponse(
    val data: RedditListing
)

@Serializable
data class RedditListing(
    val children: List<RedditChild>
)

@Serializable
data class RedditChild(
    val data: RedditPost
)

@Serializable
data class RedditPost(
    val subreddit: String? = null,
    val author: String? = null,
    val title: String? = null,
    val url_overridden_by_dest: String? = null
)
