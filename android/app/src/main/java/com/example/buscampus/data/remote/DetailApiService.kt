package com.example.buscampus.data.remote

import com.example.buscampus.LigneBus
import kotlinx.serialization.json.Json
import okhttp3.MediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.POST
import com.example.buscampus.data.model.LigneResume
interface DetailApiService {
        @GET("api/lignes/{id}")
    suspend fun getDetail(
        @Path("id") id: Int,
        @Header("Authorization") authorization: String
    ): LigneBus
    @GET("api/moi")
    suspend fun profil(@Header("Authorization") auth: String): Profil

    @POST("api/lignes")
    suspend fun ajouter(
        @Header("Authorization") auth: String,
        @Body ligne: NouvelleLigne
    ): LigneResume
    @POST("api/auth/login")
    suspend fun login(@Body demande: LoginRequest): LoginResponse
    @POST("api/auth/register")
    suspend fun register(@Body demande: LoginRequest): LoginResponse

}
@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class LoginResponse(val token: String)
@Serializable
data class Profil(val admin: Boolean)

@Serializable
data class NouvelleLigne(
    val numero: String,
    val trajet: String,
    val arrets: List<String>,
    val departs: List<String>
)
object DetailApi {
    val service: DetailApiService by lazy {
        Retrofit.Builder()
            .baseUrl("http://127.0.0.1:8000/")
            .addConverterFactory(
                Json.asConverterFactory(MediaType.get("application/json"))
            )
            .build()
            .create(DetailApiService::class.java)
    }
}