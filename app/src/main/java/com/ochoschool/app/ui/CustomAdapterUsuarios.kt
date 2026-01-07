package com.ochoschool.app.ui

import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ochoschool.app.R
import com.ochoschool.app.modelos.Reclamo
import com.ochoschool.app.modelos.Usuario
import com.ochoschool.app.servicios.ApiServicios
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CustomAdapterUsuarios(private val usuarios: List<Usuario>): RecyclerView.Adapter<CustomAdapterUsuarios.ViewHolder>() {
    override fun onCreateViewHolder(viewGroup: ViewGroup, i: Int): ViewHolder {
        val v = LayoutInflater.from(viewGroup.context).inflate(R.layout.card_layout_usuario, viewGroup, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, i: Int) {
        val usuario = usuarios[i]
        viewHolder.bind(usuario)
    }

    override fun getItemCount(): Int {
        return usuarios.size
    }
    inner class ViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
        private var itemNombre: TextView = itemView.findViewById(R.id.txt_card_nombre_usuario)
        private var itemTipoUsuario: TextView = itemView.findViewById(R.id.txt_card_tipo_usuario)
        private var itemDepto: TextView = itemView.findViewById(R.id.txt_card_depto_usuario)

        fun bind(usuario: Usuario) {
            itemNombre.text = "${usuario.primer_nombre}, ${usuario.primer_apellido}"
            if(usuario.activo == 'N'){
                itemTipoUsuario.text = usuario.tipo_usuario + "(N/A)"
            }
            else{
                itemTipoUsuario.text = usuario.tipo_usuario
            }
            itemDepto.text = usuario.departamento.nombre
        }
    }

}//fin clase