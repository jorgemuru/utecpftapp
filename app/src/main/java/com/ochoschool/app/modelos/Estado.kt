package com.ochoschool.app.modelos

class Estado(
    val idEstado: Long,
    val descripcion: String,
    val activo: String
) {
    override fun toString(): String {
        return descripcion
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Estado

        // Personaliza la lógica de comparación según los campos que definen la igualdad
        return idEstado == other.idEstado && descripcion == other.descripcion
    }
}//fin clase