package cstjean.mobile2.mobile2_tp1.network

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface MoveBaseApiService {

    // Reconstitution d'URL : https://movebase.p.rapidapi.com/api/v1/exercises?search=press&lang=fr
    @GET("api/v1/exercises")
    suspend fun searchExercises(
        @Query("search") keyword: String,
        @Header("X-RapidAPI-Key") apiKey: String,
        @Header("X-RapidAPI-Host") host: String = "movebase.p.rapidapi.com",
        @Query("lang") lang: String = "fr"
    ): MoveBaseResponseDto
}
