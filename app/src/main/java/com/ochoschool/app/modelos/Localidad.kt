package com.ochoschool.app.modelos

class Localidad(
    val idLocalidad: Long,
    val nombre: String,
    val departamento: Departamento
)
{
    override fun toString(): String {
        return nombre
    }
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Localidad

        // Personaliza la lógica de comparación según los campos que definen la igualdad
        return idLocalidad == other.idLocalidad && nombre == other.nombre && departamento == other.departamento
    }
}//fin clase
