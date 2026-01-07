package com.ochoschool.app.ui.justificaciones

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.GsonBuilder
import com.ochoschool.app.HomeActivity
import com.ochoschool.app.R
import com.ochoschool.app.modelos.Base64ToByteArrayAdapter
import com.ochoschool.app.modelos.ByteArrayAsJsonArrayAdapter
import com.ochoschool.app.modelos.ConvocadoEvento
import com.ochoschool.app.modelos.Estado
import com.ochoschool.app.modelos.Estudiante
import com.ochoschool.app.modelos.Evento
import com.ochoschool.app.modelos.JsonArrayToByteArrayAdapter
import com.ochoschool.app.modelos.Justificacion
import com.ochoschool.app.servicios.ApiServicios
import com.ochoschool.app.servicios.UsuarioServicio
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

class AltaJustificacionFragment : Fragment() {
    private var usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private var elEstudiante: Estudiante? = usuarioServicio.getEstudiante()
    @RequiresApi(Build.VERSION_CODES.O)
    private var fechaHoy: LocalDateTime = LocalDateTime.now()

    private lateinit var txtDetalle: TextInputEditText
    private lateinit var spinnerEventosAltaJust: Spinner
    private lateinit var newEvento: Evento
    private var archivoAdjunto: ByteArray? = null
    private lateinit var btnSubirCert: Button
    private lateinit var btnCancelar: Button
    private lateinit var btnGuardar: Button
    private lateinit var txtMsjArchivo: TextView
    private lateinit var txt_debugg: String

    private var eventos: List<Evento>? = null
    private var listaConvocados: List<ConvocadoEvento>? = null
    private var eventosUsuario: MutableList<Evento> = mutableListOf()


    private val BASE_URL:String = usuarioServicio.getBaseURL()

    private val REQUEST_IMAGE_CAPTURE = 1
    private val REQUEST_IMAGE_PICK = 2


    //Revisar la logica que levanta los eventos a los que fue convocado el estudiante.

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun cargarConvocadosEvento(BASE_URL: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        try {
            val response = apiService.obtenerConvocadosEvento(token = "Bearer ${usuarioServicio.getToken()!!}")
            if (response.isSuccessful) {
                listaConvocados = response.body()

                // Proceso para filtrar eventos del usuario
                eventosUsuario.clear() // Limpiar antes de agregar nuevos valores
                listaConvocados?.forEach { unConvocado ->
                    if (unConvocado.estudiante.idUsuario == elEstudiante?.idUsuario) {
                        eventosUsuario.add(unConvocado.convocatoriaEvento.evento)
                    }
                }

                // Validar si hay eventos asociados al usuario
                if (!eventosUsuario.isNullOrEmpty()) {
                    cargarEventosEnSpinner(eventosUsuario)
                    // Debug opcional
                    // Log.e("CARGAR_EVENTOS", "Eventos cargados en el spinner: ${eventosUsuario.size}")
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Usted no posee eventos asociados",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } else {
                val errorMessage = "Error desconocido"
                val url = response.raw().request().url()
                Toast.makeText(
                    requireContext(),
                    "(OR)Error con la BD: $errorMessage - $url",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            val errorMessage = e.message ?: "Error desconocido"
            Toast.makeText(
                requireContext(),
                "(OF)Error con la BD: $errorMessage",
                Toast.LENGTH_LONG
            ).show()
            Log.e("CARGAR_CONVOCADOS", "Error: $errorMessage")
        }
    }//cargarConvocadosEvento


    private fun guardarJustificacion(unaJ: Justificacion){

      //Instanciamos a Retrofit en la URL con la API a consumir -baseUrl-

        //Base64
        val gson = GsonBuilder()
            .registerTypeAdapter(ByteArray::class.java, Base64ToByteArrayAdapter())
            .create()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        val call = apiService.guardarJustificacion(token = "Bearer ${usuarioServicio.getToken()!!}", unaJ)
        var errorBody = ""

        call.enqueue(object : Callback<Justificacion> {
            @SuppressLint("SuspiciousIndentation")
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onResponse(call: Call<Justificacion>, response:
            Response<Justificacion>
            ) {
                // Inicializa la variable Reclamo
                var otraJ = response.body()
                //Debugging
                //var msjResponse = response.message() + " ||| pReclamo Fecha: ${unR?.fechaHora}"

                if (response.isSuccessful) {
                    // La solicitud fue exitosa
                    otraJ = response.body()
                    if (otraJ != null) {
                        Toast.makeText(requireContext(), "Justificacion guardada correctamente con el ID: ${otraJ.idJustificacion}.", Toast.LENGTH_LONG).show()
                        cancelar()
                    }
                } else {
                    // La solicitud no fue exitosa, muestra un mensaje de error.
                    val errorMessage = "Error desconocido"
                    Toast.makeText(requireContext(),"(OR)Error al guardar la Justificacion: $errorMessage", Toast.LENGTH_SHORT).show()
                    //Debugg
                    errorBody = response.errorBody()?.string().toString()
                    txt_debugg = "Error API:" + errorBody + "|| Status: " + response.code() + "|| Body Response:" + response.body().toString()
                    Log.e("(OR)Alta-Justif", txt_debugg)
                    val gson = GsonBuilder().setPrettyPrinting().create()
                    val error: String = gson.toJson(unaJ.archivoAdjunto).toString()
                    debugAConsola(error)
                    //Log.e("JSON Enviado", gson.toJson(unaJ))
                    //txtMsjArchivo.setText(error)
                }
            }
            override fun onFailure(call: Call<Justificacion>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(requireContext(),"(OF)Error al guardar la Justificacion: $errorMessage - $url", Toast.LENGTH_SHORT).show()
                //Debugg
                //val errorBody = response.errorBody()?.string()
                //txt_debugg = "Error Body:" + errorBody
                Log.e("(OF)Alta-Justif", "Error: $errorMessage || ArchivoAdjunto es Array: ${unaJ.archivoAdjunto is ByteArray} || Tamaño: ${unaJ.archivoAdjunto?.size.toString()} || URL: $url")
                //Log.e("(OR)Error Body", errorBody)
                val gson = GsonBuilder().setPrettyPrinting().create()
                val error: String = errorMessage
                val laJustifica: String = gson.toJson(unaJ).toString()
                debugAConsola(laJustifica)
                //Log.e("JSON Enviado", gson.toJson(unaJ))
                txtMsjArchivo.setText(error)

            }
        })
    }//guardarJustificacion

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_alta_justificacion, container, false)

        txtDetalle = view.findViewById(R.id.txt_IE_Alta_Justif_Detalle)
        btnSubirCert = view.findViewById(R.id.btn_subir_certificado)
        txtMsjArchivo = view.findViewById(R.id.txt_msj_alta_justif)

        btnCancelar = view.findViewById(R.id.btn_justificacion_cancelar)
        btnGuardar = view.findViewById(R.id.btn_justificacion_alta)
        //var usrEvento: Evento? = null

        spinnerEventosAltaJust = view?.findViewById(R.id.spinnerAltaJustifEventos)!!

        lifecycleScope.launch {
            cargarConvocadosEvento(BASE_URL)
        }


        //Boton Guardar
        btnGuardar.setOnClickListener {
            //Toast.makeText(requireContext(),"Quisiste guardar una Justificacion", Toast.LENGTH_LONG).show()

            if(txtDetalle.text.isNullOrBlank() || newEvento==null || archivoAdjunto==null){

                Toast.makeText(requireContext(), "Debe completar todos los campos", Toast.LENGTH_LONG).show()

            }else{
                //Debugging:
                //txt_debugg = "(OR-An)Error: " + errorMessage + "|| Error Body:" + errorBody
                //Log.e("JUSTIFICACION 1---", txt_debugg)

                //Creo el objeto Justificacion a guardar
                val elEstado = Estado(1, "INGRESADO", "S")
                val unaJusti =
                    Justificacion(
                        idJustificacion = null,
                        detalle = txtDetalle.text.toString(),
                        fechaHora = convertirFechaAStringTS(fechaHoy),
                        convocadoEvento = obtenerConvocado(newEvento!!, elEstudiante!!)!!,
                        estado = elEstado,
                        archivoAdjunto = archivoAdjunto
                    )
                if (unaJusti != null) {
                    guardarJustificacion(unaJusti)

                }else{
                    Toast.makeText(requireContext(), "Error inesperado al guardar la Justificacion", Toast.LENGTH_LONG).show()
                }
            }

        }//btnGuardar

        //Boton Subir Certificado
        btnSubirCert.setOnClickListener {
            val options = arrayOf("Seleccionar de la galería")
            val builder = AlertDialog.Builder(requireContext())
            builder.setTitle("Seleccionar imagen")
            builder.setItems(options) { _, which ->
                when (which) {
                    0 -> dispatchSelectPictureIntent()
                    //1 -> dispatchTakePictureIntent()
                }
            }
            builder.show()
            //Toast.makeText(requireContext(),"Quisiste subir un Certificado", Toast.LENGTH_LONG).show()
        }//btnSubirCert

        //Boton Cancelar
        btnCancelar.setOnClickListener {
            cancelar()
        }//btnCancelar


        spinnerEventosAltaJust.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parentView: AdapterView<*>, selectedItemView: View?, position: Int, id: Long) {
                // Obtén el evento seleccionado del adaptador
                newEvento = eventosUsuario?.get(position)!!
            }

            override fun onNothingSelected(parentView: AdapterView<*>) {
                // Maneja la situación en la que no se selecciona nada si es necesario
            }
        }

        return view

    }//fin onCreateView

    private fun dispatchTakePictureIntent() {
        Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
            takePictureIntent.resolveActivity(requireContext().packageManager)?.also {
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
            }
        }
    }

    private fun dispatchSelectPictureIntent() {
        Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).also { selectPictureIntent ->
            selectPictureIntent.type = "image/*"
            startActivityForResult(selectPictureIntent, REQUEST_IMAGE_PICK)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                REQUEST_IMAGE_CAPTURE -> {
                    val imageBitmap = data?.extras?.get("data") as Bitmap
                    handleImage(imageBitmap)
                }
                REQUEST_IMAGE_PICK -> {
                    val imageUri = data?.data
                    val imageBitmap = MediaStore.Images.Media.getBitmap(requireContext().contentResolver, imageUri)
                    handleImage(imageBitmap)
                }
            }
        }
    }

    private fun handleImage(imageBitmap: Bitmap) {
        val stream = ByteArrayOutputStream()
        imageBitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
        val byteArray = stream.toByteArray()

        // Guarda el array de bytes en la propiedad archivoAdjunto
        archivoAdjunto = byteArray

        Toast.makeText(requireContext(), "Imagen cargada correctamente", Toast.LENGTH_SHORT).show()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun cargarEventosEnSpinner(listaEventos: List<Evento>) {

        // Aquí deberías obtener la lista de eventos desde tu base de datos
        if(!listaConvocados.isNullOrEmpty()) {
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                listaEventos
            )
            // Especifica el diseño que se usará cuando se despliegue el Spinner
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerEventosAltaJust.adapter = adapter
        }else{
            Toast.makeText(requireContext(), "Error al cargar los eventos", Toast.LENGTH_LONG).show()
            //Debugging:
            //txt_debugg ="No existen eventos para la fecha seleccionada (seleccione HOY para ver todos)"
            //txtMsjArchivo.setText(txt_debugg)

        }
    }//cargarEventosSpinner

    @RequiresApi(Build.VERSION_CODES.O)
    private fun eventosPorFecha(fechaInicio: String, losEventos: List<Evento>): List<Evento> {
        var lista: MutableList<Evento> = mutableListOf()

        for(unEvento in losEventos){
            val fechaEvento = convertirFechaAString(unEvento.fechaHoraInicio.toLong())
            if(fechaInicio == fechaEvento || fechaInicio == obtenerFechaActual()){
                lista.add(unEvento)
            }else{
                return eventos!!
            }
        }
        return lista
    }//eventosPorFecha

    fun convertirFechaAString(timestamp: Long): String {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fecha = Date(timestamp)
        return formato.format(fecha)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun obtenerFechaActual(): String {
        val fechaActual = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return fechaActual.format(formatter)
    }//obtenerFechaActual

    private fun cancelar(){
        val i: Intent = Intent(requireContext(), HomeActivity::class.java)
        startActivity(i)
    }

    private fun obtenerConvocado(unEven: Evento, unEstu: Estudiante): ConvocadoEvento? {
        var unConvo: ConvocadoEvento? = null

        for(unConvocado in listaConvocados!!){

            if(unConvocado.convocatoriaEvento.evento.idEvento == unEven.idEvento && unEstu.idUsuario == unConvocado.estudiante.idUsuario) {
                unConvo = unConvocado
            }
        }

        return unConvo

    }//obtenerConvocado

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaAStringTS(unaFecha: LocalDateTime): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        //val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
        return unaFecha.format(formatter)
    }

    //Funcion que guarda el texto recibido en un archivo debug.txt en la carpeta files del proyecto.
    fun debugAConsola(mensaje: String) {
        try {
            val logFileName = "debug.txt"
            val logFile = File(requireContext().filesDir, logFileName)

            logFile.writeText(mensaje)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


}//fin clase