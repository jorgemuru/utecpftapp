package com.ochoschool.app.ui.reclamos

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.icu.util.Calendar
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.ochoschool.app.HomeActivity
import com.ochoschool.app.R
import com.ochoschool.app.modelos.ConvocadoEvento
import com.ochoschool.app.modelos.Estado
import com.ochoschool.app.modelos.Estudiante
import com.ochoschool.app.modelos.Evento
import com.ochoschool.app.modelos.Reclamo
import com.ochoschool.app.modelos.TipoReclamo
import com.ochoschool.app.servicios.ApiServicios
import com.ochoschool.app.servicios.UsuarioServicio
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.stream.Collectors

class AltaReclamoFragment : Fragment() {
    private var usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private var elEstudiante: Estudiante? = null
    @RequiresApi(Build.VERSION_CODES.O)
    private var fechaHoy: LocalDateTime = LocalDateTime.now()

    private lateinit var txtTitulo: TextInputEditText
    private lateinit var txtDescripcion: TextInputEditText
    private lateinit var txtIEFecha: TextInputEditText
    private lateinit var spinnerEventos: Spinner
    private lateinit var spinnerTiposReclamo: Spinner
    private lateinit var newTipoReclamo: TipoReclamo

    private lateinit var txtdebug: TextView
    private lateinit var txt_debugg: String

    private lateinit var btnCancelar: Button
    private lateinit var btnGuardar: Button
    private var eventos: List<Evento>? = null
    private var convocados: List<ConvocadoEvento>? = null
    private var tiposReclamo: List<TipoReclamo>? = null
    private val BASE_URL:String = usuarioServicio.getBaseURL()

    //----------------------Logica nueva cargar Eventos del Estudiante ------------------------

    private fun configurarSpinner(spinner: Spinner, eventos: List<Evento>) {
        if (eventos.isEmpty()) {
            Toast.makeText(requireContext(), "No existen eventos para el usuario actual.", Toast.LENGTH_LONG).show()
        } else {
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                eventos.map { it.titulo } // Cambia según la propiedad que quieras mostrar
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun cargarEventosYConvocadosEnSpinner(
        BASE_URL: String,
        spinner: Spinner
    ) {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        try {
            // Realizar las llamadas suspendidas
            val eventosCargados = apiService.obtenerEventos(token = "Bearer ${usuarioServicio.getToken()!!}").body()
            val convocadosCargados = apiService.obtenerConvocadosEvento(token = "Bearer ${usuarioServicio.getToken()!!}").body()

            if (eventosCargados != null && convocadosCargados != null) {
                // Filtrar eventos y configurar el spinner
                val eventosFiltrados = filtrarEventos(eventosCargados, convocadosCargados)
                eventos = eventosCargados
                //convocados = convocadosCargados
                configurarSpinner(spinner, eventosFiltrados)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Error al cargar datos: eventos o convocados vacíos.",
                    Toast.LENGTH_LONG
                ).show()
            }
        } catch (e: Exception) {
            // Manejo de errores
            Toast.makeText(
                requireContext(),
                "Error al conectar con el servidor: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }//cargarEventosYConvocadosEnSpinner


    @RequiresApi(Build.VERSION_CODES.O)
    fun filtrarEventos(losEven: List<Evento>, losConvo: List<ConvocadoEvento>): List<Evento> {
        val ahora = LocalDateTime.now()

        return if (usuarioServicio.getUsuario().tipo_usuario.equals("ESTUDIANTE")) {
            losConvo.stream()
                .filter { convocado -> convocado.estudiante.idUsuario == usuarioServicio.getEstudiante().idUsuario }
                .map { convocado -> convocado.convocatoriaEvento.evento }
                .filter { evento ->
                    val unaFecha = convertirFechaStringALocalDate(convertirFechaCompletaStringLegible(evento.fechaHoraInicio))
                    unaFecha < ahora
                }
                .collect(Collectors.toList())
        } else {
            losEven
        }
    }

    //---------------------------------------------------------------------------------------

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun cargarTiposReclamo(BASE_URL: String, spinnerTiposReclamo: Spinner) {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        try {
            // Realizar la llamada suspendida al API
            val response = apiService.obtenerTiposReclamo(token = "Bearer ${usuarioServicio.getToken()!!}")
            if (response.isSuccessful) {
                tiposReclamo = response.body() // Asignar la respuesta a la variable global
                Log.e("CARGAR_TIPOS_RECLAMO", "Tipos de Reclamo cargados: ${tiposReclamo?.size}")

                tiposReclamo?.let { listaTiposReclamo ->
                    // Configurar el Spinner con los datos obtenidos
                    val adapter = ArrayAdapter(
                        spinnerTiposReclamo.context,
                        android.R.layout.simple_spinner_dropdown_item,
                        listaTiposReclamo.map { it.descripcion } // Usar la propiedad descripción
                    )
                    spinnerTiposReclamo.adapter = adapter

                    spinnerTiposReclamo.onItemSelectedListener =
                        object : AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(
                                parentView: AdapterView<*>,
                                selectedItemView: View?,
                                position: Int,
                                id: Long
                            ) {
                                newTipoReclamo = listaTiposReclamo[position]
                            }

                            override fun onNothingSelected(parentView: AdapterView<*>) {
                                // No se seleccionó nada
                            }
                        }
                } ?: run {
                    Log.e("CARGAR_TIPOS_RECLAMO", "La lista de tipos de reclamo está vacía.")
                    Toast.makeText(
                        spinnerTiposReclamo.context,
                        "Error: No se cargaron tipos de reclamo",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } else {
                Log.e("CARGAR_TIPOS_RECLAMO", "Error al cargar: ${response.message()}")
                Toast.makeText(
                    spinnerTiposReclamo.context,
                    "Error al cargar los tipos de reclamo.",
                    Toast.LENGTH_LONG
                ).show()
            }
        } catch (e: Exception) {
            Log.e("CARGAR_TIPOS_RECLAMO", "Error: ${e.message}")
            Toast.makeText(
                spinnerTiposReclamo.context,
                "Error al conectar con el servidor: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }//cargarTiposReclamo + Spinners


    private fun guardarReclamo(unR: Reclamo){
        //Instanciamos a Retrofit en la URL con la API a consumir -baseUrl-
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)
        val call = apiService.guardarReclamo(token = "Bearer ${usuarioServicio.getToken()!!}", unR)

        call.enqueue(object : Callback<Reclamo> {
            @SuppressLint("SuspiciousIndentation")
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onResponse(call: Call<Reclamo>, response:
            Response<Reclamo>
            ) {
                // Inicializa la variable Reclamo
                var otroR = response.body()
                //Debugging
                //var msjResponse = response.message() + " ||| pReclamo Fecha: ${unR?.fechaHora}"

                    if (response.isSuccessful) {
                        // La solicitud fue exitosa
                        otroR = response.body()
                    if (otroR != null) {
                        Toast.makeText(requireContext(), "Reclamo guardado correctamente con el ID: ${otroR.idReclamo}.", Toast.LENGTH_LONG).show()
                        cancelar()
                    }
                } else {
                    // La solicitud no fue exitosa, muestra un mensaje de error.
                    val errorMessage = "Error desconocido"
                    Toast.makeText(requireContext(),"(OR)Error al guardar el reclamo: $errorMessage", Toast.LENGTH_SHORT).show()
                        //Debugg
                        val errorBody = response.errorBody()?.string()
                        //txt_debugg = "(OR-An)Error: " + errorMessage + "|| Error Body:" + errorBody
                        //Log.e("OR-GuardarReclamo", errorBody.toString())
                }
            }
            override fun onFailure(call: Call<Reclamo>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(requireContext(),"(OF)Error al guardar el reclamo: $errorMessage - $url", Toast.LENGTH_SHORT).show()
            }
        })
    }//guardarReclamo

    @SuppressLint("MissingInflatedId")
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_alta_reclamo, container, false)
        var unEvento: Evento? = null

        btnCancelar = view.findViewById(R.id.btn_cancelar)
        btnGuardar = view.findViewById(R.id.btn_alta_reclamo)

        txtTitulo = view.findViewById(R.id.txt_IE_Titulo)
        txtDescripcion = view.findViewById(R.id.txt_IE_Descripcion)
        //txtIEFecha = view.findViewById(R.id.txt_IE_Fecha)
        //txtIEFecha.setText(obtenerFechaActual())

        //Caja de texto para Debug
        txtdebug = view.findViewById(R.id.txtDebug)

        spinnerEventos = view.findViewById(R.id.spinnerEventos)
        spinnerTiposReclamo = view.findViewById(R.id.spinner_Tipo_Reclamo)

        elEstudiante = usuarioServicio.getEstudiante()
        //cargarEventos(BASE_URL)

        lifecycleScope.launch {
            cargarEventosYConvocadosEnSpinner(BASE_URL, spinnerEventos)
            cargarTiposReclamo(BASE_URL, spinnerTiposReclamo)
        }

        // Configuro el OnClickListener para mostrar el DatePickerDialog
/*        txtIEFecha.setOnClickListener {
            mostrarDatePicker()
        }//Datepicker*/

        //Boton Cancelar
        btnCancelar.setOnClickListener {
            cancelar()
        }//btnCancelar

        spinnerEventos.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parentView: AdapterView<*>, selectedItemView: View?, position: Int, id: Long) {
                // Obtén el evento seleccionado del adaptador
                unEvento = eventos?.get(position)!!
            }

            override fun onNothingSelected(parentView: AdapterView<*>) {
                // Maneja la situación en la que no se selecciona nada si es necesario
            }
        }

        //Boton Guardar Reclamo
        btnGuardar.setOnClickListener {
        if(txtTitulo.text.isNullOrBlank()||txtDescripcion.text.isNullOrBlank()||unEvento==null) {
            Toast.makeText(requireContext(), "Debe completar todos los campos", Toast.LENGTH_LONG).show()
        }else{
            //Creo el objeto Reclamo a guardar
            val elEstado = Estado(1, "INGRESADO", "S")
            val elReclamo =
                    Reclamo(
                        idReclamo = null,
                        titulo = txtTitulo.text.toString(),
                        descripcion = txtDescripcion.text.toString(),
                        fechaHora = convertirFechaAStringTS(fechaHoy),
                        evento = unEvento!!,
                        estudiante = elEstudiante!!,
                        estado = elEstado,
                        tipoReclamo = newTipoReclamo
                    )
            if (elReclamo != null) {
                guardarReclamo(elReclamo)

            }else{
                Toast.makeText(requireContext(), "Error al crear el reclamo", Toast.LENGTH_LONG).show()
            }
        }
        }//btnGuardar

        //Retorno el view con todos sus elementos
        return view

    }//onCreateView

    @RequiresApi(Build.VERSION_CODES.O)
    private fun mostrarDatePicker() {
        val calendar = Calendar.getInstance()

        // Obtiene la fecha actual
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // Crea y muestra el DatePickerDialog
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            DatePickerDialog.OnDateSetListener { _: DatePicker?, year: Int, monthOfYear: Int, dayOfMonth: Int ->
                // Actualiza el TextInputEditText con la fecha seleccionada
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, monthOfYear, dayOfMonth)

                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val formattedDate = dateFormat.format(selectedDate.time)
                txtIEFecha.setText(formattedDate)

                var unaLis: List<Evento> = eventosPorFecha(formattedDate, eventos!!)

                //Debug
                //val errorBody = response.errorBody()?.string()
                //txt_debugg = "(AR)Error: " + errorMessage + "|| Error Body:" + errorBody
                txt_debugg ="Eventos por Fecha: ${unaLis!!.size}"//, fecha evento 0 -original: $fechaUno, -convertida: $fechaDos, fecha datepicker: $formattedDate"
                Log.e("AltaR-PickFecha", txt_debugg)

                //Toast.makeText(requireContext(), "Eventos: ${eventos!!.size}, fecha evento 0: ${convertirStringAFecha(eventos!![0].fechaHoraInicio)}", Toast.LENGTH_LONG).show()
                // txtdebug.setText(txt_debugg)

                //Filtro los eventos del spinner
                cargarEventosEnSpinner(unaLis)

            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }//mostrarDatePicker

    @RequiresApi(Build.VERSION_CODES.O)
    private fun cargarEventosEnSpinner(listaEventos: List<Evento>) {

        // Aquí deberías obtener la lista de eventos desde tu base de datos
        if(!eventos.isNullOrEmpty()) {
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                listaEventos
            )
            // Especifica el diseño que se usará cuando se despliegue el Spinner
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerEventos.adapter = adapter
        }else{
            Toast.makeText(requireContext(), "No existen eventos para la fecha seleccionada (seleccione HOY para ver todos)", Toast.LENGTH_LONG).show()
            //Debugging:
            txt_debugg ="No existen eventos para la fecha seleccionada (seleccione HOY para ver todos)"
            txtdebug.setText(txt_debugg)

        }
    }//cargarEventosSpinner



    @RequiresApi(Build.VERSION_CODES.O)
    private fun obtenerFechaActual(): String {
        val fechaActual = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return fechaActual.format(formatter)
    }//obtenerFechaActual

    @RequiresApi(Build.VERSION_CODES.O)
    private fun eventosPorFecha(fechaInicio: String, losEventos: List<Evento>): List<Evento> {
        val lista: MutableList<Evento> = mutableListOf()
        var fechaUno: String
        var fechaDos: String

        for(unEvento in losEventos){
            //val fechaEvento = convertirFechaAString(unEvento.fechaHoraInicio.toLong())
            val fechaEvento = soloFechaString(unEvento.fechaHoraInicio)

            //Debug
            txt_debugg ="Fecha Evento: ${unEvento.fechaHoraInicio} || Fecha cortada: $fechaEvento"//, fecha evento 0 -original: $fechaUno, -convertida: $fechaDos, fecha datepicker: $formattedDate"
            Log.e("CARGA_EVENTOS", txt_debugg)

            if(fechaInicio == fechaEvento || fechaInicio == obtenerFechaActual()){
                lista.add(unEvento)
            }
        }
        return lista
    }//eventosPorFecha

    private fun cancelar(){
        val i: Intent = Intent(requireContext(), HomeActivity::class.java)
        startActivity(i)
    }


    //Manejo de fechas --------------------------------------------
    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirStringAFecha(fechaString: String): LocalDateTime? {
        val formato = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        try {
            return LocalDateTime.parse(fechaString, formato)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaAStringTS(unaFecha: LocalDateTime): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        //val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return unaFecha.format(formatter)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaStringALocalDate(fechaString: String): LocalDateTime {
        //val fechaCortada = fechaString.substring(0, 16)
        return LocalDateTime.parse(fechaString, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))
        //return LocalDateTime.parse(fechaString, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))
    }
    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaLocalDateTimeAString(fechaLocalDateTime: LocalDateTime): String {
        return fechaLocalDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    }

    fun convertirFechaAString(timestamp: Long): String {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fecha = Date(timestamp)
        return formato.format(fecha)
    }

    fun soloFechaString(fechaString: String): String {
        val fechaCortada = fechaString.substring(0, 10)
        return fechaCortada
    }


    //---------------------------Manejo de fechas nuevo ----------------------------------------
    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaStringLegible(unaFecha:String) : String{
        val zonedDateTime = convertirStringAZonedDateTime(unaFecha)

        if (zonedDateTime != null) {
            // Formatear la fecha a "yyyy-MM-dd"
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            return zonedDateTime.format(formatter)
        }else{
            return "0000-00-00"
        }

    }//fin convertirFechaStringLegible()

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirHoraStringLegible(unaFecha: String): String {
        val zonedDateTime = convertirStringAZonedDateTime(unaFecha)

        return if (zonedDateTime != null) {
            // Formatear la hora a "HH:mm:ss"
            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            zonedDateTime.format(formatter)
        } else {
            "00:00" // Valor predeterminado si la conversión falla
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaCompletaStringLegible(unaFecha: String): String {
        val zonedDateTime = convertirStringAZonedDateTime(unaFecha)

        return if (zonedDateTime != null) {
            // Formatear la fecha y hora al formato "yyyy-MM-dd'T'HH:mm:ss"
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
            zonedDateTime.format(formatter)
        } else {
            "0000-00-00T00:00:00" // Valor predeterminado si la conversión falla
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun convertirStringAZonedDateTime(fechaString: String): ZonedDateTime? {
        val epochMilli = fechaString.toLongOrNull()

        if (epochMilli != null) {
            return ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault())
        } else {
            return ZonedDateTime.parse(fechaString)
        }

    }
    //----------------------------FIN manejo nuevo de fechas --------------------------------

}//fin clase

