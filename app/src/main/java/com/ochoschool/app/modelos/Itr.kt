package com.ochoschool.app.modelos

class Itr(
    val idItr: Long,
    val departamento: Departamento,
    val nombre: String,
    val activo: Char
) {
    override fun toString(): String {
        return nombre
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Itr

        // Personaliza la lógica de comparación según los campos que definen la igualdad
        return idItr == other.idItr && departamento == other.departamento && nombre == other.nombre
    }

}