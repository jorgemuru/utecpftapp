package com.ochoschool.app.modelos

class EstadoEvento (
    val idEstadoEvento: Long,
    val descripcion: String
) {
    override fun toString(): String {
        return descripcion
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as EstadoEvento

        // Personaliza la lógica de comparación según los campos que definen la igualdad
        return idEstadoEvento == other.idEstadoEvento && descripcion == other.descripcion
    }
}//fin clase
