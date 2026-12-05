package com.example.directoriousuarios.data

data class Usuario(
    val id: Int,
    val firstName: String?,
    val lastName: String?,
    val email: String?,
    val image: String?,
    val username: String?,
    val phone: String?,
    val age: Int?,
    val gender: String?,
    val birthDate: String?,
    val address: Direccion?,
    val company: Empresa?
)

data class Direccion(
    val address: String?,
    val city: String?,
    val state: String?,
    val country: String?
)

data class Empresa(
    val name: String?,
    val title: String?,
    val department: String?
)
