package com.ochoschool.app.modelos

open class Usuario(
    val idUsuario: Long?,
    val documento: Int,
    val primer_nombre: String,
    val segundo_nombre: String,
    val primer_apellido: String,
    val segundo_apellido: String,
    val usuario: String,
    var clave: String,
    val fecha_nacimiento: String,
    val genero: Genero?,
    val departamento: Departamento,
    val localidad: Localidad,
    val itr: Itr,
    val telefono: String,
    val mail_institucional: String,
    val mail_personal: String,
    val activo: Char,
    val confirmado: Char,
    val tipo_usuario: String
) {
    // Constructor secundario sin el campo idUsuario
    constructor(
        documento: Int,
        primer_nombre: String,
        segundo_nombre: String,
        primer_apellido: String,
        segundo_apellido: String,
        usuario: String,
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
        tipo_usuario: String
    ) : this(
        null,
        documento,
        primer_nombre,
        segundo_nombre,
        primer_apellido,
        segundo_apellido,
        usuario,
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
    )
}

