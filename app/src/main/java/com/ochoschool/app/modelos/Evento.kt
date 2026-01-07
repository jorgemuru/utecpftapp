package com.ochoschool.app.modelos

import java.text.DateFormat


class Evento(
    val idEvento: Long,
    val titulo: String,
    val estadoEvento: EstadoEvento,
    val tipo: TipoEvento,
    val fechaHoraInicio: String,
    val fechaHoraFin: String,
    val modalidad: Modalidad,
    val itr: Itr,
    val locacion: String,
    val activo: Char,
    val habilitado: Char,
    val tutores: ArrayList<Tutor>
) {
    override fun toString(): String {
        return titulo
    }
}