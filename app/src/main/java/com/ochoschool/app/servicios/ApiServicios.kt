package com.ochoschool.app.servicios

import com.ochoschool.app.modelos.Analista
import com.ochoschool.app.modelos.Area
import com.ochoschool.app.modelos.ConvocadoEvento
import com.ochoschool.app.modelos.Departamento
import com.ochoschool.app.modelos.Estudiante
import com.ochoschool.app.modelos.Evento
import com.ochoschool.app.modelos.Genero
import com.ochoschool.app.modelos.Itr
import com.ochoschool.app.modelos.Justificacion
import com.ochoschool.app.modelos.Localidad
import com.ochoschool.app.modelos.Reclamo
import com.ochoschool.app.modelos.Rol
import com.ochoschool.app.modelos.TipoReclamo
import com.ochoschool.app.modelos.Token
import com.ochoschool.app.modelos.Tutor
import com.ochoschool.app.modelos.Usuario
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiServicios {

    @GET("usuario/ping") // Endpoint de prueba
    suspend fun hayConexion(): Response<Void>

    //Servicios para Usuario
    @GET("usuario")
    suspend fun obtenerUsuarios(@Header("Authorization") token: String): List<Usuario>
    @GET("usuario/nombre/{nomUsu}")
    suspend fun obtenerUsuarioPorUsuarioSuspend(@Path("nomUsu") nomUsu: String): Response<Usuario>
    @POST("auth/login")
    fun validarUsuarioLDAP(@Body usuario: Usuario): Call<Usuario>
/*    @POST("usuario/login")//Devuelve el token
    fun validarUsuario(@Body usuario: Usuario): Call<String>*/
    @POST("usuario/login")//Devuelve el Token
    suspend fun validarUsuario(@Body usuario: Usuario): Response<Token>

    //Registro de Usuarios
    @POST("analista/registro")
    suspend fun registrarAnalista(@Body analista: Analista): Analista
    @POST("estudiante/registro")
    suspend fun registrarEstudiante(@Body estudiante: Estudiante): Estudiante
    @POST("tutor/registro")
    suspend fun registrarTutor(@Body tutor: Tutor): Tutor

    @GET("analista/{id}")
    suspend fun obtenerAnalistaPorId(@Header("Authorization") token: String, @Path("id") idUsuario: Long): Analista
    @POST("analista")
    suspend fun guardarAnalista(@Header("Authorization") token: String, @Body analista: Analista): Response<Analista>
    //fun guardarAnalista(@Header("Authorization") token: String, @Body analista: Analista): Call<Analista>
    @GET("estudiante/{id}")
    suspend fun obtenerEstudiantePorId(@Header("Authorization") token: String, @Path("id") idUsuario: Long): Estudiante
    @POST("estudiante")
    suspend fun guardarEstudiante(@Header("Authorization") token: String, @Body estudiante: Estudiante): Response<Estudiante>
    //fun guardarEstudiante(@Header("Authorization") token: String, @Body estudiante: Estudiante): Call<Estudiante>
    @GET("tutor/{id}")
    suspend fun obtenerTutorPorId(@Header("Authorization") token: String, @Path("id") idUsuario: Long): Tutor
    @POST("tutor")
    suspend fun guardarTutor(@Header("Authorization") token: String, @Body tutor: Tutor): Response<Tutor>
    //fun guardarTutor(@Header("Authorization") token: String, @Body tutor: Tutor): Call<Tutor>

    //Servicios para Eventos
    @GET("evento")
    suspend fun obtenerEventos(@Header("Authorization") token: String): Response<List<Evento>>
    //fun obtenerEventos(@Header("Authorization") token: String): Call<List<Evento>>
    @GET("evento/convocado")
    suspend fun obtenerConvocadosEvento(@Header("Authorization") token: String): Response<List<ConvocadoEvento>>
    //fun obtenerConvocadosEvento(@Header("Authorization") token: String): Call<List<ConvocadoEvento>>

    //Servicios para Reclamos
    @GET("reclamo")
    suspend fun obtenerReclamosSuspend(@Header("Authorization") token: String): Response<List<Reclamo>>
    //fun obtenerReclamos(@Header("Authorization") token: String): Call<List<Reclamo>>
    @POST("reclamo")
    fun guardarReclamo(@Header("Authorization") token: String, @Body reclamo: Reclamo): Call<Reclamo>
    @DELETE("reclamo/{id}")
    fun eliminarReclamo(@Header("Authorization") token: String, @Path(value = "id") id: Long): Call<Void>
    @GET("reclamo/tipo")
    suspend fun obtenerTiposReclamo(@Header("Authorization") token: String): Response<List<TipoReclamo>>
    //fun obtenerTiposReclamo(@Header("Authorization") token: String): Call<List<TipoReclamo>>

    //Servicios para Justificaciones
    @GET("justificacion")
    fun obtenerJustificaciones(@Header("Authorization") token: String): Call<List<Justificacion>>
    @POST("justificacion")
    fun guardarJustificacion(@Header("Authorization") token: String, @Body justificacion: Justificacion): Call<Justificacion>
    @DELETE("justificacion/{id}")
    fun eliminarJustificacion(@Header("Authorization") token: String, @Path(value = "id") id: Long): Call<Void>


    //Servicios tablas auxiliares
    @GET("mantenimiento/genero")
    fun obtenerGeneros(): Call<List<Genero>>
    @GET("mantenimiento/itr")
    fun obtenerItrs(): Call<List<Itr>>
    @GET("mantenimiento/departamento")
    fun obtenerDeptos(): Call<List<Departamento>>
    @GET("mantenimiento/localidad")
    fun obtenerLocalidades(): Call<List<Localidad>>
    @GET("mantenimiento/area")
    fun obtenerAreas(): Call<List<Area>>
    @GET("mantenimiento/rol")
    fun obtenerRoles(): Call<List<Rol>>



}//fin clase