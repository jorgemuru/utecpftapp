package com.ochoschool.app.modelos

class Area(
    val idArea: Long,
    val descripcion: String
){
    override fun toString(): String {
        return descripcion
    }
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Area

        // Personaliza la lógica de comparación según los campos que definen la igualdad
        return idArea == other.idArea && descripcion == other.descripcion
    }
}