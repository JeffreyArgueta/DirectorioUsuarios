package com.example.directoriousuarios.data

data class Comentario(
    val id: Int,
    val body: String?,
    val postId: Int?,
    val likes: Int?,
    val user: AutorComentario?
)

data class AutorComentario(
    val id: Int?,
    val username: String?,
    val fullName: String?
)
