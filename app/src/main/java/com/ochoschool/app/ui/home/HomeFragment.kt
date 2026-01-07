package com.ochoschool.app.ui.home

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.ochoschool.app.R
import com.ochoschool.app.servicios.UsuarioServicio

class HomeFragment : Fragment() {
    //Traigo el usuario logueado
    private val usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private val usuario = usuarioServicio.getUsuario()

    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        val tituloHeader = view.findViewById<TextView>(R.id.nav_header_titulo)
        val subTituloHeader = view.findViewById<TextView>(R.id.nav_header_subtitulo)

        return view

    }

}//fin clase