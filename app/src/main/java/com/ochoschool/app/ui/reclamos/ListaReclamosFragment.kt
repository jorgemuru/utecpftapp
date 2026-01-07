package com.ochoschool.app.ui.reclamos

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ochoschool.app.HomeActivity
import com.ochoschool.app.R
import com.ochoschool.app.modelos.Analista
import com.ochoschool.app.modelos.Estudiante
import com.ochoschool.app.modelos.Reclamo
import com.ochoschool.app.modelos.Tutor
import com.ochoschool.app.servicios.ApiServicios
import com.ochoschool.app.servicios.UsuarioServicio
import com.ochoschool.app.ui.CustomAdapterReclamos
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ListaReclamosFragment : Fragment() {
    private var usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private var elEstudiante: Estudiante? = null
    private var elAnalista: Analista? = null
    private var elTutor: Tutor? = null
    private var idAnalis: Long = 0
    private var idEst: Long = 0

    private var reclamos: List<Reclamo>? = null
    private var misReclamos: MutableList<Reclamo>? = mutableListOf()
    //private var misReclamos: List<Reclamo>? = null
    private val BASE_URL:String = usuarioServicio.getBaseURL()

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun cargarReclamos(BASE_URL: String): List<Reclamo>? {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        return try {
            val response = apiService.obtenerReclamosSuspend(token = "Bearer ${usuarioServicio.getToken()!!}")
            if (response.isSuccessful) {
                val reclamosCargados = response.body()
                Log.e("CARGAR_RECLAMOS", "Reclamos cargados: ${reclamosCargados?.size}")
                reclamosCargados
            } else {
                Toast.makeText(requireContext(), "Error al cargar los reclamos: ${response.message()}", Toast.LENGTH_LONG).show()
                null
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error al conectar con el servidor: ${e.message}", Toast.LENGTH_LONG).show()
            Log.e("CARGAR_RECLAMOS", "Error: ${e.message}")
            null
        }
    }//cargarReclamos

    @RequiresApi(Build.VERSION_CODES.O)
    fun cargarReclamosYRecyclerView(BASE_URL: String, view: View) {
        lifecycleScope.launch {
            val reclamosCargados = cargarReclamos(BASE_URL)

            if (!reclamosCargados.isNullOrEmpty()) {
                when (usuarioServicio.getUsuario().tipo_usuario) {
                    "ANALISTA" -> {
                        elAnalista = usuarioServicio.getAnalista()
                        idAnalis = usuarioServicio.getAnalista().idUsuario!!
                    }
                    "ESTUDIANTE" -> {
                        elEstudiante = usuarioServicio.getEstudiante()
                        idEst = usuarioServicio.getEstudiante().idUsuario!!
                    }
                    "TUTOR" -> {
                        elTutor = usuarioServicio.getTutor()
                    }
                }

                if (idEst > 0) {
                    misReclamos = reclamosCargados.filter { it.estudiante.idUsuario == idEst }.toMutableList()
                    if (!misReclamos.isNullOrEmpty()) {
                        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_reclamos)
                        val adapter = CustomAdapterReclamos(misReclamos!!, lifecycleScope)

                        recyclerView.layoutManager = LinearLayoutManager(requireContext())
                        recyclerView.adapter = adapter
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "No se encontraron reclamos registrados para este usuario",
                            Toast.LENGTH_LONG
                        ).show()
                        cancelar()
                    }
                } else {
                    val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_reclamos)
                    val adapter = CustomAdapterReclamos(reclamosCargados, lifecycleScope)

                    recyclerView.layoutManager = LinearLayoutManager(requireContext())
                    recyclerView.adapter = adapter
                }
            } else {
                Toast.makeText(requireContext(), "Error al cargar los reclamos del usuario", Toast.LENGTH_LONG).show()
                cancelar()
            }
        }
    }//cargarReclamos y Recycler viewers


    private fun filtrarReclamos(losR: List<Reclamo>): List<Reclamo> {
        val losReclamos = listOf<Reclamo>()

        for(unRecla in losR!!){
            if(unRecla.estudiante.idUsuario == elEstudiante?.idUsuario){
                losReclamos.plus(unRecla)
            }
        }
        return losReclamos
    }//filtrarReclamos


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_lista_reclamos, container, false)

        cargarReclamosYRecyclerView(BASE_URL, view)

        //Retorno el view con todos sus elementos
        return view
    }//onCreateView

    private fun cancelar(){
        val i: Intent = Intent(requireContext(), HomeActivity::class.java)
        startActivity(i)
    }

}//fin clase