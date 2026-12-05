package com.example.directoriousuarios

import com.google.gson.JsonParseException
import java.io.IOException
import retrofit2.HttpException

fun mensajeDeError(error: Throwable): Int {
    return when (error) {
        is IOException -> R.string.error_sin_conexion
        is HttpException -> R.string.error_servidor
        is JsonParseException -> R.string.error_respuesta_invalida
        else -> R.string.error_desconocido
    }
}
