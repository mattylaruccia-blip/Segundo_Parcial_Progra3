package com.example.segundo_parcial_progra3.model

data class PublicacionMercado(
    val id: Int,
    val userId: Int,
    val titulo: String,
    val contenido: String,
    val tasaUsdEur: Double,
    val tasaUsdBob: Double,
    val fechaTasa: String
)
