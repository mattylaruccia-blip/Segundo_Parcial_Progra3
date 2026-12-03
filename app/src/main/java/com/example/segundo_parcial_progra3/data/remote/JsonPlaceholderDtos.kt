package com.example.segundo_parcial_progra3.data.remote

import com.google.gson.annotations.SerializedName

// GET https://jsonplaceholder.typicode.com/posts
data class PostDto(
    @SerializedName("userId") val userId: Int,
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String
)
