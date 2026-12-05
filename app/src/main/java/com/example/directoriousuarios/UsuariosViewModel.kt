package com.example.directoriousuarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.directoriousuarios.data.NuevoUsuario
import com.example.directoriousuarios.data.RespuestaUsuarios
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
    data class CargandoMas(val usuarios: List<Usuario>) : EstadoUsuarios
    data class Exito(val usuarios: List<Usuario>) : EstadoUsuarios
}

sealed interface EstadoCreacion {
    data object Inactivo : EstadoCreacion
    data object Guardando : EstadoCreacion
    data class Creado(val id: Int) : EstadoCreacion
    data class Fallo(val mensaje: Int) : EstadoCreacion
}

class UsuariosViewModel : ViewModel() {
    private val _estado = MutableStateFlow<EstadoUsuarios>(EstadoUsuarios.Cargando)
    val estado: StateFlow<EstadoUsuarios> = _estado.asStateFlow()

    private val _mensajeError = MutableStateFlow<Int?>(null)
    val mensajeError: StateFlow<Int?> = _mensajeError.asStateFlow()
    private val _estadoCreacion = MutableStateFlow<EstadoCreacion>(EstadoCreacion.Inactivo)
    val estadoCreacion: StateFlow<EstadoCreacion> = _estadoCreacion.asStateFlow()
    private var trabajo: Job? = null
    private val acumulados = mutableListOf<Usuario>()
    private var consultaActual = ""
    private var total = 0
    private var masBloqueado = false

    init {
        cargarUsuarios()
    }

    fun cargarUsuarios() {
        cargarPrimeraPagina("")
    }

    fun buscar(texto: String) {
        cargarPrimeraPagina(texto.trim())
    }

    fun recargar() {
        cargarPrimeraPagina(consultaActual)
    }

    private suspend fun pedirPagina(consulta: String, saltar: Int): RespuestaUsuarios {
        if (consulta.isEmpty()) {
            return ClienteApi.servicio.listar(TAMANO_PAGINA, saltar)
        }
        return ClienteApi.servicio.buscar(consulta, TAMANO_PAGINA, saltar)
    }

    private fun cargarPrimeraPagina(consulta: String) {
        trabajo?.cancel()
        trabajo = viewModelScope.launch {
            _estado.value = EstadoUsuarios.Cargando
            try {
                val respuesta = pedirPagina(consulta, 0)
                val usuarios = respuesta.users ?: emptyList()
                acumulados.clear()
                acumulados.addAll(usuarios)
                consultaActual = consulta
                total = respuesta.total ?: usuarios.size
                masBloqueado = false
                _estado.value = EstadoUsuarios.Exito(acumulados.toList())
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _estado.value = EstadoUsuarios.Exito(acumulados.toList())
                _mensajeError.value = mensajeDeError(error)
            }
        }
    }

    fun cargarMas() {
        if (trabajo?.isActive == true || masBloqueado || acumulados.size >= total) {
            return
        }
        trabajo = viewModelScope.launch {
            _estado.value = EstadoUsuarios.CargandoMas(acumulados.toList())
            try {
                val respuesta = pedirPagina(consultaActual, acumulados.size)
                val usuarios = respuesta.users ?: emptyList()
                if (usuarios.isEmpty()) {
                    total = acumulados.size
                }
                acumulados.addAll(usuarios)
                _estado.value = EstadoUsuarios.Exito(acumulados.toList())
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                masBloqueado = true
                _estado.value = EstadoUsuarios.Exito(acumulados.toList())
                _mensajeError.value = mensajeDeError(error)
            }
        }
    }

    fun crear(nombre: String, apellido: String) {
        if (_estadoCreacion.value == EstadoCreacion.Guardando) {
            return
        }
        viewModelScope.launch {
            _estadoCreacion.value = EstadoCreacion.Guardando
            try {
                val creado = ClienteApi.servicio.crear(NuevoUsuario(nombre, apellido))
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

    companion object {
        private const val TAMANO_PAGINA = 30
    }
}
