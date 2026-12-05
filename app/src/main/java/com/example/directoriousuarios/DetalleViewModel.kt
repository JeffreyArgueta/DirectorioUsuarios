package com.example.directoriousuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.directoriousuarios.data.Comentario
import com.example.directoriousuarios.data.Publicacion
import com.example.directoriousuarios.services.ClienteApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface EstadoDetalle {
    data object Cargando : EstadoDetalle
    data class Exito(val publicacion: Publicacion?, val comentarios: List<Comentario>) : EstadoDetalle
}

class DetalleViewModel : ViewModel() {
    private val _estado = MutableStateFlow<EstadoDetalle>(EstadoDetalle.Cargando)
    val estado: StateFlow<EstadoDetalle> = _estado.asStateFlow()

    private val _mensajeError = MutableStateFlow<Int?>(null)
    val mensajeError: StateFlow<Int?> = _mensajeError.asStateFlow()

    private var solicitado = false

    fun cargar(id: Int) {
        if (solicitado) {
            return
        }
        solicitado = true

        viewModelScope.launch {
            _estado.value = EstadoDetalle.Cargando
            var publicacion: Publicacion? = null
            var comentarios: List<Comentario> = emptyList()
            try {
                publicacion = ClienteApi.servicio.detalle(id)
                comentarios = ClienteApi.servicio.comentarios(id).comments ?: emptyList()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _mensajeError.value = mensajeDeError(error)
            }
            _estado.value = EstadoDetalle.Exito(publicacion, comentarios)
        }
    }

    fun consumirError() {
        _mensajeError.value = null
    }
}
