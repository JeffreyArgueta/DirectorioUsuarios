package com.example.directoriousuarios.data

data class Publicacion(
    val id: Int,
    val title: String?,
    val body: String?,
    val tags: List<String>?,
    val reactions: Reacciones?,
    val views: Int?,
    val userId: Int?
)

data class Reacciones(
    val likes: Int?,
    val dislikes: Int?
)
