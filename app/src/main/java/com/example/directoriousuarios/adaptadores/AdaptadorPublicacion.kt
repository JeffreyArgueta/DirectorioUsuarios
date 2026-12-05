package com.example.directoriousuarios.adaptadores

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.directoriousuarios.R
import com.example.directoriousuarios.data.Publicacion
import com.example.directoriousuarios.unirEtiquetas
import com.example.directoriousuarios.databinding.ItemPublicacionBinding

class AdaptadorPublicacion(
    private val alSeleccionar: (Publicacion) -> Unit
) : RecyclerView.Adapter<AdaptadorPublicacion.ViewHolder>() {
    private val publicaciones = mutableListOf<Publicacion>()

    class ViewHolder(val binding: ItemPublicacionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemPublicacionBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val publicacion = publicaciones[position]
        val contexto = holder.binding.root.context

        holder.binding.txvTitulo.text = publicacion.title ?: ""
        holder.binding.txvVistas.text = contexto.getString(R.string.vistas, publicacion.views ?: 0)

        var etiquetas = unirEtiquetas(publicacion.tags)
        if (etiquetas.isEmpty()) {
            etiquetas = contexto.getString(R.string.sin_etiquetas)
        }
        holder.binding.txvEtiquetas.text = etiquetas

        holder.binding.root.setOnClickListener {
            alSeleccionar(publicacion)
        }
    }

    override fun getItemCount(): Int {
        return publicaciones.size
    }

    fun actualizarPublicaciones(nuevasPublicaciones: List<Publicacion>) {
        publicaciones.clear()
        publicaciones.addAll(nuevasPublicaciones)
        notifyDataSetChanged()
    }
}
