package com.ochoschool.app.ui.configuracion

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.icu.util.Calendar
import android.os.Build
import android.os.Bundle
import android.text.TextUtils.indexOf
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ochoschool.app.HomeActivity
import com.ochoschool.app.R
import com.ochoschool.app.modelos.Analista
import com.ochoschool.app.modelos.Area
import com.ochoschool.app.modelos.Departamento
import com.ochoschool.app.modelos.Estudiante
import com.ochoschool.app.modelos.Genero
import com.ochoschool.app.modelos.Itr
import com.ochoschool.app.modelos.Localidad
import com.ochoschool.app.modelos.Rol
import com.ochoschool.app.modelos.Tutor
import com.ochoschool.app.modelos.Usuario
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
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

class ConfigFragment : Fragment() {
    private var usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private var BASE_URL = usuarioServicio.getBaseURL()
    private var token = "Bearer ${usuarioServicio.getToken()!!}"
    private var hayConexion: Boolean = false

    private var elEstudiante: Estudiante? = null
    private var elAnalista: Analista? = null
    private var elTutor: Tutor? = null

    private var generos: List<Genero>? = null
    private var itrs: List<Itr>? = null
    private var deptos: List<Departamento>? = null
    private var localidades: List<Localidad>? = null
    private var areas: List<Area>? = null
    private var roles: List<Rol>? = null

    private lateinit var txt_debugg: String

    private lateinit var txtUsuario: TextView
    private lateinit var txtPrimerNombre: TextInputEditText
    private lateinit var txtSegundoNombre: TextInputEditText
    private lateinit var txtPrimerApellido: TextInputEditText
    private lateinit var txtSegundoApellido: TextInputEditText
    private lateinit var txtCedula: TextInputEditText
    private lateinit var txtFecNac: TextInputEditText
    private lateinit var txtEmailPer: TextInputEditText
    private lateinit var txtTelefono: TextInputEditText
    private lateinit var txtEmailInst: TextInputEditText
    private lateinit var spinnerGeneros: Spinner
    private lateinit var newGenero: Genero
    private lateinit var spinnerItrs: Spinner
    private lateinit var newItr: Itr
    private lateinit var spinnerDeptos: Spinner
    private lateinit var newDepto: Departamento
    private lateinit var spinnerLocalidades: Spinner
    private lateinit var newLocalidad: Localidad
    private lateinit var btnCambioClave: Button
    private lateinit var contrasenia: String

    private lateinit var txtAnioIngreso: TextInputEditText
    private lateinit var spinnerArea: Spinner
    private lateinit var newArea: Area
    private lateinit var spinnerRoles: Spinner
    private lateinit var newRol: Rol

    private lateinit var btnGuardar: Button
    private lateinit var btnCancelar: Button

    private var tipoUsuario: String = usuarioServicio.getUsuario().tipo_usuario


    private fun cargarGeneros(BASE_URL: String){
        //Instanciamos a Retrofit en la URL con la API a consumir -baseUrl-
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)
        val call = apiService.obtenerGeneros()

        call.enqueue(object : Callback<List<Genero>> {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onResponse(call: Call<List<Genero>>, response:
            Response<List<Genero>>
            ) {
                if (response.isSuccessful) {
                    // La solicitud fue exitosa
                    generos = response.body()

                    //Cargo el spinner Generos
                    if (!generos.isNullOrEmpty()) {
                        val adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_dropdown_item,
                            generos!!
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerGeneros.adapter = adapter

                        //Muestro el Genero del usuario
                        val genUsu = generos!!.indexOf(usuarioServicio.getUsuario().genero)
                        //Debug
                        //txt_debugg = "Genero del Usuario ${usuarioServicio.getUsuario().genero} ($genUsu)|| Generos (${generos?.size})"
                        //Log.e("Spinner Conf/Generos", txt_debugg)
                        //Toast.makeText(requireContext(),"Genero del Usuario ${usuarioServicio.getUsuario().genero} ($posGen)|| Generos (${generos?.size})", Toast.LENGTH_LONG).show()
                        spinnerGeneros.setSelection(genUsu)

                    } else {
                        Toast.makeText(
                            requireContext(),
                            "La lista de Generos esta vacia (${generos?.size})",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    spinnerGeneros.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                        override fun onItemSelected(
                            parentView: AdapterView<*>,
                            selectedItemView: View?,
                            position: Int,
                            id: Long
                        ) {
                            newGenero = generos?.get(position)!!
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
                    Toast.makeText(requireContext(),"(OR)Error(${generos?.size}): $errorMessage", Toast.LENGTH_SHORT).show()
                    //Debugging:
                    //txt_debugg ="Error(OR)= #(${itrs?.size})//Mensaje: -$errorMessage "
                    //txtPrimerNombre.setText(txt_debugg)
                }
            }
            override fun onFailure(call: Call<List<Genero>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(requireContext(),"(OF)Error: $errorMessage", Toast.LENGTH_LONG).show()
                //Debugging:
                //txt_debugg ="Error en (OF) = Lista: ${eventos} //// Mensaje error: $errorMessage "
                //txtPrimerNombre.setText(txt_debugg)
            }
        })
    }//cargarGeneros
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
                            requireContext(),
                            android.R.layout.simple_spinner_dropdown_item,
                            itrs!!
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerItrs.adapter = adapter

                        //Muestro el Itr del usuario
                        val itrUsu = itrs!!.indexOf(usuarioServicio.getUsuario().itr)
                        //Debug
                        //txt_debugg = "ITR del Usuario ${usuarioServicio.getUsuario().itr} ($itrUsu)|| Itrs (${itrs?.size})"
                        //Log.e("Spinner Conf/Itrs", txt_debugg)
                        //Toast.makeText(requireContext(),"Genero del Usuario ${usuarioServicio.getUsuario().genero} ($posGen)|| Generos (${generos?.size})", Toast.LENGTH_LONG).show()
                        spinnerItrs.setSelection(itrUsu)

                    } else {
                        Toast.makeText(
                            requireContext(),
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
                    Toast.makeText(requireContext(),"(OR)Error(${itrs?.size}): $errorMessage", Toast.LENGTH_SHORT).show()
                    //Debugging:
                    //txt_debugg ="Error(OR)= #(${itrs?.size})//Mensaje: $errorMessage "
                    //txtPrimerNombre.setText(txt_debugg)
                }
            }
            override fun onFailure(call: Call<List<Itr>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(requireContext(),"(OF)Error: $errorMessage", Toast.LENGTH_LONG).show()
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
                            requireContext(),
                            android.R.layout.simple_spinner_dropdown_item,
                            deptos!!
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerDeptos.adapter = adapter

                        //Muestro el Depto del usuario
                        val deptoUsu = deptos!!.indexOf(usuarioServicio.getUsuario().departamento)
                        //Debug
                        //txt_debugg = "Depto del Usuario ${usuarioServicio.getUsuario().departamento} ($deptoUsu)|| Deptos (${deptos?.size})"
                        //Log.e("Spinner Conf/Deptos", txt_debugg)
                        //Toast.makeText(requireContext(),"Genero del Usuario ${usuarioServicio.getUsuario().genero} ($posGen)|| Generos (${generos?.size})", Toast.LENGTH_LONG).show()
                        spinnerDeptos.setSelection(deptoUsu)

                    } else {
                        Toast.makeText(
                            requireContext(),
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
                    Toast.makeText(requireContext(),"(OR)Error(${deptos?.size}): $errorMessage", Toast.LENGTH_SHORT).show()
                    //Debugging:
                    //txt_debugg ="Error(OR)= #(${deptos?.size})//Mensaje: $errorMessage "
                    //txtPrimerNombre.setText(txt_debugg)
                }
            }
            override fun onFailure(call: Call<List<Departamento>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(requireContext(),"(OF)Error: $errorMessage", Toast.LENGTH_LONG).show()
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
                            requireContext(),
                            android.R.layout.simple_spinner_dropdown_item,
                            unasLocas!!
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerLocalidades.adapter = adapter

                        //Muestro la Localidad del usuario
                        val localUsu = unasLocas!!.indexOf(usuarioServicio.getUsuario().localidad)
                        //Debug
                        txt_debugg = "Localidad del Usuario ${usuarioServicio.getUsuario().localidad} ($localUsu)|| Localidades (${localidades?.size})"
                        Log.e("Spinner Conf/Localidades", txt_debugg)

                        //Toast.makeText(requireContext(),"Genero del Usuario ${usuarioServicio.getUsuario().genero} ($posGen)|| Generos (${generos?.size})", Toast.LENGTH_LONG).show()
                        spinnerLocalidades.setSelection(localUsu)

                    } else {
                        Toast.makeText(
                            requireContext(),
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
                    Toast.makeText(requireContext(),"(OR)Error(${localidades?.size}): $errorMessage", Toast.LENGTH_SHORT).show()
                    //Debugging:
                    //txt_debugg ="Error(OR)= #(${deptos?.size})//Mensaje: $errorMessage "
                    //txtPrimerNombre.setText(txt_debugg)
                }
            }
            override fun onFailure(call: Call<List<Localidad>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(requireContext(),"(OF)Error: $errorMessage", Toast.LENGTH_LONG).show()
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
                            requireContext(),
                            android.R.layout.simple_spinner_dropdown_item,
                            areas!!
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerArea.adapter = adapter

                        //Muestro el Area del usuario
                        val areaUsu = areas!!.indexOf(usuarioServicio.getTutor().area)
                        //Debug
                        //txt_debugg = "Area del Usuario ${usuarioServicio.getTutor().area} ($areaUsu)|| Areas (${areas?.size})"
                        //Log.e("Spinner Conf/Areas", txt_debugg)
                        //Toast.makeText(requireContext(),"Genero del Usuario ${usuarioServicio.getUsuario().genero} ($posGen)|| Generos (${generos?.size})", Toast.LENGTH_LONG).show()
                        spinnerArea.setSelection(areaUsu)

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
                    Toast.makeText(requireContext(),"(OR)Error con la BD: $errorMessage - $url", Toast.LENGTH_SHORT).show()
                    //Debugging:
                    //txt_debugg ="Error en (OR) = Lista: ${eventos} //// Mensaje error: $errorMessage "
                    //txtdebug.setText(txt_debugg)
                }
            }
            override fun onFailure(call: Call<List<Area>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(requireContext(),"(OF)Error con la BD: $errorMessage", Toast.LENGTH_LONG).show()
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
                            requireContext(),
                            android.R.layout.simple_spinner_dropdown_item,
                            roles!!
                        )

                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerRoles.adapter = adapter

                        //Muestro el Rol del usuario
                        val rolUsu = roles!!.indexOf(usuarioServicio.getTutor().rol)
                        //Debug
                        //txt_debugg = "Rol del Usuario ${usuarioServicio.getTutor().rol} ($rolUsu)|| Roles (${roles?.size})"
                        //Log.e("Spinner Conf/Roles", txt_debugg)
                        //Toast.makeText(requireContext(),"Genero del Usuario ${usuarioServicio.getUsuario().genero} ($posGen)|| Generos (${generos?.size})", Toast.LENGTH_LONG).show()
                        spinnerRoles.setSelection(rolUsu)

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
                    Toast.makeText(requireContext(),"(OR)Error con la BD: $errorMessage - $url", Toast.LENGTH_SHORT).show()
                    //Debugging:
                    //txt_debugg ="Error en (OR) = Lista: ${eventos} //// Mensaje error: $errorMessage "
                    //txtdebug.setText(txt_debugg)
                }
            }
            override fun onFailure(call: Call<List<Rol>>, t: Throwable) {
                val errorMessage = t.message ?: "Error desconocido"
                val url = call.request().url()
                Toast.makeText(requireContext(),"(OF)Error con la BD: $errorMessage", Toast.LENGTH_LONG).show()
                //Debugging:
                //txt_debugg ="Error en (OF) = Lista: ${eventos} //// Mensaje error: $errorMessage "
                //txtdebug.setText(txt_debugg)
            }
        })
    }//cargarRoles
    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun modificarUsuario(unUsuario: Usuario){
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiServicios::class.java)

        try {
            when (unUsuario.tipo_usuario) {
                "ANALISTA" -> {
                    val unAnalista: Analista = unUsuario as Analista
                    val response = apiService.guardarAnalista(token, unAnalista)
                    if (response.isSuccessful) {
                        val otroAnalista = response.body()
                        Toast.makeText(requireContext(), "Usuario modificado correctamente.", Toast.LENGTH_LONG).show()
                        cancelar()
                    } else {
                        Toast.makeText(requireContext(), "Error al modificar el Usuario: ${response.message()}", Toast.LENGTH_SHORT).show()
                    }
                }

                "ESTUDIANTE" -> {
                    val unEstudiante: Estudiante = unUsuario as Estudiante
                    val response = apiService.guardarEstudiante(token, unEstudiante)
                    if (response.isSuccessful) {
                        val otroEstudiante = response.body()
                        Toast.makeText(requireContext(), "Usuario modificado correctamente.", Toast.LENGTH_LONG).show()
                        cancelar()
                    } else {
                        Toast.makeText(requireContext(), "Error al modificar el Usuario: ${response.message()}", Toast.LENGTH_SHORT).show()
                        //Debug
                        Log.e("CFG-USR-ERR", "TOKEN: ${usuarioServicio.getToken()!!}")
                        Log.e("CFG-USR-ERR", "Mensaje: ${response.message()} || Codigo: ${response.code()}")
                        Log.e("CFG-USR-ERR", "URL: ${response.raw().request().url()}")
                    }
                }

                "DOCENTE" -> {
                    val unTutor: Tutor = unUsuario as Tutor
                    val response = apiService.guardarTutor(token, unTutor)
                    if (response.isSuccessful) {
                        val otroTutor = response.body()
                        Toast.makeText(requireContext(), "Usuario modificado correctamente.", Toast.LENGTH_LONG).show()
                        cancelar()
                    } else {
                        Toast.makeText(requireContext(), "Error al modificar el Usuario: ${response.message()}", Toast.LENGTH_SHORT).show()
                    }
                }

                else -> {
                    Toast.makeText(requireContext(), "Tipo de usuario no reconocido.", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error al modificar el Usuario: ${e.message}", Toast.LENGTH_SHORT).show()
        }

    }//modificarUsuario

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        var view = inflater.inflate(R.layout.fragment_config, container, false)

        //Cargar todos los controles.
        val textInputLayoutUsuario: TextInputLayout = view.findViewById(R.id.txt_Config_Usuario)
        txtUsuario = textInputLayoutUsuario.findViewById(R.id.txtIE_Config_Usuario)
        txtUsuario.text = usuarioServicio.getUsuario().usuario

        val textInputLayoutNom1: TextInputLayout = view.findViewById(R.id.txt_Config_Nom1)
        txtPrimerNombre = textInputLayoutNom1.findViewById(R.id.txtIE_Config_Nom1)
        txtPrimerNombre.setText(usuarioServicio.getUsuario().primer_nombre)

        val textInputLayoutNom2: TextInputLayout = view.findViewById(R.id.txt_Config_Nom2)
        txtSegundoNombre = textInputLayoutNom2.findViewById(R.id.txtIE_Config_Nom2)
        txtSegundoNombre.setText(usuarioServicio.getUsuario().segundo_nombre)

        val textInputLayoutApe1: TextInputLayout = view.findViewById(R.id.txt_Config_Ape1)
        txtPrimerApellido = textInputLayoutApe1.findViewById(R.id.txtIE_Config_Ape1)
        txtPrimerApellido.setText(usuarioServicio.getUsuario().primer_apellido)

        val textInputLayoutApe2: TextInputLayout = view.findViewById(R.id.txt_Config_Ape2)
        txtSegundoApellido = textInputLayoutApe2.findViewById(R.id.txtIE_Config_Ape2)
        txtSegundoApellido.setText(usuarioServicio.getUsuario().segundo_apellido)

        val textInputLayoutCedula: TextInputLayout = view.findViewById(R.id.txt_Config_Cedula)
        txtCedula = textInputLayoutCedula.findViewById(R.id.txtIE_Config_Cedula)
        txtCedula.setText(usuarioServicio.getUsuario().documento.toString())

        //Debugg
        //val errorBody = response.errorBody()?.string()
        txt_debugg = "Usuario: ${usuarioServicio.getUsuario().usuario} || Fec_Nac: ${usuarioServicio.getUsuario().fecha_nacimiento}"
        Log.e("ERR(OC)", txt_debugg)

        val textInputLayoutFecNac: TextInputLayout = view.findViewById(R.id.txt_Config_FechaNac)
        txtFecNac = textInputLayoutFecNac.findViewById(R.id.txtIE_Config_FecNac)

        val fechaString : String = convertirFechaStringLegible(usuarioServicio.getUsuario().fecha_nacimiento)
        txtFecNac.setText(fechaString)

        txtFecNac.setOnClickListener {
            mostrarDatePicker()
        }//Datepicker

        val textInputLayoutEmailPer: TextInputLayout = view.findViewById(R.id.txt_Config_EmailP)
        txtEmailPer = textInputLayoutEmailPer.findViewById(R.id.txtIE_Config_EmailP)
        txtEmailPer.setText(usuarioServicio.getUsuario().mail_personal)

        val textInputLayoutTelefono: TextInputLayout = view.findViewById(R.id.txt_Config_Tel)
        txtTelefono = textInputLayoutTelefono.findViewById(R.id.txtIE_Config_Tel)
        txtTelefono.setText(usuarioServicio.getUsuario().telefono)

        val textInputLayoutEmailIns: TextInputLayout = view.findViewById(R.id.txt_Config_EmailIns)
        txtEmailInst = textInputLayoutEmailIns.findViewById(R.id.txtIE_Config_EmailIns)
        txtEmailInst.setText(usuarioServicio.getUsuario().mail_institucional)

        spinnerGeneros = view.findViewById(R.id.spinner_Config_Genero)
        cargarGeneros(BASE_URL)

        spinnerItrs = view.findViewById(R.id.spinner_Config_Itr)
        cargarItrs(BASE_URL)

        val textInputLayoutAnioIng: TextInputLayout = view.findViewById(R.id.txt_Config_AnioIngreso)
        txtAnioIngreso = textInputLayoutAnioIng.findViewById(R.id.txtIE_Config_AnioIngreso)

        spinnerDeptos = view.findViewById(R.id.spinner_Config_Depto)
        spinnerLocalidades = view.findViewById(R.id.spinner_Config_Local)
        cargarDeptos(BASE_URL)

        contrasenia = usuarioServicio.getUsuario().clave

        when (tipoUsuario) {
            "ESTUDIANTE" -> {
                elEstudiante = usuarioServicio.getEstudiante()
                
                txtAnioIngreso.visibility = View.VISIBLE
                txtAnioIngreso.setText(elEstudiante?.generacion)

                //Toast.makeText(requireContext(),"Entraste al WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
            }
            "TUTOR" -> {
                elTutor = usuarioServicio.getTutor()

                spinnerArea = view.findViewById(R.id.spinner_Config_Area)
                spinnerArea.visibility = View.VISIBLE
                cargarAreas(BASE_URL)

                spinnerRoles = view.findViewById(R.id.spinner_Config_Rol)
                spinnerRoles.visibility = View.VISIBLE
                cargarRoles(BASE_URL)

                //Toast.makeText(requireContext(),"Entraste al WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
            }
            else -> {
                //Toast.makeText(requireContext(),"Entraste al default del WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
            }
        }

        btnCambioClave = view.findViewById(R.id.btn_Config_cambiar_clave)
        btnCancelar = view.findViewById(R.id.btn_Config_cancelar)
        btnGuardar = view.findViewById(R.id.btn_Config_guardar)

        //Guardar modificaciones
        btnGuardar.setOnClickListener {
            var todoOK = true
            //Realizo controles a los campos obligatorios
            //Control de cada campo obligatorio
            if(txtPrimerNombre.text.isNullOrEmpty()){
                txtPrimerNombre.setError("Campo obligatorio")
                todoOK = false
            }
            if(txtPrimerApellido.text.isNullOrEmpty()){
                txtPrimerApellido.setError("Campo obligatorio")
                todoOK = false
            }
            if(txtCedula.text.isNullOrEmpty()){
                txtCedula.setError("Campo obligatorio")
                todoOK = false
            }else{
                if(!validarCedula(txtCedula.text.toString().toInt())){
                    txtCedula.setError("Verifique el numero ingresado (incluir digito verificador)")
                    todoOK = false
                }
            }
            if(txtFecNac.text.isNullOrEmpty()){
                txtFecNac.setError("Campo obligatorio")
                todoOK = false
            }else{
                if(!validarEdad(txtFecNac.text.toString())){
                    txtFecNac.setError("Debe ser mayor de edad")
                    todoOK = false
                }
            }

            if(txtEmailPer.text.isNullOrEmpty()){
                txtEmailPer.setError("Campo obligatorio")
                todoOK = false
            }else{
                if(!validarEmail(txtEmailPer.text.toString())){
                    txtEmailPer.setError("Verifique la direccion ingresada")
                    todoOK = false
                }
            }
            if(txtEmailInst.text.isNullOrEmpty()){
                txtEmailInst.setError("Campo obligatorio")
                todoOK = false
            }else{
                if(!validarEmailIns(txtEmailInst.text.toString())){
                    txtEmailInst.setError("Verifique la direccion ingresada")
                    todoOK = false
                }
            }
            if(txtTelefono.text.isNullOrEmpty()){
                txtTelefono.setError("Campo obligatorio")
                todoOK = false
            }

            if(tipoUsuario=="ESTUDIANTE" && txtAnioIngreso.text.isNullOrEmpty()){
                txtAnioIngreso.setError("Campo obligatorio")
                todoOK = false
            }

            if(todoOK) {
                lifecycleScope.launch {
                    val cedula: String = txtCedula.text.toString()
                    when (tipoUsuario) {
                        "ANALISTA" -> {
                            //Creo un Analista nuevo y lo guardo.
                            val nuevoAnalista = Analista(
                                idUsuario = usuarioServicio.getAnalista().idUsuario!!,
                                documento = cedula.toInt(),
                                primer_nombre = txtPrimerNombre.text.toString(),
                                segundo_nombre = txtSegundoNombre.text.toString(),
                                primer_apellido = txtPrimerApellido.text.toString(),
                                segundo_apellido = txtSegundoApellido.text.toString(),
                                nombre_usuario = usuarioServicio.getAnalista().usuario,
                                clave = contrasenia,
                                fecha_nacimiento = txtFecNac.text.toString(),
                                genero = newGenero,
                                departamento = newDepto,
                                localidad = newLocalidad,
                                itr = newItr,
                                telefono = txtTelefono.text.toString(),
                                mail_institucional = txtEmailInst.text.toString(),
                                mail_personal = txtEmailPer.text.toString(),
                                activo = usuarioServicio.getAnalista().activo,
                                confirmado = usuarioServicio.getAnalista().confirmado,
                                tipo_usuario = usuarioServicio.getAnalista().tipo_usuario,
                                firmaDigital = usuarioServicio.getAnalista().firmaDigital
                            )
                            modificarUsuario(nuevoAnalista)
                            cancelar()
                        }

                        "ESTUDIANTE" -> {
                            //Creo un Estudiante nuevo y lo guardo
                            if (!txtAnioIngreso.text.isNullOrEmpty()) {
                                //Creo un estudiante nuevo y lo guardo.
                                val nuevoEstudiante = Estudiante(
                                    idUsuario = usuarioServicio.getEstudiante().idUsuario!!,
                                    documento = cedula.toInt(),
                                    primer_nombre = txtPrimerNombre.text.toString(),
                                    segundo_nombre = txtSegundoNombre.text.toString(),
                                    primer_apellido = txtPrimerApellido.text.toString(),
                                    segundo_apellido = txtSegundoApellido.text.toString(),
                                    nombre_usuario = usuarioServicio.getEstudiante().usuario,
                                    clave = contrasenia,
                                    fecha_nacimiento = txtFecNac.text.toString(),
                                    genero = newGenero,
                                    departamento = newDepto,
                                    localidad = newLocalidad,
                                    itr = newItr,
                                    telefono = txtTelefono.text.toString(),
                                    mail_institucional = txtEmailInst.text.toString(),
                                    mail_personal = txtEmailPer.text.toString(),
                                    activo = usuarioServicio.getEstudiante().activo,
                                    confirmado = usuarioServicio.getEstudiante().confirmado,
                                    tipo_usuario = usuarioServicio.getEstudiante().tipo_usuario,
                                    generacion = txtAnioIngreso.text.toString(),
                                    semestre = usuarioServicio.getEstudiante().semestre
                                )
                                modificarUsuario(nuevoEstudiante)
                                cancelar()
                            } else {
                                Toast.makeText(
                                    requireContext(),
                                    "Debe especificar el año de ingreso",
                                    Toast.LENGTH_LONG
                                ).show()
                                //return@setOnClickListener
                            }
                        }

                        "DOCENTE" -> {
                            //Creo un nuevo Tutor y lo guardo
                            val nuevoTutor = Tutor(
                                idUsuario = usuarioServicio.getTutor().idUsuario!!,
                                documento = cedula.toInt(),
                                primer_nombre = txtPrimerNombre.text.toString(),
                                segundo_nombre = txtSegundoNombre.text.toString(),
                                primer_apellido = txtPrimerApellido.text.toString(),
                                segundo_apellido = txtSegundoApellido.text.toString(),
                                nombre_usuario = usuarioServicio.getTutor().usuario,
                                clave = contrasenia,
                                fecha_nacimiento = txtFecNac.text.toString(),
                                genero = newGenero,
                                departamento = newDepto,
                                localidad = newLocalidad,
                                itr = newItr,
                                telefono = txtTelefono.text.toString(),
                                mail_institucional = txtEmailInst.text.toString(),
                                mail_personal = txtEmailPer.text.toString(),
                                activo = usuarioServicio.getTutor().activo,
                                confirmado = usuarioServicio.getTutor().confirmado,
                                tipo_usuario = usuarioServicio.getTutor().tipo_usuario,
                                rol = newRol,
                                area = newArea
                            )
                            modificarUsuario(nuevoTutor)
                            cancelar()
                        }

                        else -> {
                            //Toast.makeText(this@MainActivity,"Entraste al default del WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }else{
                Toast.makeText(requireContext(),"Verifique los datos ingresados", Toast.LENGTH_LONG).show()
            }

        }//btnGuardar

        btnCambioClave.setOnClickListener {
            mostrarDialogoModificarContra()
        }//btnCambioClave

        //Boton Cancelar
        btnCancelar.setOnClickListener {
            cancelar()
        }//btnCancelar

        //Retorno el view con todos sus elementos
        return view

    }//fin onCreate

    @RequiresApi(Build.VERSION_CODES.O)
    private fun mostrarDialogoModificarContra() {
           val builder = AlertDialog.Builder(requireContext())
           builder.setTitle("Cambiar Contraseña")

           // Inflar la vista del diseño personalizado
           val inflater = LayoutInflater.from(requireContext())
           val dialogView = inflater.inflate(R.layout.dialogo_cambiar_clave, null)
           builder.setView(dialogView)

           val textInputLayoutClave: TextInputLayout =
               dialogView.findViewById(R.id.txt_CambioClave_Anterior)
           val txtClaveAnterior: TextInputEditText =
               textInputLayoutClave.findViewById(R.id.txtIE_CambioClave_Anterior)

           val textInputLayoutClaveNueva: TextInputLayout =
               dialogView.findViewById(R.id.txt_CambioClave_Nueva1)
           val txtClaveNueva: TextInputEditText =
               textInputLayoutClaveNueva.findViewById(R.id.txtIE_CambioClave_Nueva1)

           val textInputLayoutClaveVerif: TextInputLayout =
               dialogView.findViewById(R.id.txt_CambioClave_Nueva2)
           val txtClaveVerif: TextInputEditText =
               textInputLayoutClaveVerif.findViewById(R.id.txtIE_CambioClave_Nueva2)

           builder.setPositiveButton("Guardar") { _, _ ->
               // Obtener las contraseñas ingresadas por el usuario
               if (!txtClaveAnterior.text.isNullOrEmpty()) {
                   if (txtClaveAnterior.text.toString() == usuarioServicio.getUsuario().clave) {
                       // Verificar que ambas contraseñas coincidan
                       if (txtClaveNueva.text.toString() == txtClaveVerif.text.toString() && validarPass(txtClaveNueva.text.toString())) {
                           lifecycleScope.launch {
                               when (usuarioServicio.getUsuario().tipo_usuario) {
                                   "ANALISTA" -> {
                                       var otroAn = usuarioServicio.getAnalista()
                                       otroAn.clave = txtClaveNueva.text.toString()

                                       modificarUsuario(otroAn)

                                       Toast.makeText(
                                           requireContext(),
                                           "Contraseña modificada correctamente",
                                           Toast.LENGTH_SHORT
                                       ).show()
                                   }

                                   "ESTUDIANTE" -> {
                                       var otroEs = usuarioServicio.getEstudiante()
                                       otroEs.clave = txtClaveNueva.text.toString()

                                       modificarUsuario(otroEs)

                                       Toast.makeText(
                                           requireContext(),
                                           "Contraseña modificada correctamente",
                                           Toast.LENGTH_SHORT
                                       ).show()
                                   }

                                   "TUTOR" -> {
                                       var otroTut = usuarioServicio.getTutor()
                                       otroTut.clave = txtClaveNueva.text.toString()

                                       modificarUsuario(otroTut)

                                       Toast.makeText(
                                           requireContext(),
                                           "Contraseña modificada correctamente",
                                           Toast.LENGTH_SHORT
                                       ).show()
                                   }

                                   else -> {
                                       //Toast.makeText(this@MainActivity,"Entraste al default del WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
                                   }
                               }
                           }
                       } else {
                           Toast.makeText(
                               requireContext(),
                               "Las contraseñas no coinciden o no cumplen con las directivas de seguridad",
                               Toast.LENGTH_SHORT
                           ).show()
                           return@setPositiveButton
                       }//if verificacion claves nuevas
                   }else {
                       Toast.makeText(
                           requireContext(),
                           "Contraseña actual incorrecta",
                           Toast.LENGTH_SHORT
                       )
                           .show()
                       return@setPositiveButton
                   }//if clave anterior incorrecta
                   }else{
                       Toast.makeText(
                           requireContext(),
                           "Debe ingresar la contraseña actual",
                           Toast.LENGTH_SHORT
                       )
                           .show()
                   return@setPositiveButton
                   }//If clave anterior vacia
               }//fin Aceptar

           builder.setNegativeButton("Cancelar") { _, _ ->
           }

           builder.show()

       }//fin mostrardialogoCambiarClave

    @RequiresApi(Build.VERSION_CODES.O)
    private fun mostrarDatePicker() {
        val calendar = Calendar.getInstance()

        // Obtiene la fecha actual
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // Crea y muestra el DatePickerDialog
        val datePickerDialog = DatePickerDialog(
            this.requireContext(),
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
        val i: Intent = Intent(requireContext(), HomeActivity::class.java)
        startActivity(i)
    }

    private fun validarEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z](.*)([@]{1})(.{1,})(\\.)(.{1,})"
        val pattern = Pattern.compile(emailRegex)
        return pattern.matcher(email).matches()
    }

    private fun validarEmailIns(email: String): Boolean {
        val emailRegex = "^[A-Za-z](.*)([@]{1})(.{1,})(\\.)(.{1,})"
        val pattern = Pattern.compile(emailRegex)

        if (pattern.matcher(email).matches()) {
            val domain = email.substringAfterLast('@')
            return domain.equals("utec.edu.uy", ignoreCase = true)
        }

        return false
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

    private fun validarEdad(fechaNac: String): Boolean {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fechaNacimiento = formato.parse(fechaNac)
        val calendarioNacimiento = Calendar.getInstance()
        calendarioNacimiento.time = fechaNacimiento

        val calendarioActual = Calendar.getInstance()

        // Ajustamos la fecha actual para que solo tome en cuenta el año
        calendarioActual.add(Calendar.YEAR, -18)

        return calendarioActual.after(calendarioNacimiento)
    }//ValidarEdad

    fun validarPass(pContra: String): Boolean {
        return true
    }//validarPass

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
    private fun convertirStringAZonedDateTime(fechaString: String): ZonedDateTime? {
        val epochMilli = fechaString.toLongOrNull()

        if (epochMilli != null) {
            return ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault())
        } else {
            return ZonedDateTime.parse(fechaString)
        }

    }
    //----------------------------FIN manejo nuevo de fechas --------------------------------

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaStringALong(fecha: String): Long {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssX'['VV']'")
        val zonedDateTime = ZonedDateTime.parse(fecha, formatter)
        return zonedDateTime.toInstant().toEpochMilli()
    }

    fun convertirFechaAString(timestamp: Long): String {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fecha = Date(timestamp)
        return formato.format(fecha)
    }

}//fin clase