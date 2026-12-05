package com.example.directoriousuarios

fun unirEtiquetas(etiquetas: List<String>?): String {
    var texto = ""
    if (etiquetas != null) {
        for (etiqueta in etiquetas) {
            if (texto.isNotEmpty()) {
                texto += ", "
            }
            texto += etiqueta
        }
    }
    return texto
}
