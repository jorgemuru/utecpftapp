package com.ochoschool.app.modelos

class Genero(
    val idGenero: Long,
    val nombre: String
){
    override fun toString(): String {
        return nombre
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Genero

        // Personaliza la lógica de comparación según los campos que definen la igualdad
        return idGenero == other.idGenero && nombre == other.nombre
    }

}//fin clase
