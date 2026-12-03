package com.example.segundo_parcial_progra3.data.repository

import com.example.segundo_parcial_progra3.data.local.ExchangeRateDao
import com.example.segundo_parcial_progra3.data.local.PublicacionDao
import com.example.segundo_parcial_progra3.data.local.RateSnapshotEntity
import com.example.segundo_parcial_progra3.data.mapper.toEntity
import com.example.segundo_parcial_progra3.data.mapper.toPublicacionMercado
import com.example.segundo_parcial_progra3.data.remote.FrankfurterApi
import com.example.segundo_parcial_progra3.data.remote.JsonPlaceholderApi
import com.example.segundo_parcial_progra3.data.remote.RetrofitClient
import com.example.segundo_parcial_progra3.model.PublicacionMercado
import com.example.segundo_parcial_progra3.util.Resultado
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException

class PublicacionRepository(
    private val publicacionDao: PublicacionDao,
    private val exchangeRateDao: ExchangeRateDao,
    private val jsonPlaceholderApi: JsonPlaceholderApi = RetrofitClient.jsonPlaceholderApi,
    private val frankfurterApi: FrankfurterApi = RetrofitClient.frankfurterApi
) {

    fun getPublicaciones(): Flow<List<PublicacionMercado>> =
        publicacionDao.getPublicaciones().map { lista ->
            lista.map { it.toPublicacionMercado() }
        }

    suspend fun refrescar(): Resultado<Unit> =
        try {
            val (posts, rates) = coroutineScope {
                val postsDeferred = async { jsonPlaceholderApi.getPosts() }
                val ratesDeferred = async { frankfurterApi.getRates(base = "USD", quotes = "EUR,BOB") }
                postsDeferred.await() to ratesDeferred.await()
            }

            val fechaTasa = rates.firstOrNull()?.date.orEmpty()
            val monedaBase = rates.firstOrNull()?.base ?: "USD"

            val snapshotId = exchangeRateDao.insertSnapshotWithRates(
                snapshot = RateSnapshotEntity(date = fechaTasa, base = monedaBase),
                rates = rates.map { it.toEntity() }
            )

            publicacionDao.replaceAllPublicaciones(
                posts = posts.map { it.toEntity(snapshotId) }
            )

            Resultado.Exito(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            Resultado.Error("El servidor respondió con un error (código ${e.code()}).")
        } catch (e: IOException) {
            Resultado.Error("No hay conexión a internet. Revisa tu red e inténtalo de nuevo.")
        } catch (e: Exception) {
            Resultado.Error("Ocurrió un error inesperado al cargar las publicaciones.")
        }
}
