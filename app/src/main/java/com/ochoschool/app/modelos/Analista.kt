package com.ochoschool.app.modelos

class Analista : Usuario {

    val firmaDigital: String

    // Constructor primario con idUsuario
    constructor(
        idUsuario: Long,
        documento: Int,
        primer_nombre: String,
        segundo_nombre: String,
        primer_apellido: String,
        segundo_apellido: String,
        nombre_usuario: String,
        clave: String,
        fecha_nacimiento: String,
        genero: Genero?,
        departamento: Departamento,
        localidad: Localidad,
        itr: Itr,
        telefono: String,
        mail_institucional: String,
        mail_personal: String,
        activo: Char,
        confirmado: Char,
        tipo_usuario: String,
        firmaDigital: String
    ) : super(
        idUsuario,
        documento,
        primer_nombre,
        segundo_nombre,
        primer_apellido,
        segundo_apellido,
        nombre_usuario,
        clave,
        fecha_nacimiento,
        genero,
        departamento,
        localidad,
        itr,
        telefono,
        mail_institucional,
        mail_personal,
        activo,
        confirmado,
        tipo_usuario
    ) {
        this.firmaDigital = firmaDigital
    }
    constructor(
        documento: Int,
        primer_nombre: String,
        segundo_nombre: String,
        primer_apellido: String,
        segundo_apellido: String,
        nombre_usuario: String,
        clave: String,
        fecha_nacimiento: String,
        genero: Genero?,
        departamento: Departamento,
        localidad: Localidad,
        itr: Itr,
        telefono: String,
        mail_institucional: String,
        mail_personal: String,
        activo: Char,
        confirmado: Char,
        tipo_usuario: String,
        firmaDigital: String
    ) : super(
        documento,
        primer_nombre,
        segundo_nombre,
        primer_apellido,
        segundo_apellido,
        nombre_usuario,
        clave,
        fecha_nacimiento,
        genero,
        departamento,
        localidad,
        itr,
        telefono,
        mail_institucional,
        mail_personal,
        activo,
        confirmado,
        tipo_usuario
    ) {
        this.firmaDigital = firmaDigital
    }
}

