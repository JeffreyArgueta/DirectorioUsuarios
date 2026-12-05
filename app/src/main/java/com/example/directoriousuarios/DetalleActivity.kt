package com.example.directoriousuarios

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.directoriousuarios.adaptadores.AdaptadorComentario
import com.example.directoriousuarios.data.Comentario
import com.example.directoriousuarios.data.Publicacion
import com.example.directoriousuarios.databinding.ActivityDetalleBinding
import kotlinx.coroutines.launch

class DetalleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalleBinding
    private val viewModel: DetalleViewModel by viewModels()
    private val adaptadorComentarios = AdaptadorComentario()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarInsets()

        val id = intent.getIntExtra(EXTRA_PUBLICACION_ID, -1)
        if (id < 0) {
            Toast.makeText(this, getString(R.string.error_id_invalido), Toast.LENGTH_LONG).show()
            finish()
            return
        }

        binding.rcvComentarios.layoutManager = LinearLayoutManager(this)
        binding.rcvComentarios.adapter = adaptadorComentarios
        observarEstado()
        viewModel.cargar(id)
    }

    private fun ajustarInsets() {
        val raiz = binding.root
        val izquierda = raiz.paddingLeft
        val arriba = raiz.paddingTop
        val derecha = raiz.paddingRight
        val abajo = raiz.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(raiz) { vista, insets ->
            val tipos = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            val espacios = insets.getInsets(tipos)
            vista.setPadding(
                izquierda + espacios.left,
                arriba + espacios.top,
                derecha + espacios.right,
                abajo + espacios.bottom
            )
            insets
        }
    }

    private fun observarEstado() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.estado.collect { estado ->
                        mostrarEstado(estado)
                    }
                }
                launch {
                    viewModel.mensajeError.collect { mensaje ->
                        if (mensaje != null) {
                            Toast.makeText(this@DetalleActivity, getString(mensaje), Toast.LENGTH_LONG).show()
                            viewModel.consumirError()
                        }
                    }
                }
            }
        }
    }

    private fun mostrarEstado(estado: EstadoDetalle) {
        when (estado) {
            is EstadoDetalle.Cargando -> {
                binding.progreso.visibility = View.VISIBLE
                binding.grupoDetalle.visibility = View.INVISIBLE
            }
            is EstadoDetalle.Exito -> {
                binding.progreso.visibility = View.GONE
                binding.grupoDetalle.visibility = View.VISIBLE
                mostrarPublicacion(estado.publicacion)
                mostrarComentarios(estado.publicacion, estado.comentarios)
            }
        }
    }

    private fun texto(valor: String?): String {
        if (valor == null || valor.isBlank()) {
            return getString(R.string.no_disponible)
        }
        return valor
    }

    private fun mostrarPublicacion(publicacion: Publicacion?) {
        if (publicacion == null) {
            binding.txvTitulo.text = getString(R.string.no_disponible)
            return
        }

        binding.txvTitulo.text = texto(publicacion.title)
        binding.txvContenido.text = texto(publicacion.body)
        binding.txvEtiquetas.text = texto(unirEtiquetas(publicacion.tags))
        binding.txvVistas.text = texto(publicacion.views?.toString())

        val reacciones = publicacion.reactions
        if (reacciones == null) {
            binding.txvReacciones.text = getString(R.string.no_disponible)
        } else {
            binding.txvReacciones.text = getString(
                R.string.reacciones,
                reacciones.likes ?: 0,
                reacciones.dislikes ?: 0
            )
        }

        binding.txvUserId.text = texto(publicacion.userId?.toString())
    }

    private fun mostrarComentarios(publicacion: Publicacion?, comentarios: List<Comentario>) {
        if (publicacion == null) {
            binding.grupoComentarios.visibility = View.GONE
            return
        }

        binding.grupoComentarios.visibility = View.VISIBLE
        binding.txvEncabezadoComentarios.text =
            getString(R.string.encabezado_comentarios, comentarios.size)
        adaptadorComentarios.actualizarComentarios(comentarios)

        if (comentarios.isEmpty()) {
            binding.rcvComentarios.visibility = View.GONE
            binding.txvSinComentarios.visibility = View.VISIBLE
        } else {
            binding.rcvComentarios.visibility = View.VISIBLE
            binding.txvSinComentarios.visibility = View.GONE
        }
    }

    companion object {
        const val EXTRA_PUBLICACION_ID = "publicacionId"
    }
}
