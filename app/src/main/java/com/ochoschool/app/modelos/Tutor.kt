package com.ochoschool.app.modelos

import java.time.LocalDateTime

class Tutor : Usuario {
    val rol: Rol
    val area: Area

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
        rol: Rol,
        area: Area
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
        this.rol = rol
        this.area = area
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
        rol: Rol,
        area: Area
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
        this.rol = rol
        this.area = area
    }

}//fin clase