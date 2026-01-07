package com.ochoschool.app.modelos

class Departamento(
    val idDepartamento: Long,
    val nombre: String
){
    override fun toString(): String {
        return nombre
    }
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Departamento

        // Personaliza la lógica de comparación según los campos que definen la igualdad
        return idDepartamento == other.idDepartamento && nombre == other.nombre
    }
}//fin clase
