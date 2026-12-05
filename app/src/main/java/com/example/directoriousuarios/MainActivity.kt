package com.example.directoriousuarios

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.directoriousuarios.adaptadores.AdaptadorPublicacion
import com.example.directoriousuarios.databinding.ActivityMainBinding
import com.example.directoriousuarios.databinding.DialogCrearPublicacionBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: PublicacionesViewModel by viewModels()
    private var cargando = false
    private var guardando = false
    private val adaptador = AdaptadorPublicacion { publicacion ->
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra(DetalleActivity.EXTRA_PUBLICACION_ID, publicacion.id)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarInsets()

        binding.rcvPublicaciones.layoutManager = LinearLayoutManager(this)
        binding.rcvPublicaciones.adapter = adaptador
        binding.btnBuscar.setOnClickListener {
            buscarPublicaciones()
        }
        binding.edtBusqueda.setOnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                buscarPublicaciones()
                true
            } else {
                false
            }
        }
        binding.fabAgregar.setOnClickListener {
            mostrarDialogoCrear()
        }
        observarEstado()
    }

    private fun mostrarDialogoCrear() {
        val dialogBinding = DialogCrearPublicacionBinding.inflate(layoutInflater)
        val dialogo = AlertDialog.Builder(this)
            .setTitle(R.string.crear_publicacion)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.guardar, null)
            .setNegativeButton(R.string.cancelar, null)
            .create()
        dialogo.show()

        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val titulo = (dialogBinding.edtTitulo.text?.toString() ?: "").trim()
            val contenido = (dialogBinding.edtContenido.text?.toString() ?: "").trim()
            dialogBinding.tilTitulo.error = null
            dialogBinding.tilContenido.error = null

            if (titulo.isEmpty()) {
                dialogBinding.tilTitulo.error = getString(R.string.campo_requerido)
            }
            if (contenido.isEmpty()) {
                dialogBinding.tilContenido.error = getString(R.string.campo_requerido)
            }
            if (titulo.isEmpty() || contenido.isEmpty()) {
                return@setOnClickListener
            }

            viewModel.crear(titulo, contenido)
            dialogo.dismiss()
        }
    }

    private fun actualizarCarga() {
        val ocupado = cargando || guardando
        binding.progreso.visibility = if (ocupado) View.VISIBLE else View.GONE
        binding.btnBuscar.isEnabled = !cargando
        binding.fabAgregar.isEnabled = !guardando
    }

    private fun buscarPublicaciones() {
        val texto = binding.edtBusqueda.text?.toString() ?: ""
        val manager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        manager.hideSoftInputFromWindow(binding.edtBusqueda.windowToken, 0)
        viewModel.buscar(texto.trim())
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
                    viewModel.estadoCreacion.collect { estado ->
                        mostrarCreacion(estado)
                    }
                }
                launch {
                    viewModel.mensajeError.collect { mensaje ->
                        if (mensaje != null) {
                            Toast.makeText(this@MainActivity, getString(mensaje), Toast.LENGTH_LONG).show()
                            viewModel.consumirError()
                        }
                    }
                }
            }
        }
    }

    private fun mostrarEstado(estado: EstadoPublicaciones) {
        when (estado) {
            is EstadoPublicaciones.Cargando -> {
                cargando = true
                actualizarCarga()
                binding.txvVacio.visibility = View.GONE
            }
            is EstadoPublicaciones.Exito -> {
                cargando = false
                actualizarCarga()
                adaptador.actualizarPublicaciones(estado.publicaciones)
                if (estado.publicaciones.isEmpty()) {
                    binding.txvVacio.visibility = View.VISIBLE
                } else {
                    binding.txvVacio.visibility = View.GONE
                }
            }
        }
    }

    private fun mostrarCreacion(estado: EstadoCreacion) {
        when (estado) {
            is EstadoCreacion.Inactivo -> {
                guardando = false
            }
            is EstadoCreacion.Guardando -> {
                guardando = true
            }
            is EstadoCreacion.Creado -> {
                guardando = false
                Toast.makeText(this, getString(R.string.publicacion_creada, estado.id), Toast.LENGTH_LONG).show()
                viewModel.consumirCreacion()
            }
            is EstadoCreacion.Fallo -> {
                guardando = false
                Toast.makeText(this, getString(estado.mensaje), Toast.LENGTH_LONG).show()
                viewModel.consumirCreacion()
            }
        }
        actualizarCarga()
    }
}
