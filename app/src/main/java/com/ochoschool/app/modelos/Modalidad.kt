package com.ochoschool.app.modelos

class Modalidad(
    val idModalidad: Long,
    val descripcion: String
) {
    override fun toString(): String {
        return descripcion
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Modalidad

        // Personaliza la lógica de comparación según los campos que definen la igualdad
        return idModalidad == other.idModalidad && descripcion == other.descripcion
    }
}//fin clase