package com.example.directoriousuarios

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.directoriousuarios.adaptadores.AdaptadorUsuario
import com.example.directoriousuarios.databinding.ActivityMainBinding
import com.example.directoriousuarios.databinding.DialogCrearUsuarioBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: UsuariosViewModel by viewModels()
    private var cargando = false
    private var guardando = false
    private val adaptador = AdaptadorUsuario { usuario ->
        val intent = Intent(this, DetalleActivity::class.java)
        intent.putExtra(DetalleActivity.EXTRA_USUARIO_ID, usuario.id)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarInsets()

        binding.rcvUsuarios.layoutManager = LinearLayoutManager(this)
        binding.rcvUsuarios.adapter = adaptador
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.recargar()
        }
        binding.rcvUsuarios.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) {
                    return
                }
                val manager = recyclerView.layoutManager as LinearLayoutManager
                val ultimaVisible = manager.findLastVisibleItemPosition()
                if (ultimaVisible >= adaptador.itemCount - UMBRAL_CARGAR_MAS) {
                    viewModel.cargarMas()
                }
            }
        })
        binding.btnBuscar.setOnClickListener {
            buscarUsuarios()
        }
        binding.edtBusqueda.setOnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                buscarUsuarios()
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
        val dialogBinding = DialogCrearUsuarioBinding.inflate(layoutInflater)
        val dialogo = MaterialAlertDialogBuilder(this)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.guardar, null)
            .setNegativeButton(R.string.cancelar, null)
            .create()
        dialogBinding.bandaGafete.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, R.color.gafete_cobalto))
        dialogo.show()

        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val nombre = (dialogBinding.edtNombre.text?.toString() ?: "").trim()
            val apellido = (dialogBinding.edtApellido.text?.toString() ?: "").trim()
            dialogBinding.tilNombre.error = null
            dialogBinding.tilApellido.error = null

            if (nombre.isEmpty()) {
                dialogBinding.tilNombre.error = getString(R.string.campo_requerido)
            }
            if (apellido.isEmpty()) {
                dialogBinding.tilApellido.error = getString(R.string.campo_requerido)
            }
            if (nombre.isEmpty() || apellido.isEmpty()) {
                return@setOnClickListener
            }

            viewModel.crear(nombre, apellido)
            dialogo.dismiss()
        }
    }

    private fun actualizarCarga() {
        val cargaCentral = cargando && !binding.swipeRefresh.isRefreshing
        val ocupado = cargaCentral || guardando
        binding.progreso.visibility = if (ocupado) View.VISIBLE else View.GONE
        binding.btnBuscar.isEnabled = !cargando
        binding.fabAgregar.isEnabled = !guardando
    }

    private fun buscarUsuarios() {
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

    private fun mostrarEstado(estado: EstadoUsuarios) {
        when (estado) {
            is EstadoUsuarios.Cargando -> {
                cargando = true
                actualizarCarga()
                binding.txvVacio.visibility = View.GONE
            }
            is EstadoUsuarios.CargandoMas -> {
                binding.progresoMas.visibility = View.VISIBLE
            }
            is EstadoUsuarios.Exito -> {
                cargando = false
                binding.progresoMas.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false
                actualizarCarga()
                adaptador.actualizarUsuarios(estado.usuarios)
                if (estado.usuarios.isEmpty()) {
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
                Toast.makeText(this, getString(R.string.usuario_creado, estado.id), Toast.LENGTH_LONG).show()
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

    companion object {
        private const val UMBRAL_CARGAR_MAS = 5
    }
}
