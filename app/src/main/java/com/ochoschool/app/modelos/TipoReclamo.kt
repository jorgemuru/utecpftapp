package com.ochoschool.app.modelos

class TipoReclamo (
    val idTipoReclamo: Long,
    val descripcion: String
) {
    override fun toString(): String {
        return descripcion
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as TipoReclamo

        // Personaliza la lógica de comparación según los campos que definen la igualdad
        return idTipoReclamo == other.idTipoReclamo && descripcion == other.descripcion
    }
}//fin clase