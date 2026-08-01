package com.example.picpulse.data.model

data class Post(
    val id: String = "",
    val username: String = "",
    val userProfileUrl: String = "",
    val imageUrl: String = "",
    val caption: String = "",
    val likesCount: Int = 0,
    val timeAgo: String = ""
)