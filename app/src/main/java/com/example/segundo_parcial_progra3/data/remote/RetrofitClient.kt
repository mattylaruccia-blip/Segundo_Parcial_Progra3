package com.example.segundo_parcial_progra3.data.remote

import com.example.segundo_parcial_progra3.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Deben terminar en "/" para que Retrofit pueda concatenar las rutas relativas.
    private const val DUMMY_JSON_BASE_URL = "https://dummyjson.com/"
    private const val FRANKFURTER_BASE_URL = "https://api.frankfurter.dev/v2/"
    private const val JSON_PLACEHOLDER_BASE_URL = "https://jsonplaceholder.typicode.com/"

    private val clienteHttp: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            builder.addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
            )
        }

        builder.build()
    }

    /** `baseUrl` debe terminar en "/". */
    private fun crear(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val dummyJsonApi: DummyJsonApi by lazy {
        crear(DUMMY_JSON_BASE_URL).create(DummyJsonApi::class.java)
    }

    val frankfurterApi: FrankfurterApi by lazy {
        crear(FRANKFURTER_BASE_URL).create(FrankfurterApi::class.java)
    }

    val jsonPlaceholderApi: JsonPlaceholderApi by lazy {
        crear(JSON_PLACEHOLDER_BASE_URL).create(JsonPlaceholderApi::class.java)
    }
}
