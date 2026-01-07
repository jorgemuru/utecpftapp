package com.ochoschool.app

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.icu.util.Calendar
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ochoschool.app.modelos.Analista
import com.ochoschool.app.modelos.Area
import com.ochoschool.app.modelos.Departamento
import com.ochoschool.app.modelos.Estudiante
import com.ochoschool.app.modelos.Itr
import com.ochoschool.app.modelos.Localidad
import com.ochoschool.app.modelos.Rol
import com.ochoschool.app.modelos.Token
import com.ochoschool.app.modelos.Tutor
import com.ochoschool.app.modelos.Usuario
import com.ochoschool.app.servicios.ApiServicios
import com.ochoschool.app.servicios.UsuarioServicio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.regex.Pattern

class MainActivity : AppCompatActivity() {
    private var usuarios: List<Usuario>? = null
    var usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private var BASE_URL = usuarioServicio.getBaseURL()
    private var itrs: List<Itr>? = null
    private var deptos: List<Departamento>? = null
    private var localidades: List<Localidad>? = null
    private var areas: List<Area>? = null
    private var roles: List<Rol>? = null
    private var hayConexion: Boolean = false
    private lateinit var txt_debugg: String

    private lateinit var txtFecNac: TextInputEditText
    private lateinit var txtPrimerNombre: TextInputEditText
    private lateinit var txtAnioIngreso: TextInputEditText
    private lateinit var spinnerItrs: Spinner
    private lateinit var newItr: Itr
    private lateinit var spinnerDeptos: Spinner
    private lateinit var newDepto: Departamento
    private lateinit var spinnerLocalidades: Spinner
    private lateinit var newLocalidad: Localidad
    private lateinit var spinnerTipoUsr: Spinner
    private lateinit var tipoUsuario: String
    private lateinit var spinnerArea: Spinner
    private lateinit var newArea: Area
    private lateinit var spinnerRoles: Spinner
    private lateinit var newRol: Rol

    private suspend fun verificarConexion(baseUrl: String): Boolean {
        return try {
            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            val apiService = retrofit.create(ApiServicios::class.java)
            val response = apiService.hayConexion() // Llamada suspendida
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("VER-CONN", "Error al verificar conexión: ${e.message}")
            false
        }
    }//verificarConexion

    private suspend fun cargarTipoUsuarioSesion(elUsu: Usuario): Boolean {
        var cargado : Boolean = false

        usuarioServicio.setUsuario(elUsu)

        when (elUsu.tipo_usuario) {
            "ANALISTA" -> {
                cargarAnalista(elUsu)
                cargado = true
            }
            "ESTUDIANTE" -> {
                cargarEstudiante(elUsu)
                cargado = true
            }
            "TUTOR" -> {
                cargarTutor(elUsu)
                cargado = true
            }
            else -> {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Error al cargar el usuario", Toast.LENGTH_SHORT).show()
                }
            }
        }

        return cargado

    }//cargarUsuarioSesion

    private suspend fun cargarAnalista(unUsu: Usuario): Analista? {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        return try {
            // Llamada suspendida
            val unAnalista = apiService.obtenerAnalistaPorId(
                token = "Bearer ${usuarioServicio.getToken()!!}",
                idUsuario = unUsu.idUsuario!!
            )
            // Guardar en el servicio de usuario si es exitoso
            usuarioServicio.setAnalista(unAnalista)
            unAnalista
        } catch (e: Exception) {
            // Manejo de errores
            Log.e("CARGAR_ANALISTA", "Error al cargar el analista: ${e.message}")
            null
        }
    }//cargarAnalista

    private suspend fun cargarEstudiante(unUsu: Usuario): Estudiante? {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        return try {
            // Llamada suspendida
            val unEstudiante = apiService.obtenerEstudiantePorId(
                token = "Bearer ${usuarioServicio.getToken()!!}",
                unUsu.idUsuario!!
            )
            // Guardar en el servicio de usuario si es exitoso
            usuarioServicio.setEstudiante(unEstudiante)
            unEstudiante
        } catch (e: Exception) {
            // Manejo de errores
            Log.e("CARGAR_ESTUDIANTE", "Error al cargar el estudiante: ${e.message}")
            null
        }

    }//cargarEstudiante

    private suspend fun cargarTutor(unUsu: Usuario): Tutor? {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        return try {
            // Llamada suspendida
            val unTutor = apiService.obtenerTutorPorId(
                token = "Bearer ${usuarioServicio.getToken()!!}",
                unUsu.idUsuario!!
            )
            // Guardar en el servicio de usuario si es exitoso
            usuarioServicio.setTutor(unTutor)
            unTutor
        } catch (e: Exception) {
            // Manejo de errores
            Log.e("CARGAR_TUTOR", "Error al cargar el tutor: ${e.message}")
            null
        }
    }//cargarTutor

    //Carga de listas auxiliares
    private fun cargarItrs(BASE_URL: String){
        //Instanciamos a Retrofit en la URL con la API a consumir -baseUrl-
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)
        val call = apiService.obtenerItrs()

        call.enqueue(object : Callback<List<Itr>> {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onResponse(call: Call<List<Itr>>, response:
            Response<List<Itr>>
            ) {
                if (response.isSuccessful) {
                    // La solicitud fue exitosa
                    itrs = response.body()

                    //Cargo el spinner ITRs de "Registrarse"
                    if (!itrs.isNullOrEmpty()) {
                        val adapter = ArrayAdapter(
                            this@MainActivity,
                            android.R.layout.simple_spinner_dropdown_item,
                            itrs!!
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerItrs.adapter = adapter

                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "La lista de ITRs esta vacia (${itrs?.size})",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    spinnerItrs.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(
                            parentView: AdapterView<*>,
                            selectedItemView: View?,
                            position: Int,
                            id: Long
                        ) {
                            newItr = itrs?.get(position)!!
                        }

                        override fun onNothingSelected(parentView: AdapterView<*>) {
                        }
                    }

                    // Debbuging
                    //Toast.makeText(requireContext(), "Acceso correcto a la BD (${eventos?.size.toString()})", Toast.LENGTH_SHORT).show()
                } else {
                    // La solicitud no fue exitosa, muestra un mensaje de error.
                    val errorMessage = "Error desconocido"
                    val url = call.request().url()
                    Toast.makeText(this@MainActivity,"(OR)Error(${itrs?.size}): $errorMessage", Toast.LENGTH_SHORT).show()
                    //Debugging:
                    //txt_debugg ="Error(OR)= #(${itrs?.size})//Mensaje: $errorMessage "
                    //txtPrimerNombre.setText(txt_debugg)
                }
            }
            override fun onFailure(call: Call<List<Itr>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(this@MainActivity,"(OF)Error: $errorMessage", Toast.LENGTH_LONG).show()
                //Debugging:
                //txt_debugg ="Error en (OF) = Lista: ${eventos} //// Mensaje error: $errorMessage "
                //txtPrimerNombre.setText(txt_debugg)
            }
        })
    }//cargarItrs

    private fun cargarDeptos(BASE_URL: String){
        //Instanciamos a Retrofit en la URL con la API a consumir -baseUrl-
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)
        val call = apiService.obtenerDeptos()

        call.enqueue(object : Callback<List<Departamento>>{
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onResponse(call: Call<List<Departamento>>, response:
            Response<List<Departamento>>
            ) {
                if (response.isSuccessful) {
                    // La solicitud fue exitosa
                    deptos = response.body()

                    //Cargo el spinner ITRs de "Registrarse"
                    if (!deptos.isNullOrEmpty()) {
                        val adapter = ArrayAdapter(
                            this@MainActivity,
                            android.R.layout.simple_spinner_dropdown_item,
                            deptos!!
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerDeptos.adapter = adapter

                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "La lista de Departamentos esta vacia (${deptos?.size})",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    spinnerDeptos.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(
                            parentView: AdapterView<*>,
                            selectedItemView: View?,
                            position: Int,
                            id: Long
                        ) {
                            newDepto = parentView.getItemAtPosition(position) as Departamento
                            //Cargo el spinner de Localidades al cambiar de Departamento
                            cargarLocalidades(BASE_URL, newDepto)
                        }

                        override fun onNothingSelected(parentView: AdapterView<*>) {
                        }
                    }

                    // Debbuging
                    //Toast.makeText(requireContext(), "Acceso correcto a la BD (${eventos?.size.toString()})", Toast.LENGTH_SHORT).show()
                } else {
                    // La solicitud no fue exitosa, muestra un mensaje de error.
                    val errorMessage = "Error desconocido"
                    val url = call.request().url()
                    Toast.makeText(this@MainActivity,"(OR)Error(${deptos?.size}): $errorMessage", Toast.LENGTH_SHORT).show()
                    //Debugging:
                    //txt_debugg ="Error(OR)= #(${deptos?.size})//Mensaje: $errorMessage "
                    //txtPrimerNombre.setText(txt_debugg)
                }
            }
            override fun onFailure(call: Call<List<Departamento>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(this@MainActivity,"(OF)Error: $errorMessage", Toast.LENGTH_LONG).show()
                //Debugging:
                //txt_debugg ="Error(OR)= #(${deptos?.size})//Mensaje: $errorMessage "
                //txtPrimerNombre.setText(txt_debugg)
            }
        })
    }//cargarDeptos

    private fun cargarLocalidades(BASE_URL: String, depto: Departamento){
        //Instanciamos a Retrofit en la URL con la API a consumir -baseUrl-
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)
        val call = apiService.obtenerLocalidades()

        call.enqueue(object : Callback<List<Localidad>>{
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onResponse(call: Call<List<Localidad>>, response:
            Response<List<Localidad>>
            ) {
                if (response.isSuccessful) {
                    // La solicitud fue exitosa
                    localidades = response.body()

                    //Cargo el spinner Localidades de "Registrarse"
                    if (!localidades.isNullOrEmpty()) {

                        val unasLocas: MutableList<Localidad> = localidades!!.filter { it.departamento.nombre == depto.nombre }.toMutableList()

                        val adapter = ArrayAdapter(
                            this@MainActivity,
                            android.R.layout.simple_spinner_dropdown_item,
                            unasLocas!!
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerLocalidades.adapter = adapter

                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "La lista de Localidades esta vacia (${localidades?.size})",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    spinnerLocalidades.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(
                            parentView: AdapterView<*>,
                            selectedItemView: View?,
                            position: Int,
                            id: Long
                        ) {
                            newLocalidad = parentView.getItemAtPosition(position) as Localidad
                        }

                        override fun onNothingSelected(parentView: AdapterView<*>) {
                        }
                    }

                    // Debbuging
                    //Toast.makeText(requireContext(), "Acceso correcto a la BD (${eventos?.size.toString()})", Toast.LENGTH_SHORT).show()
                } else {
                    // La solicitud no fue exitosa, muestra un mensaje de error.
                    val errorMessage = "Error desconocido"
                    val url = call.request().url()
                    Toast.makeText(this@MainActivity,"(OR)Error(${localidades?.size}): $errorMessage", Toast.LENGTH_SHORT).show()
                    //Debugging:
                    //txt_debugg ="Error(OR)= #(${deptos?.size})//Mensaje: $errorMessage "
                    //txtPrimerNombre.setText(txt_debugg)
                }
            }
            override fun onFailure(call: Call<List<Localidad>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(this@MainActivity,"(OF)Error: $errorMessage", Toast.LENGTH_LONG).show()
                //Debugging:
                //txt_debugg ="Error(OR)= #(${deptos?.size})//Mensaje: $errorMessage "
                //txtPrimerNombre.setText(txt_debugg)
            }
        })
    }//cargarLocalidades

    private fun cargarAreas(BASE_URL: String){
        //Instanciamos a Retrofit en la URL con la API a consumir -baseUrl-
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)
        val call = apiService.obtenerAreas()

        call.enqueue(object : Callback<List<Area>> {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onResponse(call: Call<List<Area>>, response:
            Response<List<Area>>
            ) {
                if (response.isSuccessful) {
                    // La solicitud fue exitosa
                    areas = response.body()

                    // Debbuging
                    //Toast.makeText(requireContext(), "Acceso correcto a la BD (${eventos?.size.toString()})", Toast.LENGTH_SHORT).show()

                    if(!areas.isNullOrEmpty()) {
                        val adapter = ArrayAdapter(
                            this@MainActivity,
                            android.R.layout.simple_spinner_dropdown_item,
                            areas!!
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerArea.adapter = adapter

                    }else{
                        //Toast.makeText(this@MainActivity, "Error al cargar las areas ${areas}", Toast.LENGTH_LONG).show()
                    }

                    spinnerArea.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(parentView: AdapterView<*>, selectedItemView: View?, position: Int, id: Long) {
                            newArea = areas?.get(position)!!
                        }
                        override fun onNothingSelected(parentView: AdapterView<*>) {
                        }
                    }

                } else {
                    // La solicitud no fue exitosa, muestra un mensaje de error.
                    val errorMessage = "Error desconocido"
                    val url = call.request().url()
                    Toast.makeText(this@MainActivity,"(OR05)Error con la BD: $errorMessage - $url", Toast.LENGTH_SHORT).show()
                    //Debugging:
                    //txt_debugg ="Error en (OR) = Lista: ${eventos} //// Mensaje error: $errorMessage "
                    //txtdebug.setText(txt_debugg)
                }
            }
            override fun onFailure(call: Call<List<Area>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(this@MainActivity,"(OF)Error con la BD: $errorMessage", Toast.LENGTH_LONG).show()
                //Debugging:
                //txt_debugg ="Error en (OF) = Lista: ${eventos} //// Mensaje error: $errorMessage "
                //txtdebug.setText(txt_debugg)
            }
        })
    }//cargarAreas

    private fun cargarRoles(BASE_URL: String){
        //Instanciamos a Retrofit en la URL con la API a consumir -baseUrl-
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)
        val call = apiService.obtenerRoles()

        call.enqueue(object : Callback<List<Rol>> {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onResponse(call: Call<List<Rol>>, response:
            Response<List<Rol>>
            ) {
                if (response.isSuccessful) {
                    // La solicitud fue exitosa
                    roles = response.body()

                    // Debbuging
                    //Toast.makeText(requireContext(), "Acceso correcto a la BD (${eventos?.size.toString()})", Toast.LENGTH_SHORT).show()

                    if(!roles.isNullOrEmpty()) {
                        val adapter = ArrayAdapter(
                            this@MainActivity,
                            android.R.layout.simple_spinner_dropdown_item,
                            roles!!
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerRoles.adapter = adapter

                    }else{
                        //Toast.makeText(this@MainActivity, "Error al cargar los roles ${roles}", Toast.LENGTH_LONG).show()
                    }

                    spinnerRoles.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(parentView: AdapterView<*>, selectedItemView: View?, position: Int, id: Long) {
                            newRol = roles?.get(position)!!
                        }
                        override fun onNothingSelected(parentView: AdapterView<*>) {
                        }
                    }

                } else {
                    // La solicitud no fue exitosa, muestra un mensaje de error.
                    val errorMessage = "Error desconocido"
                    val url = call.request().url()
                    Toast.makeText(this@MainActivity,"(OR00)Error con la BD: $errorMessage - $url", Toast.LENGTH_SHORT).show()
                    //Debugging:
                    //txt_debugg ="Error en (OR) = Lista: ${eventos} //// Mensaje error: $errorMessage "
                    //txtdebug.setText(txt_debugg)
                }
            }
            override fun onFailure(call: Call<List<Rol>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(this@MainActivity,"(OF)Error con la BD: $errorMessage", Toast.LENGTH_LONG).show()
                //Debugging:
                //txt_debugg ="Error en (OF) = Lista: ${eventos} //// Mensaje error: $errorMessage "
                //txtdebug.setText(txt_debugg)
            }
        })
    }//cargarRoles

    //Registro de Usuarios
    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun registrarUsuario(unUsuario: Usuario, tipoUsr: String) {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        try {
            when (tipoUsr) {
                "ANALISTA" -> {
                    val unAnalista = unUsuario as Analista
                    val otroAnalista = apiService.registrarAnalista(unAnalista)
                    Toast.makeText(
                        this@MainActivity,
                        "Analista registrado correctamente con el ID: ${otroAnalista.idUsuario}.",
                        Toast.LENGTH_LONG
                    ).show()
                    cancelar()
                }

                "ESTUDIANTE" -> {
                    val unEstudiante = unUsuario as Estudiante
                    val otroEstudiante = apiService.registrarEstudiante(unEstudiante)
                    Toast.makeText(
                        this@MainActivity,
                        "Estudiante registrado correctamente con el ID: ${otroEstudiante.idUsuario}.",
                        Toast.LENGTH_LONG
                    ).show()
                    cancelar()
                }

                "DOCENTE" -> {
                    val unTutor = unUsuario as Tutor
                    val otroTutor = apiService.registrarTutor(unTutor)
                    Toast.makeText(
                        this@MainActivity,
                        "Docente registrado correctamente con el ID: ${otroTutor.idUsuario}.",
                        Toast.LENGTH_LONG
                    ).show()
                    cancelar()
                }

                else -> {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "Tipo de usuario no reconocido", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    this@MainActivity,
                    "Error al registrar el usuario: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
            Log.e("REG_USR", "Error al registrar el usuario: ${e.message}")
        }
    }

    //Este control lo hace la API en el backend
    private fun validarLDAP(unUser: Usuario, callback: (Boolean) -> Unit){
        var validado = false

        //Debugg *************************************************
        txt_debugg = "Usuario traido: ${unUser.usuario} "
        Log.e("VALIDAR_LDAP01", txt_debugg)

        //Instanciamos a Retrofit en la URL con la API a consumir -baseUrl-
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)
        val call = apiService.validarUsuarioLDAP(unUser)

        call.enqueue(object : Callback<Usuario> {

            @RequiresApi(Build.VERSION_CODES.O)
            override fun onResponse(call: Call<Usuario>, response:
            Response<Usuario>
            ) {
                if (response.isSuccessful) {
                    //validado = true
                    callback(true)

                    //Debug
/*                    val statusCode = response.code()
                    Log.e("VALIDAR_LDAP-OK", "Status Code: $statusCode")*/

                } else {
                    // La solicitud no fue exitosa, muestra un mensaje de error.
                    val errorMessage = "Error desconocido"
                    Toast.makeText(this@MainActivity,"(OR)Error al validar el Usuario: $errorMessage", Toast.LENGTH_SHORT).show()
                    //Toast.makeText(this@MainActivity,"(OR-An)Error: Fecha Nac: ${unUsuario.fecha_nacimiento}", Toast.LENGTH_SHORT).show()

                    //Debugg
/*                    val requestInfo = call.request().toString()
                    val errorBody = response.errorBody()?.string()
                    val statusCode = response.code()
                    val headers = response.headers()
                    txt_debugg = "(OR) Error Body:" + errorBody + " || StatusCode: " + statusCode + " || Headers: " + headers
                    Log.e("VALIDAR_LDAP02", txt_debugg)
                    Log.e("VALIDAR_LDAP0201","Usuario: ${unUser.usuario}, Clave: ${unUser.clave}")
                    Log.e("VALIDAR_LDAP0201", "Request info: $requestInfo")*/

                    callback(false)

                }
            }
            override fun onFailure(call: Call<Usuario>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(this@MainActivity,"(OF)Error al validar el Usuario: $errorMessage - $url", Toast.LENGTH_SHORT).show()
                //Debugg
                txt_debugg = "(OF)Error al validar usuario: " + t.message
                Log.e("VALIDAR_LDAP03", txt_debugg)

                callback(false)

            }
        })
    }//validarLDAP
    suspend fun obtenerUsuario(nomUsu: String): Usuario? {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        return try {
            val response = apiService.obtenerUsuarioPorUsuarioSuspend(nomUsu)
            if (response.isSuccessful) {
                response.body()
            } else {
                Log.e("OBT-USR-TRY", "Error: ${response.code()} || URL: ${response.raw().request().url()}")
                null
            }
        } catch (e: Exception) {
            Log.e("OBT-USR-CATCH", "Usuario: $nomUsu || Error: ${e.message}")
            null
        }
    }//obtenerUsuario

    private suspend fun validarUsuario(pUser: Usuario): Token? {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        return try {
            val response = apiService.validarUsuario(pUser)
            if (response.isSuccessful) {
                response.body() // Devuelve el objeto Token
            } else {
                if(response.code() == 401 ){
                    Token("Error")
                }else{
                    val errorBody = response.errorBody()?.string()
                    Log.e("VALIDAR_USUARIO", "Error: ${response.code()} || ErrorBody: $errorBody || UsrRec: ${pUser.usuario}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e("VALIDAR_USUARIO", "Error al realizar la llamada: ${e.message}")
            null
        }
    }//validarUsuario

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("ResourceType", "MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnGoHome: Button = findViewById(R.id.btnLogin)
        val btnRegistrarse: Button = findViewById(R.id.btn_registrarse)
        val btnRecuperar: Button = findViewById(R.id.btn_recuperar_acceso)

        val txtUsuario = findViewById<EditText>(R.id.editTextUsuario)
        val txtPassword = findViewById<EditText>(R.id.editTextPass)
        var txtMensajes = findViewById<TextView>(R.id.reportTextView)

        //usuarioServicio = UsuarioServicio.getUsuarioServicio()
        //cargarUsuarios(BASE_URL)

        lifecycleScope.launch {
            if(verificarConexion(BASE_URL)){
                hayConexion = true
            } else{
                txtMensajes.text = "Sin conexion con la Base de Datos"
            }
        }

        //Evento clic del boton "Ingresar"
        btnGoHome.setOnClickListener {
            val user = txtUsuario.text.toString().trim()
            val pass = txtPassword.text.toString().trim()

            // Inicializa las variables críticas al inicio del flujo
            var elToken: Token? = null
            var userAux: Usuario? = null

            // Verifica que el usuario y contraseña no estén vacíos
            if (user.isNotEmpty() && pass.isNotEmpty()) { // IF01
                if (hayConexion) { // IF02
                    lifecycleScope.launch {
                        try {
                            // Reinicia variables al inicio del intento
                            elToken = null
                            userAux = null

                            // Obtén el usuario
                            userAux = obtenerUsuario(user)

                            if (userAux != null) { // IF03
                                if (userAux!!.activo == 'S') { // IF04
                                    // Valida el usuario
                                    elToken = validarUsuario(userAux!!)

                                    // Verifica credenciales
                                    if (elToken?.valor == "Error" || userAux?.clave != pass) { // IF05
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Credenciales incorrectas",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    } else {
                                        // Flujo para usuario válido
                                        usuarioServicio.setUsuario(userAux!!)
                                        //elToken!!.valor = "Bearer ${elToken!!.valor}"
                                        usuarioServicio.setToken(elToken!!.valor)

                                        cargarTipoUsuarioSesion(userAux!!)

                                        // Debug
                                        Log.e("LOGIN", "Usr-Aux: ${userAux!!.usuario}")
                                        Log.e("LOGIN-TOKEN", "TOKEN: ${elToken!!.valor}")

                                        val intent = Intent(this@MainActivity, HomeActivity::class.java)
                                        startActivity(intent)
                                    }
                                } else {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Usuario no habilitado. Contacte al Administrador",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    txtMensajes.text = "Usuario no habilitado, contacte al Administrador"
                                }
                            } else {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Usuario no encontrado",
                                    Toast.LENGTH_LONG
                                ).show()
                                txtMensajes.text = "Usuario no encontrado, verifique el nombre"
                            }
                        } catch (e: Exception) {
                            // Manejo de errores con log y mensaje claro
                            Toast.makeText(
                                this@MainActivity,
                                "Error al procesar la solicitud: ${e.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                            Log.e("LOGIN_ERROR", "Error: ${e.message} || Token: ${elToken?.valor}")
                            Log.e("LOGIN_ERROR", "Usuario: ${userAux?.usuario}")
                        }
                    }
                } else {
                    txtMensajes.text = "Sin conexión con la Base de Datos"
                }
            } else {
                txtMensajes.text = "Debe especificar Usuario y Contraseña"
            }
        }//btnGoHomeSetListener


        //Desde aca uso applicationContext.........................................................
        btnRegistrarse.setOnClickListener {
            if (hayConexion) {
                val builder = AlertDialog.Builder(this@MainActivity)
                builder.setTitle("Registrarme")
                builder.setCancelable(false)

                val scrollView = ScrollView(this@MainActivity)
                val dialogLayout = LayoutInflater.from(this@MainActivity)
                    .inflate(R.layout.dialogo_registrarse, null)
                scrollView.addView(dialogLayout)

                builder.setView(scrollView)

                // Configuración de los campos del diálogo
                val textInputLayoutNombre: TextInputLayout = dialogLayout.findViewById(R.id.txt_Registrarse_Nom1)
                val txtPrimerNombre = textInputLayoutNombre.findViewById<TextInputEditText>(R.id.txtIE_Registrarse_Nom1)

                val textInputLayoutApellido: TextInputLayout = dialogLayout.findViewById(R.id.txt_Registrarse_Ape1)
                val txtPrimerApellido = textInputLayoutApellido.findViewById<TextInputEditText>(R.id.txtIE_Registrarse_Ape1)

                val textInputLayoutCedula: TextInputLayout = dialogLayout.findViewById(R.id.txt_Registrarse_Cedula)
                val txtCedula = textInputLayoutCedula.findViewById<TextInputEditText>(R.id.txtIE_Registrarse_Cedula)

                val textInputLayoutFecNac: TextInputLayout = dialogLayout.findViewById(R.id.txt_Registrarse_FechaNac)
                txtFecNac = textInputLayoutFecNac.findViewById(R.id.txtIE_Registrarse_FecNac)

                val textInputLayoutEmailPer: TextInputLayout = dialogLayout.findViewById(R.id.txt_Registrarse_EmailP)
                val txtEmailPer = textInputLayoutEmailPer.findViewById<TextInputEditText>(R.id.txtIE_Registrarse_EmailP)

                val textInputLayoutTelefono: TextInputLayout = dialogLayout.findViewById(R.id.txt_Registrarse_Tel)
                val txtTelefono = textInputLayoutTelefono.findViewById<TextInputEditText>(R.id.txtIE_Registrarse_Tel)

                val textInputLayoutEmailIns: TextInputLayout = dialogLayout.findViewById(R.id.txt_Registrarse_EmailIns)
                val txtEmailIns = textInputLayoutEmailIns.findViewById<TextInputEditText>(R.id.txtIE_Registrarse_EmailIns)

                val textInputLayoutContra: TextInputLayout = dialogLayout.findViewById(R.id.txt_Registrarse_Contra)
                val txtContra = textInputLayoutContra.findViewById<TextInputEditText>(R.id.txtIE_Registrarse_Contra)

                val textInputLayoutAnioIng: TextInputLayout = dialogLayout.findViewById(R.id.txt_Registrarse_AnioIngreso)
                val txtAnioIngreso = textInputLayoutAnioIng.findViewById<TextInputEditText>(R.id.txtIE_Registrarse_AnioIngreso)

                spinnerItrs = dialogLayout.findViewById(R.id.spinner_Registrarse_Itr)
                cargarItrs(BASE_URL)

                spinnerDeptos = dialogLayout.findViewById(R.id.spinner_Registrarse_Depto)
                spinnerLocalidades = dialogLayout.findViewById(R.id.spinner_Registrarse_Local)
                cargarDeptos(BASE_URL)

                spinnerArea = dialogLayout.findViewById(R.id.spinner_Registrarse_Area)
                cargarAreas(BASE_URL)

                spinnerRoles = dialogLayout.findViewById(R.id.spinner_Registrarse_Rol)
                cargarRoles(BASE_URL)

                //-------------- Cargo el spinner Tipo de Usuario ----------------------------------
                spinnerTipoUsr = dialogLayout.findViewById(R.id.spinner_Registrarse_TipoUser)

                val tiposUsr = listOf("ANALISTA", "ESTUDIANTE", "DOCENTE")
                tipoUsuario = "Tipo de Usuario"

                val adapter = ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    tiposUsr
                )

                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

                spinnerTipoUsr.adapter = adapter

                spinnerTipoUsr.onItemSelectedListener =
                    object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(
                            parentView: AdapterView<*>,
                            selectedItemView: View?,
                            position: Int,
                            id: Long
                        ) {
                            tipoUsuario = parentView.getItemAtPosition(position).toString()
                            //Habilito/deshabilito controles por tipo de Ususario
                            when (tipoUsuario) {
                                "ESTUDIANTE" -> {
                                    txtAnioIngreso.isEnabled = true
                                    spinnerArea.isEnabled = false
                                    spinnerRoles.isEnabled = false
                                    //Toast.makeText(this@MainActivity,"Entraste al WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
                                }
                                "DOCENTE" -> {
                                    txtAnioIngreso.isEnabled = false
                                    spinnerArea.isEnabled = true
                                    spinnerRoles.isEnabled = true
                                    //Toast.makeText(this@MainActivity,"Entraste al WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
                                }
                                else -> {
                                    txtAnioIngreso.isEnabled = false
                                    spinnerArea.isEnabled = false
                                    spinnerRoles.isEnabled = false
                                    //Toast.makeText(this@MainActivity,"Entraste al default del WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
                                }
                            }
                        }

                        override fun onNothingSelected(parentView: AdapterView<*>) {
                        }
                    }

                //fin carga spinner Tipos Usuario ------------------------------------------------------

                txtFecNac.setOnClickListener{
                    mostrarDatePicker()
                }


                val dialog = builder.create()
                dialog.show()

                // Configuración del botón "Guardar" personalizado
                val btnGuardar = dialogLayout.findViewById<Button>(R.id.btn_guardar)
                btnGuardar.setOnClickListener {
                    // Variables obligatorias
                    val primNom = txtPrimerNombre.text.toString()
                    val primApe = txtPrimerApellido.text.toString()
                    val cedula = txtCedula.text.toString()
                    val fechaNac = txtFecNac.text.toString()
                    val elMailIns = txtEmailIns.text.toString()
                    val elMailPer = txtEmailPer.text.toString()
                    val tel = txtTelefono.text.toString()
                    val pass = txtContra.text.toString()
                    val ingreso = txtAnioIngreso.text.toString()
                    var todoOk = true

                    // Validaciones de los campos obligatorios
                    if (primNom.isEmpty()) {
                        textInputLayoutNombre.error = "Campo obligatorio"
                        todoOk = false
                    } else {
                        textInputLayoutNombre.error = null
                    }

                    if (primApe.isEmpty()) {
                        textInputLayoutApellido.error = "Campo obligatorio"
                        todoOk = false
                    } else {
                        textInputLayoutApellido.error = null
                    }

                    if (cedula.isEmpty()) {
                        textInputLayoutCedula.error = "Campo obligatorio"
                        todoOk = false
                    } else if (!validarCedula(cedula.toInt())) {
                        textInputLayoutCedula.error = "Verifique el número ingresado"
                        todoOk = false
                    } else {
                        textInputLayoutCedula.error = null
                    }

                    if (fechaNac.isEmpty()) {
                        textInputLayoutFecNac.error = "Campo obligatorio"
                        todoOk = false
                    } else if (!validarEdad(fechaNac)) {
                        textInputLayoutFecNac.error = "Debe ser mayor de edad"
                        todoOk = false
                    } else {
                        textInputLayoutFecNac.error = null
                    }

                    if (elMailPer.isEmpty()) {
                        textInputLayoutEmailPer.error = "Campo obligatorio"
                        todoOk = false
                    } else if (!validarEmail(elMailPer)) {
                        textInputLayoutEmailPer.error = "Correo personal no válido"
                        todoOk = false
                    } else {
                        textInputLayoutEmailPer.error = null
                    }

                    if (elMailIns.isEmpty()) {
                        textInputLayoutEmailIns.error = "Campo obligatorio"
                        todoOk = false
                    } else if (!validarEmailIns(elMailIns)) {
                        textInputLayoutEmailIns.error = "Correo institucional no válido"
                        todoOk = false
                    } else {
                        textInputLayoutEmailIns.error = null
                    }

                    if (pass.isEmpty()) {
                        textInputLayoutContra.error = "Campo obligatorio"
                        todoOk = false
                    } else if (!validarPass(pass)) {
                        textInputLayoutContra.error = "La clave no cumple con los requisitos"
                        todoOk = false
                    } else {
                        textInputLayoutCedula.error = null
                    }

                    if (tel.isEmpty()) {
                        textInputLayoutTelefono.error = "Campo obligatorio"
                        todoOk = false
                    } else {
                        textInputLayoutTelefono.error = null
                    }

                    if (ingreso.isEmpty() && tipoUsuario == "ESTUDIANTE") {
                        textInputLayoutAnioIng.error = "Campo obligatorio"
                        todoOk = false
                    } else {
                        textInputLayoutAnioIng.error = null
                    }

                    if (todoOk) {
                        lifecycleScope.launch {
                            // Registro de usuario según tipo
                            when (tipoUsuario) {
                                "ANALISTA" -> {
                                    val nuevoAnalista = Analista(
                                        documento = cedula.toInt(),
                                        primer_nombre = primNom,
                                        segundo_nombre = "",
                                        primer_apellido = primApe,
                                        segundo_apellido = "",
                                        nombre_usuario = txtPrimerNombre.text.toString()
                                            .lowercase() + "." + txtPrimerApellido.text.toString()
                                            .lowercase(),
                                        clave = pass,
                                        fecha_nacimiento = fechaNac,
                                        genero = null,
                                        departamento = newDepto,
                                        localidad = newLocalidad,
                                        itr = newItr,
                                        telefono = tel,
                                        mail_institucional = elMailIns,
                                        mail_personal = elMailPer,
                                        activo = 'N',
                                        confirmado = 'N',
                                        tipo_usuario = "ANALISTA",
                                        firmaDigital = ""
                                    )
                                    registrarUsuario(nuevoAnalista, tipoUsuario)
                                    dialog.dismiss()
                                }
                                "ESTUDIANTE" -> {
                                    val nuevoEstudiante = Estudiante(
                                        documento = cedula.toInt(),
                                        primer_nombre = primNom,
                                        segundo_nombre = "",
                                        primer_apellido = primApe,
                                        segundo_apellido = "",
                                        nombre_usuario = txtPrimerNombre.text.toString()
                                            .lowercase() + "." + txtPrimerApellido.text.toString()
                                            .lowercase(),
                                        clave = pass,
                                        fecha_nacimiento = fechaNac,
                                        genero = null,
                                        departamento = newDepto,
                                        localidad = newLocalidad,
                                        itr = newItr,
                                        telefono = tel,
                                        mail_institucional = elMailIns,
                                        mail_personal = elMailPer,
                                        activo = 'N',
                                        confirmado = 'N',
                                        tipo_usuario = "ESTUDIANTE",
                                        generacion = ingreso,
                                        semestre = 1
                                    )
                                    registrarUsuario(nuevoEstudiante, tipoUsuario)
                                    dialog.dismiss()
                                }
                                "DOCENTE" -> {
                                    val nuevoTutor = Tutor(
                                        documento = cedula.toInt(),
                                        primer_nombre = primNom,
                                        segundo_nombre = "",
                                        primer_apellido = primApe,
                                        segundo_apellido = "",
                                        nombre_usuario = txtPrimerNombre.text.toString()
                                            .lowercase() + "." + txtPrimerApellido.text.toString()
                                            .lowercase(),
                                        clave = pass,
                                        fecha_nacimiento = fechaNac,
                                        genero = null,
                                        departamento = newDepto,
                                        localidad = newLocalidad,
                                        itr = newItr,
                                        telefono = tel,
                                        mail_institucional = elMailIns,
                                        mail_personal = elMailPer,
                                        activo = 'N',
                                        confirmado = 'N',
                                        tipo_usuario = "TUTOR",
                                        rol = newRol,
                                        area = newArea
                                    )
                                    registrarUsuario(nuevoTutor, tipoUsuario)
                                    dialog.dismiss()
                                }
                            }
                            dialog.dismiss() // Cierra el diálogo si todo es correcto
                        }
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Debe completar correctamente todos los campos",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }//btnGuardar

                val btnCancelar = dialogLayout.findViewById<Button>(R.id.btn_cancelar)
                btnCancelar.setOnClickListener {
                    dialog.dismiss()
                }//btnCancelar

            } else {
                Toast.makeText(
                    this@MainActivity,
                    "Sin conexión con la Base de Datos",
                    Toast.LENGTH_LONG
                ).show()

            }//hayConexion

        }//btnRegistrarse

        //Clic boton recuperar acceso
        btnRecuperar.setOnClickListener{
            Toast.makeText(this@MainActivity,"Comuniquese con el Administrador", Toast.LENGTH_LONG).show()
        }//btnRecuperar ClickListener


        //Limpiar caja de mensajes
        txtUsuario.setOnClickListener{
            txtMensajes.text = ""
        }
        txtPassword.setOnClickListener{
            txtMensajes.text = ""
        }
    }//onCreate

    private fun validarEdad(fechaNac: String): Boolean {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fechaNacimiento = formato.parse(fechaNac)
        val calendarioNacimiento = Calendar.getInstance()
        calendarioNacimiento.time = fechaNacimiento

        val calendarioActual = Calendar.getInstance()

        // Ajustamos la fecha actual para que solo tome en cuenta el año
        calendarioActual.add(Calendar.YEAR, -18)

        return calendarioActual.after(calendarioNacimiento)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun mostrarDatePicker() {
        val calendar = Calendar.getInstance()

        // Obtiene la fecha actual
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // Crea y muestra el DatePickerDialog
        val datePickerDialog = DatePickerDialog(
            this@MainActivity,
            DatePickerDialog.OnDateSetListener { _: DatePicker?, year: Int, monthOfYear: Int, dayOfMonth: Int ->
                // Actualiza el TextInputEditText con la fecha seleccionada
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, monthOfYear, dayOfMonth)

                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val formattedDate = dateFormat.format(selectedDate.time)
                txtFecNac.setText(formattedDate)

            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }//mostrarDatePicker

    private fun cancelar(){
        val i: Intent = Intent(this@MainActivity, MainActivity::class.java)
        startActivity(i)
    }

    private fun validarEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z](.*)([@]{1})(.{1,})(\\.)(.{1,})"
        val pattern = Pattern.compile(emailRegex)
        return pattern.matcher(email).matches()
    }

    //Este modulo verifica el mail institucional
    private fun validarEmailIns(email: String): Boolean {
        val emailRegex = "^[A-Za-z](.*)([@]{1})(.{1,})(\\.)(.{1,})"
        val pattern = Pattern.compile(emailRegex)

        if (pattern.matcher(email).matches()) {
            val domain = email.substringAfterLast('@')
            return domain.equals("utec.edu.uy", ignoreCase = true)
        }

        return false
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaStringALocalDate(fechaString: String): LocalDateTime {
        val fechaCortada = fechaString.substring(0, 16)
        return LocalDateTime.parse(fechaCortada, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))
    }
    override fun onBackPressed() {
        // Deshabilito la navegacion "atras" en la actividad inicial
    }

    fun validarCedula(pCedula: Int): Boolean {

        val valor = pCedula.toString().map { it.toString().toInt() }
        val factores = listOf(2, 9, 8, 7, 6, 3, 4)
        val digitoVerificador = valor.last()

        val suma = valor.dropLast(1).zip(factores).sumOf { (num, factor) -> num * factor }
        val residuo = suma % 10
        val digitoValido = if (residuo == 0) 0 else 10 - residuo

        return digitoValido == digitoVerificador

    }//validarCedula

    fun validarPass(pContra: String): Boolean {
        return true
    }//validarPass

}//fin clase
