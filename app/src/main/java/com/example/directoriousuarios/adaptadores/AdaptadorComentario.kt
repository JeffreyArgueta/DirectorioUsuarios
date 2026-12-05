package com.example.directoriousuarios.adaptadores

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.directoriousuarios.R
import com.example.directoriousuarios.data.Comentario
import com.example.directoriousuarios.databinding.ItemComentarioBinding

class AdaptadorComentario : RecyclerView.Adapter<AdaptadorComentario.ViewHolder>() {
    private val comentarios = mutableListOf<Comentario>()

    class ViewHolder(val binding: ItemComentarioBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemComentarioBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val comentario = comentarios[position]
        val contexto = holder.binding.root.context

        var autor = comentario.user?.fullName
        if (autor.isNullOrBlank()) {
            autor = comentario.user?.username
        }
        if (autor.isNullOrBlank()) {
            autor = contexto.getString(R.string.autor_anonimo)
        }

        holder.binding.txvAutor.text = autor
        holder.binding.txvComentario.text = comentario.body ?: ""
        holder.binding.txvLikesComentario.text =
            contexto.getString(R.string.likes_comentario, comentario.likes ?: 0)
    }

    override fun getItemCount(): Int {
        return comentarios.size
    }

    fun actualizarComentarios(nuevosComentarios: List<Comentario>) {
        comentarios.clear()
        comentarios.addAll(nuevosComentarios)
        notifyDataSetChanged()
    }
}
