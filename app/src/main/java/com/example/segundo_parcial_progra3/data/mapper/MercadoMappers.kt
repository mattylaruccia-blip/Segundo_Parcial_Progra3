package com.example.segundo_parcial_progra3.data.mapper

import com.example.segundo_parcial_progra3.data.local.CategoryEntity
import com.example.segundo_parcial_progra3.data.local.ExchangeRateEntity
import com.example.segundo_parcial_progra3.data.local.PostEntity
import com.example.segundo_parcial_progra3.data.local.PostWithRateSnapshot
import com.example.segundo_parcial_progra3.data.local.ProductEntity
import com.example.segundo_parcial_progra3.data.local.ProductImageEntity
import com.example.segundo_parcial_progra3.data.local.ProductWithRelations
import com.example.segundo_parcial_progra3.data.remote.PostDto
import com.example.segundo_parcial_progra3.data.remote.ProductDto
import com.example.segundo_parcial_progra3.data.remote.RateDto
import com.example.segundo_parcial_progra3.model.ProductoMercado
import com.example.segundo_parcial_progra3.model.PublicacionMercado

// --- Mappers directos DTO + RateDto -> Modelo de negocio ---

fun ProductDto.toProductoMercado(rates: List<RateDto>): ProductoMercado {
    val eurRate = rates.firstOrNull { it.quote.equals("EUR", ignoreCase = true) }?.rate ?: 0.0
    val bobRate = rates.firstOrNull { it.quote.equals("BOB", ignoreCase = true) }?.rate ?: 0.0
    val fechaTasa = rates.firstOrNull()?.date.orEmpty()

    return ProductoMercado(
        id = id,
        titulo = title,
        descripcion = description,
        categoria = category,
        rating = rating,
        stock = stock,
        miniatura = thumbnail,
        imagenes = images,
        precioUsd = price,
        precioEur = price * eurRate,
        precioBob = price * bobRate,
        fechaTasa = fechaTasa
    )
}

fun PostDto.toPublicacionMercado(rates: List<RateDto>): PublicacionMercado {
    val eurRate = rates.firstOrNull { it.quote.equals("EUR", ignoreCase = true) }?.rate ?: 0.0
    val bobRate = rates.firstOrNull { it.quote.equals("BOB", ignoreCase = true) }?.rate ?: 0.0
    val fechaTasa = rates.firstOrNull()?.date.orEmpty()

    return PublicacionMercado(
        id = id,
        userId = userId,
        titulo = title,
        contenido = body,
        tasaUsdEur = eurRate,
        tasaUsdBob = bobRate,
        fechaTasa = fechaTasa
    )
}

// --- Mappers DTO -> Room Entities ---

fun RateDto.toEntity(snapshotId: Long = 0): ExchangeRateEntity =
    ExchangeRateEntity(
        snapshotId = snapshotId,
        quote = quote,
        rate = rate
    )

fun ProductDto.toCategoryEntity(): CategoryEntity =
    CategoryEntity(name = category)

fun ProductDto.toEntity(rateSnapshotId: Long): ProductEntity =
    ProductEntity(
        id = id,
        title = title,
        description = description,
        categoryName = category,
        priceUsd = price,
        rating = rating,
        stock = stock,
        thumbnail = thumbnail,
        rateSnapshotId = rateSnapshotId
    )

fun ProductDto.toImageEntities(): List<ProductImageEntity> =
    images.map { url ->
        ProductImageEntity(
            productId = id,
            imageUrl = url
        )
    }

fun PostDto.toEntity(rateSnapshotId: Long): PostEntity =
    PostEntity(
        id = id,
        userId = userId,
        title = title,
        body = body,
        rateSnapshotId = rateSnapshotId
    )

// --- Mappers Room Relations -> Modelo de negocio ---

fun ProductWithRelations.toProductoMercado(): ProductoMercado {
    val eurRate = rateSnapshot.rates
        .firstOrNull { it.quote.equals("EUR", ignoreCase = true) }?.rate ?: 0.0
    val bobRate = rateSnapshot.rates
        .firstOrNull { it.quote.equals("BOB", ignoreCase = true) }?.rate ?: 0.0

    return ProductoMercado(
        id = product.id,
        titulo = product.title,
        descripcion = product.description,
        categoria = category.name,
        rating = product.rating,
        stock = product.stock,
        miniatura = product.thumbnail,
        imagenes = images.map { it.imageUrl },
        precioUsd = product.priceUsd,
        precioEur = product.priceUsd * eurRate,
        precioBob = product.priceUsd * bobRate,
        fechaTasa = rateSnapshot.snapshot.date
    )
}

fun PostWithRateSnapshot.toPublicacionMercado(): PublicacionMercado {
    val eurRate = rateSnapshot.rates
        .firstOrNull { it.quote.equals("EUR", ignoreCase = true) }?.rate ?: 0.0
    val bobRate = rateSnapshot.rates
        .firstOrNull { it.quote.equals("BOB", ignoreCase = true) }?.rate ?: 0.0

    return PublicacionMercado(
        id = post.id,
        userId = post.userId,
        titulo = post.title,
        contenido = post.body,
        tasaUsdEur = eurRate,
        tasaUsdBob = bobRate,
        fechaTasa = rateSnapshot.snapshot.date
    )
}
