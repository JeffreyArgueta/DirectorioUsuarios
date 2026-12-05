package com.example.directoriousuarios

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.directoriousuarios.data.Usuario
import com.example.directoriousuarios.databinding.ActivityDetalleBinding
import kotlinx.coroutines.launch

class DetalleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalleBinding
    private val viewModel: DetalleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarInsets()

        val id = intent.getIntExtra(EXTRA_USUARIO_ID, -1)
        if (id < 0) {
            Toast.makeText(this, getString(R.string.error_id_invalido), Toast.LENGTH_LONG).show()
            finish()
            return
        }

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
                mostrarUsuario(estado.usuario)
            }
        }
    }

    private fun texto(valor: String?): String {
        if (valor == null || valor.isBlank()) {
            return getString(R.string.no_disponible)
        }
        return valor
    }

    private fun mostrarUsuario(usuario: Usuario?) {
        if (usuario == null) {
            binding.txvNombreCompleto.text = getString(R.string.no_disponible)
            return
        }

        val color = colorGafete(this, usuario.id)
        binding.bandaGafete.setBackgroundColor(color)
        binding.imgDetalle.backgroundTintList =
            ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 64))

        val radio = (14 * resources.displayMetrics.density).toInt()
        Glide.with(this)
            .load(usuario.image)
            .placeholder(R.drawable.ic_usuario)
            .error(R.drawable.ic_usuario)
            .transform(CenterCrop(), RoundedCorners(radio))
            .into(binding.imgDetalle)

        val nombre = "${usuario.firstName ?: ""} ${usuario.lastName ?: ""}".trim()
        binding.txvNombreCompleto.text = texto(nombre)
        binding.txvUsuario.text = texto(usuario.username)
        binding.txvCorreo.text = texto(usuario.email)
        binding.txvTelefono.text = texto(usuario.phone)
        binding.txvEdad.text = texto(usuario.age?.toString())
        binding.txvGenero.text = texto(usuario.gender)
        binding.txvNacimiento.text = texto(usuario.birthDate)

        val direccion = usuario.address
        if (direccion == null) {
            binding.txvDireccion.text = getString(R.string.no_disponible)
        } else {
            val partes = mutableListOf<String>()
            val campos = listOf(direccion.address, direccion.city, direccion.state, direccion.country)
            for (campo in campos) {
                if (!campo.isNullOrBlank()) {
                    partes.add(campo)
                }
            }
            binding.txvDireccion.text = texto(partes.joinToString(", "))
        }

        binding.txvEmpresa.text = texto(usuario.company?.name)
        binding.txvCargo.text = texto(usuario.company?.title)
    }

    companion object {
        const val EXTRA_USUARIO_ID = "usuarioId"
    }
}
