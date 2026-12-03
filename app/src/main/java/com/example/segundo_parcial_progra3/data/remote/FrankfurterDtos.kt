package com.example.segundo_parcial_progra3.data.remote

import com.google.gson.annotations.SerializedName

// GET https://api.frankfurter.dev/v2/rates?base=USD&quotes=EUR,BOB
data class RateDto(
    @SerializedName("date") val date: String,
    @SerializedName("base") val base: String,
    @SerializedName("quote") val quote: String,
    @SerializedName("rate") val rate: Double
)
