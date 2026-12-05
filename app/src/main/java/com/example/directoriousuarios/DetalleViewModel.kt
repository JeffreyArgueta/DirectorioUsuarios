package com.example.directoriousuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.directoriousuarios.data.Usuario
import com.example.directoriousuarios.services.ClienteApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface EstadoDetalle {
    data object Cargando : EstadoDetalle
    data class Exito(val usuario: Usuario?) : EstadoDetalle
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
            try {
                val usuario = ClienteApi.servicio.detalle(id)
                _estado.value = EstadoDetalle.Exito(usuario)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _estado.value = EstadoDetalle.Exito(null)
                _mensajeError.value = mensajeDeError(error)
            }
        }
    }

    fun consumirError() {
        _mensajeError.value = null
    }
}
