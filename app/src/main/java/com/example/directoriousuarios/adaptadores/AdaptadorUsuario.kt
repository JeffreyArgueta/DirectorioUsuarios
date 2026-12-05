package com.example.directoriousuarios.adaptadores

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.directoriousuarios.R
import com.example.directoriousuarios.data.Usuario
import com.example.directoriousuarios.colorGafete
import com.example.directoriousuarios.databinding.ItemUsuarioBinding

class AdaptadorUsuario(
    private val alSeleccionar: (Usuario) -> Unit
) : RecyclerView.Adapter<AdaptadorUsuario.ViewHolder>() {
    private val usuarios = mutableListOf<Usuario>()

    class ViewHolder(val binding: ItemUsuarioBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemUsuarioBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val usuario = usuarios[position]
        holder.binding.txvNombre.text = usuario.firstName ?: ""
        holder.binding.txvApellido.text = usuario.lastName ?: ""
        holder.binding.txvCorreo.text = usuario.email ?: ""

        val contexto = holder.binding.root.context
        val color = colorGafete(contexto, usuario.id)
        holder.binding.bandaGafete.setBackgroundColor(color)
        holder.binding.imgUsuario.backgroundTintList =
            ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 64))

        val radio = (10 * contexto.resources.displayMetrics.density).toInt()
        Glide.with(holder.binding.root)
            .load(usuario.image)
            .placeholder(R.drawable.ic_usuario)
            .error(R.drawable.ic_usuario)
            .transform(CenterCrop(), RoundedCorners(radio))
            .into(holder.binding.imgUsuario)
        holder.binding.root.setOnClickListener {
            alSeleccionar(usuario)
        }
    }

    override fun getItemCount(): Int {
        return usuarios.size
    }

    fun actualizarUsuarios(nuevosUsuarios: List<Usuario>) {
        usuarios.clear()
        usuarios.addAll(nuevosUsuarios)
        notifyDataSetChanged()
    }
}
