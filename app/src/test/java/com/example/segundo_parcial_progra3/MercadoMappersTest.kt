package com.example.segundo_parcial_progra3

import com.example.segundo_parcial_progra3.data.local.CategoryEntity
import com.example.segundo_parcial_progra3.data.local.ExchangeRateEntity
import com.example.segundo_parcial_progra3.data.local.PostEntity
import com.example.segundo_parcial_progra3.data.local.PostWithRateSnapshot
import com.example.segundo_parcial_progra3.data.local.ProductEntity
import com.example.segundo_parcial_progra3.data.local.ProductImageEntity
import com.example.segundo_parcial_progra3.data.local.ProductWithRelations
import com.example.segundo_parcial_progra3.data.local.RateSnapshotEntity
import com.example.segundo_parcial_progra3.data.local.RateSnapshotWithRates
import com.example.segundo_parcial_progra3.data.mapper.toProductoMercado
import com.example.segundo_parcial_progra3.data.mapper.toPublicacionMercado
import com.example.segundo_parcial_progra3.data.remote.PostDto
import com.example.segundo_parcial_progra3.data.remote.ProductDto
import com.example.segundo_parcial_progra3.data.remote.RateDto
import org.junit.Assert.assertEquals
import org.junit.Test

class MercadoMappersTest {

    @Test
    fun productDto_toProductoMercado_calculaPreciosEurYBob() {
        val product = ProductDto(
            id = 1,
            title = "Laptop",
            description = "Desc",
            category = "electronics",
            price = 100.0,
            rating = 4.5,
            stock = 10,
            thumbnail = "thumb.png",
            images = listOf("img1.png", "img2.png")
        )
        val rates = listOf(
            RateDto(date = "2026-12-03", base = "USD", quote = "EUR", rate = 0.92),
            RateDto(date = "2026-12-03", base = "USD", quote = "BOB", rate = 11.95)
        )

        val modelo = product.toProductoMercado(rates)

        assertEquals(1, modelo.id)
        assertEquals("Laptop", modelo.titulo)
        assertEquals("electronics", modelo.categoria)
        assertEquals(100.0, modelo.precioUsd, 0.0001)
        assertEquals(92.0, modelo.precioEur, 0.0001)
        assertEquals(1195.0, modelo.precioBob, 0.0001)
        assertEquals("2026-12-03", modelo.fechaTasa)
        assertEquals(listOf("img1.png", "img2.png"), modelo.imagenes)
    }

    @Test
    fun postDto_toPublicacionMercado_mapeaTasasYFecha() {
        val post = PostDto(
            userId = 7,
            id = 42,
            title = "Titulo",
            body = "Contenido"
        )
        val rates = listOf(
            RateDto(date = "2026-12-03", base = "USD", quote = "EUR", rate = 0.92),
            RateDto(date = "2026-12-03", base = "USD", quote = "BOB", rate = 11.95)
        )

        val modelo = post.toPublicacionMercado(rates)

        assertEquals(42, modelo.id)
        assertEquals(7, modelo.userId)
        assertEquals("Titulo", modelo.titulo)
        assertEquals("Contenido", modelo.contenido)
        assertEquals(0.92, modelo.tasaUsdEur, 0.0001)
        assertEquals(11.95, modelo.tasaUsdBob, 0.0001)
        assertEquals("2026-12-03", modelo.fechaTasa)
    }

    @Test
    fun roomRelations_mapeanAModelosDeNegocio() {
        val snapshot = RateSnapshotWithRates(
            snapshot = RateSnapshotEntity(id = 1L, date = "2026-12-03", base = "USD"),
            rates = listOf(
                ExchangeRateEntity(id = 1L, snapshotId = 1L, quote = "EUR", rate = 0.9),
                ExchangeRateEntity(id = 2L, snapshotId = 1L, quote = "BOB", rate = 12.0)
            )
        )
        val productRelation = ProductWithRelations(
            product = ProductEntity(
                id = 5,
                title = "Phone",
                description = "Smart",
                categoryName = "tech",
                priceUsd = 50.0,
                rating = 4.8,
                stock = 3,
                thumbnail = "t.jpg",
                rateSnapshotId = 1L
            ),
            category = CategoryEntity(name = "tech"),
            images = listOf(ProductImageEntity(id = 1L, productId = 5, imageUrl = "a.jpg")),
            rateSnapshot = snapshot
        )
        val postRelation = PostWithRateSnapshot(
            post = PostEntity(id = 9, userId = 2, title = "Post", body = "Body", rateSnapshotId = 1L),
            rateSnapshot = snapshot
        )

        val producto = productRelation.toProductoMercado()
        val publicacion = postRelation.toPublicacionMercado()

        assertEquals(45.0, producto.precioEur, 0.0001)
        assertEquals(600.0, producto.precioBob, 0.0001)
        assertEquals(listOf("a.jpg"), producto.imagenes)
        assertEquals(0.9, publicacion.tasaUsdEur, 0.0001)
        assertEquals(12.0, publicacion.tasaUsdBob, 0.0001)
    }
}
