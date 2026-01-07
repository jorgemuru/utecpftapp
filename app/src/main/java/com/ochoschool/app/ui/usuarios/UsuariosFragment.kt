package com.ochoschool.app.ui.usuarios

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ochoschool.app.HomeActivity
import com.ochoschool.app.R
import com.ochoschool.app.modelos.Estudiante
import com.ochoschool.app.modelos.Reclamo
import com.ochoschool.app.modelos.Usuario
import com.ochoschool.app.servicios.ApiServicios
import com.ochoschool.app.servicios.UsuarioServicio
import com.ochoschool.app.ui.CustomAdapterReclamos
import com.ochoschool.app.ui.CustomAdapterUsuarios
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class UsuariosFragment : Fragment() {
    private var usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private var elUsuario: Usuario? = null

    private var usuarios: List<Usuario>? = null
    private val BASE_URL:String = usuarioServicio.getBaseURL()

    private suspend fun cargarUsuarios(BASE_URL: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        try {
            // Llamada suspendida para obtener los usuarios
            usuarios = apiService.obtenerUsuarios("Bearer ${usuarioServicio.getToken()!!}")

            // Actualiza la UI en el hilo principal
            withContext(Dispatchers.Main) {
                if (!usuarios.isNullOrEmpty()) {
                    val recyclerView = view?.findViewById<RecyclerView>(R.id.recycler_usuarios)
                    val adapter = CustomAdapterUsuarios(usuarios!!)

                    recyclerView?.layoutManager = LinearLayoutManager(requireContext())
                    recyclerView?.adapter = adapter
                } else {
                    Toast.makeText(requireContext(), "Error al cargar los usuarios", Toast.LENGTH_LONG).show()
                    cancelar()
                }
            }
        } catch (e: Exception) {
            // Manejar errores de conexión o de la API
            Log.e("LIST-USRS", "Error al cargar los usuarios: ${e.message}")
            withContext(Dispatchers.Main) {
                Toast.makeText(requireContext(), "Error al cargar los usuarios: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_usuarios, container, false)

        elUsuario = usuarioServicio.getUsuario()

        lifecycleScope.launch {
            cargarUsuarios(BASE_URL)
        }

        //cargarUsuarios(BASE_URL)

        //Retorno la vista para mostrarla
        return view
    }//onCreateView


    private fun cancelar(){
        val i: Intent = Intent(requireContext(), HomeActivity::class.java)
        startActivity(i)
    }

}//fin clase