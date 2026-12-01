package com.sonj.silosmonitoreo.data.authapi

import com.sonj.silosmonitoreo.data.api.ApiConfig
import com.sonj.silosmonitoreo.data.api.TokenStore
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

data class AuthLoginRequest(
    val email: String,
    val contrasena: String,
    val rol: String
)

data class AuthLoginResponse(
    val exito: Boolean,
    val mensaje: String?,
    val token: String?,
    val usuarioNombre: String?,
    val rol: String?
)

data class AuthRegistroRequest(
    val nombre: String,
    val email: String,
    val contrasena: String,
    val fechaNacimiento: String, // yyyy-MM-dd
    val rol: String
)

data class AuthUsuarioResponse(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String
)

interface AuthApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: AuthLoginRequest): Response<AuthLoginResponse>

    @POST("api/auth/register")
    suspend fun registro(@Body request: AuthRegistroRequest): Response<AuthLoginResponse>
}

/** Token JWT de la sesion actual. Tambien lo copia a TokenStore, que usa el interceptor. */
object AuthSession {
    @Volatile
    var token: String? = null
        set(value) {
            field = value
            TokenStore.token = value
        }

    fun limpiar() {
        token = null
    }
}

object AuthApiClient {
    // La direccion del servidor se cambia en un solo lugar: ApiConfig (HOST).
    const val BASE_URL = ApiConfig.AUTH_URL

    val service: AuthApiService by lazy {
        val http = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApiService::class.java)
    }
}