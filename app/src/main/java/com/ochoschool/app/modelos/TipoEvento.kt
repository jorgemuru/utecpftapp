package com.ochoschool.app.modelos

class TipoEvento(
    val idTipoEvento: Long,
    val descripcion: String
) {
    override fun toString(): String {
        return descripcion
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as TipoEvento

        // Personaliza la lógica de comparación según los campos que definen la igualdad
        return idTipoEvento == other.idTipoEvento && descripcion == other.descripcion
    }
}//fin clase