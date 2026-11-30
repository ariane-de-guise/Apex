package cstjean.mobile2.mobile2_tp1.network

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

/** Définit les appels réseau disponibles vers l'API MoveBase. */
interface MoveBaseApiService {

    // Reconstitution d'URL : https://movebase.p.rapidapi.com/api/v1/exercises?search=press&lang=fr
    /**
     * Recherche des exercices dans le catalogue MoveBase.
     *
     * @param keyword Mot-clé de recherche.
     * @param apiKey Clé d'accès RapidAPI.
     * @param host Hôte RapidAPI associé au service.
     * @param lang Langue des résultats (« fr » ou « en »), qui suit la langue de l'application.
     * @return Réponse contenant les exercices trouvés.
     */
    @GET("api/v1/exercises")
    suspend fun searchExercises(
        @Query("search") keyword: String,
        @Header("X-RapidAPI-Key") apiKey: String,
        @Header("X-RapidAPI-Host") host: String = "movebase.p.rapidapi.com",
        @Query("lang") lang: String
    ): MoveBaseResponseDto
}
