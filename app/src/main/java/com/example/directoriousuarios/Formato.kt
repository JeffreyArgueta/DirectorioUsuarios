package com.example.directoriousuarios

import android.content.Context
import androidx.core.content.ContextCompat

fun colorGafete(contexto: Context, id: Int): Int {
    val colores = intArrayOf(
        R.color.gafete_cobalto,
        R.color.gafete_mandarina,
        R.color.gafete_turquesa,
        R.color.gafete_magenta,
        R.color.gafete_oro,
        R.color.gafete_violeta
    )
    val indice = Math.floorMod(id, colores.size)
    return ContextCompat.getColor(contexto, colores[indice])
}
