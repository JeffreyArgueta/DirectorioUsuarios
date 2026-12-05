package com.example.directoriousuarios

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.directoriousuarios.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ajustarInsets()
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
}
