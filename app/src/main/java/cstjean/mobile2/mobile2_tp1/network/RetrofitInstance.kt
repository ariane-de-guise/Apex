package cstjean.mobile2.mobile2_tp1.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Fournit la configuration Retrofit et l'instance partagée du service MoveBase. */
object RetrofitInstance {
    private const val BASE_URL = "https://movebase.p.rapidapi.com/"

    private val json = Json { ignoreUnknownKeys = true }

    /** Service MoveBase initialisé à la première utilisation. */
    val api: MoveBaseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MoveBaseApiService::class.java)
    }
}
