package com.ochoschool.app.servicios

import com.ochoschool.app.modelos.Analista
import com.ochoschool.app.modelos.Estudiante
import com.ochoschool.app.modelos.Tutor
import com.ochoschool.app.modelos.Usuario

public final class UsuarioServicio() {
    private var elUsu: Usuario? = null
    private var elAna: Analista? = null
    private var elEstu: Estudiante? = null
    private var elTutor: Tutor? = null
    private var redInstitucional: Boolean = true
    private var token: String? = null
    private var BASE_URL: String = "http:192.168.1.8:8080/ochoschool.apirest/" //URL para toda la app
    //private var BASE_URL: String = "http:192.168.34.142:8080/ochoschool.apirest/" //URL para toda la app
    //private var BASE_URL: String = "http:10.4.200.59:8080/ochoschool.apirest/" //URL para toda la app

    companion object {
        lateinit var instance: UsuarioServicio
        fun getUsuarioServicio(): UsuarioServicio {
            if (!::instance.isInitialized) {
                instance = UsuarioServicio()
            }
            return instance
        }
    }

    public fun setUsuario(unUsu: Usuario?) {
        this.elUsu = unUsu
    }

    public fun getUsuario(): Usuario {
        return elUsu ?: throw IllegalStateException("El usuario no ha sido inicializado")
    }

    public fun getAnalista(): Analista{
        return elAna ?: throw IllegalStateException("El Analista no ha sido inicializado")
    }
    public fun setAnalista(unAnalis: Analista?) {
        this.elAna = unAnalis
    }

    public fun getEstudiante(): Estudiante{
        return elEstu ?: throw IllegalStateException("El Estudiante no ha sido inicializado")
    }
    public fun setEstudiante(unStudent: Estudiante?) {
        this.elEstu = unStudent
    }
    public fun getTutor(): Tutor{
        return elTutor ?: throw IllegalStateException("El Tutor no ha sido inicializado")
    }
    public fun setTutor(unTutor: Tutor?) {
        this.elTutor = unTutor
    }

    public fun setBaseURL(url: String) {
        this.BASE_URL = url
    }
    public fun getBaseURL(): String {
        return BASE_URL
    }

    public fun setToken(token: String) {
        this.token = token
    }
    public fun getToken(): String? {
        return token
    }

    public fun setRedInsti(redInsti: Boolean) {
        this.redInstitucional = redInsti
    }

    public fun getRedInsti(): Boolean {
        return redInstitucional
    }


    fun main() {
        // Inicializa la instancia antes de acceder a ella
        instance = UsuarioServicio()

        // Luego puedes acceder a getUsuarioServicio sin errores
        val usuarioServicio = UsuarioServicio.getUsuarioServicio()
    }



}//fin clase