package com.example.directoriousuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.directoriousuarios.data.NuevaPublicacion
import com.example.directoriousuarios.data.Publicacion
import com.example.directoriousuarios.services.ClienteApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface EstadoPublicaciones {
    data object Cargando : EstadoPublicaciones
    data class Exito(val publicaciones: List<Publicacion>) : EstadoPublicaciones
}

sealed interface EstadoCreacion {
    data object Inactivo : EstadoCreacion
    data object Guardando : EstadoCreacion
    data class Creado(val id: Int) : EstadoCreacion
    data class Fallo(val mensaje: Int) : EstadoCreacion
}

class PublicacionesViewModel : ViewModel() {
    private val _estado = MutableStateFlow<EstadoPublicaciones>(EstadoPublicaciones.Cargando)
    val estado: StateFlow<EstadoPublicaciones> = _estado.asStateFlow()

    private val _mensajeError = MutableStateFlow<Int?>(null)
    val mensajeError: StateFlow<Int?> = _mensajeError.asStateFlow()
    private val _estadoCreacion = MutableStateFlow<EstadoCreacion>(EstadoCreacion.Inactivo)
    val estadoCreacion: StateFlow<EstadoCreacion> = _estadoCreacion.asStateFlow()
    private var trabajo: Job? = null
    private var ultimasPublicaciones: List<Publicacion> = emptyList()

    init {
        cargarPublicaciones()
    }

    fun cargarPublicaciones() {
        ejecutar { ClienteApi.servicio.listar().posts }
    }

    fun buscar(texto: String) {
        val consulta = texto.trim()
        if (consulta.isEmpty()) {
            cargarPublicaciones()
            return
        }
        ejecutar { ClienteApi.servicio.buscar(consulta).posts }
    }

    private fun ejecutar(consulta: suspend () -> List<Publicacion>?) {
        trabajo?.cancel()
        trabajo = viewModelScope.launch {
            _estado.value = EstadoPublicaciones.Cargando
            try {
                ultimasPublicaciones = consulta() ?: emptyList()
                _estado.value = EstadoPublicaciones.Exito(ultimasPublicaciones)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _estado.value = EstadoPublicaciones.Exito(ultimasPublicaciones)
                _mensajeError.value = mensajeDeError(error)
            }
        }
    }

    fun crear(titulo: String, contenido: String) {
        if (_estadoCreacion.value == EstadoCreacion.Guardando) {
            return
        }
        viewModelScope.launch {
            _estadoCreacion.value = EstadoCreacion.Guardando
            try {
                val creado = ClienteApi.servicio.crear(NuevaPublicacion(titulo, contenido, 1))
                _estadoCreacion.value = EstadoCreacion.Creado(creado.id)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _estadoCreacion.value = EstadoCreacion.Fallo(mensajeDeError(error))
            }
        }
    }

    fun consumirCreacion() {
        _estadoCreacion.value = EstadoCreacion.Inactivo
    }

    fun consumirError() {
        _mensajeError.value = null
    }
}
