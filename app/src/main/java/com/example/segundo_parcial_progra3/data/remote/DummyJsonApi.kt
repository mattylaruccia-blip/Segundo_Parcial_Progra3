package com.example.segundo_parcial_progra3.data.remote

import retrofit2.http.GET

interface DummyJsonApi {

    /** Obtiene la lista de productos: https://dummyjson.com/products */
    @GET("products")
    suspend fun getProducts(): ProductsResponseDto
}
