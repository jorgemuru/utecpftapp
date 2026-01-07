package com.ochoschool.app.modelos

import java.time.LocalDateTime

class Reclamo(
    val idReclamo: Long?,
    val titulo: String,
    val descripcion: String,
    val fechaHora: String,
    val evento: Evento,
    val estudiante: Estudiante,
    val estado: Estado,
    val tipoReclamo: TipoReclamo
) {
}//fin clase