package com.ochoschool.app.ui.eventos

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
import com.ochoschool.app.modelos.ConvocadoEvento
import com.ochoschool.app.modelos.Evento
import com.ochoschool.app.modelos.Usuario
import com.ochoschool.app.servicios.ApiServicios
import com.ochoschool.app.servicios.UsuarioServicio
import com.ochoschool.app.ui.CustomAdapterEventos
import com.ochoschool.app.ui.CustomAdapterUsuarios
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ListaEventosFragment : Fragment() {
    private var usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private var elToken = usuarioServicio.getToken()
    private var elUsuario: Usuario? = null

    private var eventos: List<Evento>? = null
    private var convocados: List<ConvocadoEvento>? = null
    private val BASE_URL:String = usuarioServicio.getBaseURL()


    //Logica nueva DIC/24
    private fun configurarRecyclerView(view: View) {
        if (!eventos.isNullOrEmpty() && !convocados.isNullOrEmpty()) {
            val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_eventos)
            val adapter = CustomAdapterEventos(eventos!!, convocados!!)
            recyclerView.layoutManager = LinearLayoutManager(requireContext())
            recyclerView.adapter = adapter
        } else {
            Toast.makeText(requireContext(), "Error al cargar los datos.", Toast.LENGTH_LONG).show()
            cancelar()
        }
    }//fin configurarRecyclerView

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun cargarEventos(BASE_URL: String): List<Evento>? {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        return try {
            val response = apiService.obtenerEventos(token = "Bearer ${usuarioServicio.getToken()!!}")
            if (response.isSuccessful) {
                val eventosCargados = response.body()
                Log.e("ONRESP_CARGA_EVTS", "Eventos: ${eventosCargados?.size}")
                eventosCargados
            } else {
                Toast.makeText(requireContext(), "Error al cargar los eventos: ${response.message()}", Toast.LENGTH_LONG).show()
                null
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error al conectar con el servidor: ${e.message}", Toast.LENGTH_LONG).show()
            Log.e("CARGAR_EVENTOS", "Error: ${e.message}")
            null
        }
    }//cargarEventos

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun cargarConvocados(BASE_URL: String): List<ConvocadoEvento>? {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        return try {
            val response = apiService.obtenerConvocadosEvento(token = "Bearer ${usuarioServicio.getToken()!!}")
            Log.e("CARGAR_CONV-EVEN", "Token: ${elToken}")
            Log.e("CARGAR_CONV-EVEN", "URL: ${response.raw().request().url()}")
            if (response.isSuccessful) {
                val convocadosCargados = response.body()
                Log.e("CARGAR_CONV-EVEN(OK)", "Convocados: ${convocadosCargados?.size}")
                convocadosCargados
            } else {
                Toast.makeText(requireContext(), "Error al cargar los convocados: ${response.message()}", Toast.LENGTH_LONG).show()
                Log.e("CARGAR_CONV-EVEN(ERR)", "Code: ${response.code()} || Body: ${response.raw().body()}")
                Log.e("CARGAR_CONV-EVEN(ERR)", "Error: ${response.message()}")
                null
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error al conectar con el servidor: ${e.message}", Toast.LENGTH_LONG).show()
            Log.e("CARGAR_CONVOCADOS", "Error: ${e.message}")
            null
        }
    }//cargarConvocados

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_lista_eventos, container, false)

        elUsuario = usuarioServicio.getUsuario()

        var datosCargados = 0
        val totalDatos = 2

        val onDatosCargados = {
            datosCargados++
            if (datosCargados == totalDatos) {
                configurarRecyclerView(view)
            }
        }

        lifecycleScope.launch {
            // 1. Cargar eventos
            eventos = cargarEventos(BASE_URL)

            // 2. 🔐 Si es tutor, filtrar eventos luego de haberlos cargado
            if (elUsuario?.tipo_usuario == "TUTOR") {
                eventos = eventos?.filter { evento ->
                    evento.tutores?.any { tutor -> tutor.idUsuario == elUsuario?.idUsuario } == true
                }
            }

            onDatosCargados() // luego de eventos

            // 3. Cargar convocados
            convocados = cargarConvocados(BASE_URL)
            onDatosCargados()
        }

        return view
    } //fin onCreateView

    private fun cancelar(){
        val i: Intent = Intent(requireContext(), HomeActivity::class.java)
        startActivity(i)
    }

}//fin clase