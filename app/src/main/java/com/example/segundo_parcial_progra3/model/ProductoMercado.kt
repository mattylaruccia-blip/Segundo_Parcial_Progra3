package com.example.segundo_parcial_progra3.model

data class ProductoMercado(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val rating: Double,
    val stock: Int,
    val miniatura: String,
    val imagenes: List<String>,
    val precioUsd: Double,
    val precioEur: Double,
    val precioBob: Double,
    val fechaTasa: String
)
