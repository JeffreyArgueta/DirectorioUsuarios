package com.example.directoriousuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.directoriousuarios.data.Usuario
import com.example.directoriousuarios.services.ClienteApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface EstadoUsuarios {
    data object Cargando : EstadoUsuarios
    data class Exito(val usuarios: List<Usuario>) : EstadoUsuarios
}

class UsuariosViewModel : ViewModel() {
    private val _estado = MutableStateFlow<EstadoUsuarios>(EstadoUsuarios.Cargando)
    val estado: StateFlow<EstadoUsuarios> = _estado.asStateFlow()

    private val _mensajeError = MutableStateFlow<Int?>(null)
    val mensajeError: StateFlow<Int?> = _mensajeError.asStateFlow()
    private var trabajo: Job? = null
    private var ultimosUsuarios: List<Usuario> = emptyList()

    init {
        cargarUsuarios()
    }

    fun cargarUsuarios() {
        ejecutar { ClienteApi.servicio.listar().users }
    }

    fun buscar(texto: String) {
        val consulta = texto.trim()
        if (consulta.isEmpty()) {
            cargarUsuarios()
            return
        }
        ejecutar { ClienteApi.servicio.buscar(consulta).users }
    }

    private fun ejecutar(consulta: suspend () -> List<Usuario>?) {
        trabajo?.cancel()
        trabajo = viewModelScope.launch {
            _estado.value = EstadoUsuarios.Cargando
            try {
                ultimosUsuarios = consulta() ?: emptyList()
                _estado.value = EstadoUsuarios.Exito(ultimosUsuarios)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _estado.value = EstadoUsuarios.Exito(ultimosUsuarios)
                _mensajeError.value = mensajeDeError(error)
            }
        }
    }

    fun consumirError() {
        _mensajeError.value = null
    }
}
