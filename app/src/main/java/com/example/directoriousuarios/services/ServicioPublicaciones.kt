package com.example.directoriousuarios.services

import com.example.directoriousuarios.data.NuevaPublicacion
import com.example.directoriousuarios.data.Publicacion
import com.example.directoriousuarios.data.RespuestaComentarios
import com.example.directoriousuarios.data.RespuestaPublicaciones
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ServicioPublicaciones {
    @GET("posts")
    suspend fun listar(): RespuestaPublicaciones

    @GET("posts/{id}")
    suspend fun detalle(@Path("id") id: Int): Publicacion

    @GET("posts/search")
    suspend fun buscar(@Query("q") texto: String): RespuestaPublicaciones

    @GET("posts/{id}/comments")
    suspend fun comentarios(@Path("id") id: Int): RespuestaComentarios

    @POST("posts/add")
    suspend fun crear(@Body publicacion: NuevaPublicacion): Publicacion
}
