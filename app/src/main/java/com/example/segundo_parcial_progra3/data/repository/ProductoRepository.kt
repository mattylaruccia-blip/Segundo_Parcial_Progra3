package com.example.segundo_parcial_progra3.data.repository

import com.example.segundo_parcial_progra3.data.local.ExchangeRateDao
import com.example.segundo_parcial_progra3.data.local.ProductoDao
import com.example.segundo_parcial_progra3.data.local.RateSnapshotEntity
import com.example.segundo_parcial_progra3.data.mapper.toCategoryEntity
import com.example.segundo_parcial_progra3.data.mapper.toEntity
import com.example.segundo_parcial_progra3.data.mapper.toImageEntities
import com.example.segundo_parcial_progra3.data.mapper.toProductoMercado
import com.example.segundo_parcial_progra3.data.remote.DummyJsonApi
import com.example.segundo_parcial_progra3.data.remote.FrankfurterApi
import com.example.segundo_parcial_progra3.data.remote.RetrofitClient
import com.example.segundo_parcial_progra3.model.ProductoMercado
import com.example.segundo_parcial_progra3.util.Resultado
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException

class ProductoRepository(
    private val productoDao: ProductoDao,
    private val exchangeRateDao: ExchangeRateDao,
    private val dummyJsonApi: DummyJsonApi = RetrofitClient.dummyJsonApi,
    private val frankfurterApi: FrankfurterApi = RetrofitClient.frankfurterApi
) {

    fun getProductos(): Flow<List<ProductoMercado>> =
        productoDao.getProductos().map { lista ->
            lista.map { it.toProductoMercado() }
        }

    fun getProductosPorCategoria(categoria: String): Flow<List<ProductoMercado>> =
        productoDao.getProductosPorCategoria(categoria).map { lista ->
            lista.map { it.toProductoMercado() }
        }

    fun getCategorias(): Flow<List<String>> = productoDao.getCategorias()

    suspend fun refrescar(): Resultado<Unit> =
        try {
            val (productsResponse, rates) = coroutineScope {
                val productsDeferred = async { dummyJsonApi.getProducts() }
                val ratesDeferred = async { frankfurterApi.getRates(base = "USD", quotes = "EUR,BOB") }
                productsDeferred.await() to ratesDeferred.await()
            }

            val fechaTasa = rates.firstOrNull()?.date.orEmpty()
            val monedaBase = rates.firstOrNull()?.base ?: "USD"

            val snapshotId = exchangeRateDao.insertSnapshotWithRates(
                snapshot = RateSnapshotEntity(date = fechaTasa, base = monedaBase),
                rates = rates.map { it.toEntity() }
            )

            val categorias = productsResponse.products
                .map { it.toCategoryEntity() }
                .distinctBy { it.name }
            val productos = productsResponse.products.map { it.toEntity(snapshotId) }
            val imagenes = productsResponse.products.flatMap { it.toImageEntities() }

            productoDao.replaceAllProductos(
                categories = categorias,
                products = productos,
                images = imagenes
            )

            Resultado.Exito(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            Resultado.Error("El servidor respondió con un error (código ${e.code()}).")
        } catch (e: IOException) {
            Resultado.Error("No hay conexión a internet. Revisa tu red e inténtalo de nuevo.")
        } catch (e: Exception) {
            Resultado.Error("Ocurrió un error inesperado al cargar los productos.")
        }
}
