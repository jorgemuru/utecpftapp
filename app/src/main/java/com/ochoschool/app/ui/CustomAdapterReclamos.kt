package com.ochoschool.app.ui

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.ochoschool.app.MainActivity
import com.ochoschool.app.R
import com.ochoschool.app.modelos.Evento
import com.ochoschool.app.modelos.Reclamo
import com.ochoschool.app.modelos.TipoReclamo
import com.ochoschool.app.modelos.Usuario
import com.ochoschool.app.servicios.ApiServicios
import com.ochoschool.app.servicios.UsuarioServicio
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class CustomAdapterReclamos(private val reclamos: List<Reclamo>, private val scope: CoroutineScope
): RecyclerView.Adapter<CustomAdapterReclamos.ViewHolder>() {
    var usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private var BASE_URL : String = usuarioServicio.getBaseURL()
    private var eventos: List<Evento>? = null
    private var tiposReclamo: List<TipoReclamo>? = null

    override fun onCreateViewHolder(viewGroup: ViewGroup, i: Int): ViewHolder {
        val v = LayoutInflater.from(viewGroup.context).inflate(R.layout.card_layout_reclamo, viewGroup, false)
        return ViewHolder(v)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(viewHolder: ViewHolder, i: Int) {
        val reclamo = reclamos[i]
        viewHolder.bind(reclamo)
        scope.launch {
            cargarEventos(BASE_URL)
            cargarTiposReclamo(BASE_URL)
        }
    }

    override fun getItemCount(): Int {
        return reclamos.size
    }

    inner class ViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
        private var itemTitulo: TextView = itemView.findViewById(R.id.txt_card_tit_reclamo)
        private var itemDescripcion: TextView = itemView.findViewById(R.id.txt_card_desc_reclamo)
        private var itemEvento: TextView = itemView.findViewById(R.id.txt_card_evento_reclamo)
        private var btnEditar: ImageButton = itemView.findViewById(R.id.btn_modificar_reclamo)
        private var btnEliminar: ImageButton = itemView.findViewById(R.id.btn_eliminar_reclamo)

        @RequiresApi(Build.VERSION_CODES.O)
        @SuppressLint("MissingInflatedId")
        fun bind(reclamo: Reclamo) {
            itemTitulo.text = reclamo.titulo
            itemDescripcion.text = reclamo.descripcion
            itemEvento.text = reclamo.evento.toString()

            if(!reclamo.estado.descripcion.equals("INGRESADO")){
                itemEvento.text = "Estado actual: ${reclamo.estado.descripcion}"
                btnEditar.visibility = View.INVISIBLE
                btnEliminar.visibility = View.INVISIBLE

            }

            //Flujo logico del btnEditar -----------------------------------------------------------------
            btnEditar.setOnClickListener {

                //Genero la ventana de dialogo para la modificacion
                val builder = AlertDialog.Builder(itemView.context)
                builder.setTitle("Editar Reclamo")

                // Inflar el diseño del AlertDialog personalizado
                val dialogLayout = LayoutInflater.from(itemView.context).inflate(R.layout.dialogo_editar_reclamo, null)
                builder.setView(dialogLayout)

                val txtTituloEdit = dialogLayout.findViewById<EditText>(R.id.txtIE_EditReclamo_Titulo)
                val txtDescripcionEdit = dialogLayout.findViewById<EditText>(R.id.txtIE_EditReclamo_Descripcion)
                //val posEventoReclamo: Int? = eventos?.indexOf(reclamo.evento)
                //Toast.makeText(itemView.context, "(SPINNER) Posicion del evento devuelto ${posEventoReclamo}", Toast.LENGTH_LONG).show()

                txtTituloEdit.setText(reclamo.titulo)
                txtDescripcionEdit.setText(reclamo.descripcion)

                //Debugg
                //Toast.makeText(itemView.context, "(EVENTOS) se cargaron ${eventos?.size} eventos", Toast.LENGTH_LONG).show()


                builder.setPositiveButton("Guardar") { dialog, _ ->
                    // Obtener los nuevos valores editados
                    var newReclamo: Reclamo? = null
                    val nuevoTitulo = txtTituloEdit.text.toString()
                    val nuevaDescripcion = txtDescripcionEdit.text.toString()
                    val fechaHoy: LocalDateTime = LocalDateTime.now()
                    val fechaHoraActual = convertirFechaAString(fechaHoy)

                    // Aquí puedes guardar los nuevos valores editados del reclamo
                    if(nuevoTitulo.isNotEmpty() && nuevaDescripcion.isNotEmpty()){
                        newReclamo = Reclamo(reclamo.idReclamo, nuevoTitulo, nuevaDescripcion, fechaHoraActual,
                            reclamo.evento, reclamo.estudiante, reclamo.estado, reclamo.tipoReclamo)

                        //Flujo con la logica para persistir el reclamo modificado
                        var guardado: Boolean = false

                        //Instanciamos a Retrofit en la URL con la API a consumir -baseUrl-
                        val retrofit = Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build()

                        val apiService = retrofit.create(ApiServicios::class.java)
                        val call = apiService.guardarReclamo(token = "Bearer ${usuarioServicio.getToken()!!}", newReclamo)

                        call.enqueue(object : Callback<Reclamo> {
                            @RequiresApi(Build.VERSION_CODES.O)
                            override fun onResponse(call: Call<Reclamo>, response:
                            Response<Reclamo>
                            ) {
                                if (response.isSuccessful) {

                                    // La solicitud fue exitosa
                                    response.body()

                                    //Actualizo el listado en el recyclerView
                                    val d: Int = reclamos.indexOf(reclamo)
                                    bindingAdapter!!.notifyItemChanged(d)

                                    Toast.makeText(itemView.context, "Reclamo modificado correctamente", Toast.LENGTH_LONG).show()

                                    // Cerrar el diálogo
                                    dialog.dismiss()
                                } else {
                                    // La solicitud no fue exitosa, muestra un mensaje de error.
                                    val errorMessage = "Error desconocido"
                                    Toast.makeText(itemView.context,"(OR)Error al guardar los cambios: $errorMessage", Toast.LENGTH_LONG).show()
                                }//if OnResponse
                            }//fun onResponse
                            override fun onFailure(call: Call<Reclamo>, t: Throwable) {
                                val errorMessage = t.message ?: "Error desconocido"
                                val url = call.request().url()
                                Toast.makeText(itemView.context,"(OF)Error al guardar los cambios: $errorMessage - $url", Toast.LENGTH_LONG).show()
                            }
                        })//call.enqueue
                    }else{
                        Toast.makeText(
                            itemView.context,
                            "Debe completar todos los datos",
                            Toast.LENGTH_SHORT
                        ).show()

                        //Debugg
                        //val txt_debug: String
                        //txt_debug = "Reclamo: Id:${reclamo.idReclamo}|Titulo: ${nuevoTitulo}| Descricpion: $nuevaDescripcion| Evento: ${newEvento}| Estudiante: ${reclamo.estudiante.documento}| Estado: ${reclamo.estado}| Tipo Rec: $newTipoReclamo"
                        //Log.e("EditarReclamo", txt_debug)
                    }//if datos campos vacios

                }//fin flujo btnGuardar del dialogo

                builder.setNegativeButton("Cancelar") { dialog, _ ->
                    dialog.dismiss()
                }//btnCanelar del dialogo

                val dialog = builder.create()
                dialog.show()

                //Debugging
                //Toast.makeText(itemView.context, "Hiciste clic en el Boton de EDITAR del evento: ${reclamo.titulo}", Toast.LENGTH_LONG).show()
            }//btnEditar.setOnClickListener

            btnEliminar.setOnClickListener {
                val builder = AlertDialog.Builder(itemView.context)
                builder.setTitle("Confirmación")
                builder.setMessage("¿Estás seguro que deseas eliminar este reclamo (${reclamo.titulo})?")

                //Flujo de eliminacion de Reclamo
                builder.setPositiveButton("Sí") { dialog, _ ->
                    //Instanciamos a Retrofit en la URL con la API a consumir -baseUrl-
                    val retrofit = Retrofit.Builder()
                        .baseUrl(BASE_URL)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()

                    val apiService = retrofit.create(ApiServicios::class.java)
                    val call = reclamo.idReclamo?.let { it1 -> apiService.eliminarReclamo(token = "Bearer ${usuarioServicio.getToken()!!}", it1) }

                    if (call != null) {
                        call.enqueue(object : Callback<Void> {
                            @RequiresApi(Build.VERSION_CODES.O)
                            override fun onResponse(
                                call: Call<Void>, response:
                                Response<Void>
                            ) {
                                if (response.isSuccessful) {
                                    // La solicitud fue exitosa
                                    response.body()

                                    //Actualizo el listado en el recyclerView
                                    val i: Int = reclamos.indexOf(reclamo)
                                    reclamos.minus(reclamo)
                                    bindingAdapter?.notifyItemRemoved(i)

                                    Toast.makeText(
                                        itemView.context,
                                        "Reclamo eliminado correctamente",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                } else {
                                    // La solicitud no fue exitosa, muestra un mensaje de error.
                                    val errorMessage = "Error desconocido al eliminar el reclamo"
                                    //Debugging
                                    //val url = call.request().url()
                                    Toast.makeText(
                                        itemView.context,
                                        "(OR)Error con la BD: $errorMessage",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }

                            override fun onFailure(call: Call<Void>, t: Throwable) {
                                val errorMessage = t.message ?: "Error desconocido"
                                //Debugging
                                //val url = call.request().url()
                                Toast.makeText(
                                    itemView.context,
                                    "(OF)Error al eliminar el Reclamo: $errorMessage",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        })
                        // Cerrar el diálogo después de la acción
                        dialog.dismiss()
                    }
                }//fin flujo SI
                builder.setNegativeButton("No") { dialog, _ ->
                    //Cerrar el diálogo si se elige NO
                    dialog.dismiss()
                }
                //Muestra el dialogo
                val dialog = builder.create()
                dialog.show()

            }//btnEliminar.setOnClickListener
            //Debugg
            //Toast.makeText(itemView.context, "Hiciste clic en el Boton de ELIMINAR del evento: " +
            //"${reclamo.titulo}", Toast.LENGTH_LONG).show()
        }//fin bind
    }//fin innerClass

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun cargarEventos(BASE_URL: String): List<Evento>? {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        return try {
            val response = apiService.obtenerEventos(usuarioServicio.getToken()!!)
            if (response.isSuccessful) {
                eventos = response.body()
                Log.e("ONRESP_CARGA_EVTS", "Eventos: ${eventos?.size}")
                eventos
            } else {
                //Toast.makeText(requireContext(), "Error al cargar los eventos: ${response.message()}", Toast.LENGTH_LONG).show()
                null
            }
        } catch (e: Exception) {
            //Toast.makeText(requireContext(), "Error al conectar con el servidor: ${e.message}", Toast.LENGTH_LONG).show()
            Log.e("CARGAR_EVENTOS", "Error: ${e.message}")
            null
        }
    }//cargarEventos

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun cargarTiposReclamo(BASE_URL: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        try {
            val response = apiService.obtenerTiposReclamo(usuarioServicio.getToken()!!)
            if (response.isSuccessful) {
                tiposReclamo = response.body() // Asignar el cuerpo de la respuesta a la variable
                Log.e("CARGAR_TIPOS_RECLAMO", "Tipos de Reclamo cargados: ${tiposReclamo?.size}")
            } else {
                Log.e("CARGAR_TIPOS_RECLAMO", "Error al cargar: ${response.message()}")
            }
        } catch (e: Exception) {
            Log.e("CARGAR_TIPOS_RECLAMO", "Error: ${e.message}")
        }
    }//cargarTiposReclamo

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaAString(unaFecha: LocalDateTime): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return unaFecha.format(formatter)
    }

    fun devolverPosEvento(unEven : Evento): Int{
        var pos: Int
        if(unEven!=null){
            pos = eventos?.indexOf(unEven)!!
        } else{
            pos = 999
        }
        return pos
    }//devolverPosEvento

}//fin clase