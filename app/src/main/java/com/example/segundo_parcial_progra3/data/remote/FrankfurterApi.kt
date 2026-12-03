package com.example.segundo_parcial_progra3.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface FrankfurterApi {

    /** Obtiene las tasas de cambio: https://api.frankfurter.dev/v2/rates?base=USD&quotes=EUR,BOB */
    @GET("rates")
    suspend fun getRates(
        @Query("base") base: String = "USD",
        @Query("quotes") quotes: String = "EUR,BOB"
    ): List<RateDto>
}
