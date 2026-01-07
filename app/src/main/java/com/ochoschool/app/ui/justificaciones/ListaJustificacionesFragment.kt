package com.ochoschool.app.ui.justificaciones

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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.GsonBuilder
import com.ochoschool.app.HomeActivity
import com.ochoschool.app.R
import com.ochoschool.app.modelos.Analista
import com.ochoschool.app.modelos.Base64ToByteArrayAdapter
import com.ochoschool.app.modelos.ByteArrayAsJsonArrayAdapter
import com.ochoschool.app.modelos.Estudiante
import com.ochoschool.app.modelos.Evento
import com.ochoschool.app.modelos.JsonArrayToByteArrayAdapter
import com.ochoschool.app.modelos.Justificacion
import com.ochoschool.app.modelos.Reclamo
import com.ochoschool.app.modelos.Tutor
import com.ochoschool.app.modelos.Usuario
import com.ochoschool.app.servicios.ApiServicios
import com.ochoschool.app.servicios.UsuarioServicio
import com.ochoschool.app.ui.CustomAdapterEventos
import com.ochoschool.app.ui.CustomAdapterJustificaciones
import com.ochoschool.app.ui.CustomAdapterReclamos
import com.ochoschool.app.ui.CustomAdapterUsuarios
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.stream.Collectors

class ListaJustificacionesFragment : Fragment() {
    private var usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private var elEstudiante: Estudiante? = null
    private var elAnalista: Analista? = null
    private var elTutor: Tutor? = null
    private var idAnalis: Long = 0
    private var idEst: Long = 0

    private var justificaciones: List<Justificacion>? = null
    private var misJustificaciones: MutableList<Justificacion>? = mutableListOf()
    private val BASE_URL:String = usuarioServicio.getBaseURL()

    private fun cargarJustificaciones(BASE_URL: String){
        val gson = GsonBuilder()
            .registerTypeAdapter(ByteArray::class.java, Base64ToByteArrayAdapter())
            .create()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)
        val call = apiService.obtenerJustificaciones(token = "Bearer ${usuarioServicio.getToken()!!}")

        call.enqueue(object : Callback<List<Justificacion>> {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onResponse(call: Call<List<Justificacion>>, response:
            Response<List<Justificacion>>
            ) {
                if (response.isSuccessful) {

                    // La solicitud fue exitosa
                    justificaciones = response.body()

                    when(usuarioServicio.getUsuario().tipo_usuario){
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

                    //Debug
                    Log.e("LISTA-JUSTIF", "Total justif: "+ justificaciones?.size.toString())
                    //Log.e("ESTUDIANTE", "Estudiante: "+ elEstudiante!!.usuario)

                    //Controlar que tenga reclamos el estudiante// misReclamos!!
                    if(!justificaciones.isNullOrEmpty()){
                        if(idEst > 0) {
                            //Debug
                            //Log.e("CONVOCA-EVENTO", "ConvocadoEvento:")

                            for (unaJ in justificaciones!!) {
                                //Debugg
                                val txt_debug = "En el FOR || Justificacion: ${unaJ.convocadoEvento.estudiante.idUsuario.toString()}"
                                Log.e("DEBUG 2---:::::", txt_debug)

                                if (unaJ.convocadoEvento.estudiante.idUsuario == elEstudiante!!.idUsuario) {
                                    misJustificaciones?.add(unaJ)
                                }

                            }
                            //Debug
                            //Toast.makeText(requireContext(), "Usted (${idEst}) tiene ${misReclamos?.size} registrados", Toast.LENGTH_LONG).show()
                            if (!misJustificaciones.isNullOrEmpty()) {
                                val recyclerView =
                                    view?.findViewById<RecyclerView>(R.id.recycler_justificaciones)
                                val adapter = CustomAdapterJustificaciones(misJustificaciones!!)

                                recyclerView?.layoutManager = LinearLayoutManager(requireContext())
                                recyclerView?.adapter = adapter
                            } else {
                                Toast.makeText(
                                    requireContext(),
                                    "No se encontraron justificaciones registradas para este usuario",
                                    Toast.LENGTH_LONG
                                ).show()
                                cancelar()
                            }
                        }else{
                            val recyclerView =
                                view?.findViewById<RecyclerView>(R.id.recycler_justificaciones)
                            val adapter = CustomAdapterJustificaciones(justificaciones!!)

                            recyclerView?.layoutManager = LinearLayoutManager(requireContext())
                            recyclerView?.adapter = adapter
                        }

                    }else{
                        Toast.makeText(requireContext(), "Error al cargar las justificaciones del usuario", Toast.LENGTH_LONG).show()
                        cancelar()
                    }

                } else {
                    // La solicitud no fue exitosa, muestra un mensaje de error.
                    val errorMessage = "Error desconocido"
                    val url = call.request().url()
                    Toast.makeText(requireContext(),"(OR)Error con la BD: $errorMessage - $url", Toast.LENGTH_LONG).show()
                }
            }
            override fun onFailure(call: Call<List<Justificacion>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(requireContext(),"(OF)Error con la BD: $errorMessage", Toast.LENGTH_LONG).show()
                //Debugg
                //val errorBody = response.errorBody()?.string()
                //txt_debugg = "Error Body:" + errorBody
                Log.e("(OF)Lista-Just(B64)", errorMessage + "|| MisJusti: ${misJustificaciones?.size.toString()} || Justifi: ${justificaciones?.size.toString()}")
            }
        })
    }//cargarJustificaciones


    private fun filtrarJustificaciones(lasJ: List<Justificacion>): List<Justificacion> {
        val lasJustis = listOf<Justificacion>()

        for(unaJusti in lasJustis!!){
            if(unaJusti.convocadoEvento.estudiante.idUsuario == elEstudiante?.idUsuario){
                lasJustis.plus(unaJusti)
            }
        }
        return lasJustis

    }//filtrarReclamos

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_lista_justificaciones, container, false)
        cargarJustificaciones(BASE_URL)

        //Retorno el view con todos sus elementos
        return view
    }//onCreateView

    private fun cancelar(){
        val i: Intent = Intent(requireContext(), HomeActivity::class.java)
        startActivity(i)
    }

}//fin clase