package com.example.directoriousuarios

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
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
import com.example.directoriousuarios.adaptadores.AdaptadorUsuario
import com.example.directoriousuarios.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: UsuariosViewModel by viewModels()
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
        observarEstado()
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
                binding.progreso.visibility = View.VISIBLE
                binding.btnBuscar.isEnabled = false
                binding.txvVacio.visibility = View.GONE
            }
            is EstadoUsuarios.Exito -> {
                binding.progreso.visibility = View.GONE
                binding.btnBuscar.isEnabled = true
                adaptador.actualizarUsuarios(estado.usuarios)
                if (estado.usuarios.isEmpty()) {
                    binding.txvVacio.visibility = View.VISIBLE
                } else {
                    binding.txvVacio.visibility = View.GONE
                }
            }
        }
    }
}
