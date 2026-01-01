package com.example.posttopic.data.network

import com.example.posttopic.data.model.RedditPost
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
