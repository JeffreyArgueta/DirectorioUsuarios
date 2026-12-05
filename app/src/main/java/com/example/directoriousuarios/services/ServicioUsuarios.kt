package com.example.directoriousuarios.services

import com.example.directoriousuarios.data.NuevoUsuario
import com.example.directoriousuarios.data.RespuestaUsuarios
import com.example.directoriousuarios.data.Usuario
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ServicioUsuarios {
    @GET("users")
    suspend fun listar(
        @Query("limit") limite: Int,
        @Query("skip") saltar: Int
    ): RespuestaUsuarios

    @GET("users/{id}")
    suspend fun detalle(@Path("id") id: Int): Usuario

    @GET("users/search")
    suspend fun buscar(
        @Query("q") texto: String,
        @Query("limit") limite: Int,
        @Query("skip") saltar: Int
    ): RespuestaUsuarios

    @POST("users/add")
    suspend fun crear(@Body usuario: NuevoUsuario): Usuario
}
