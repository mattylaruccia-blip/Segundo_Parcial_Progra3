package com.example.segundo_parcial_progra3.data.remote

import retrofit2.http.GET

interface JsonPlaceholderApi {

    /** Obtiene la lista de publicaciones: https://jsonplaceholder.typicode.com/posts */
    @GET("posts")
    suspend fun getPosts(): List<PostDto>
}
