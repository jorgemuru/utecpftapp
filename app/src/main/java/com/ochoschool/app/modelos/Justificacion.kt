package com.ochoschool.app.modelos

class Justificacion(
    val idJustificacion: Long?,
    val detalle: String,
    val fechaHora: String,
    val convocadoEvento: ConvocadoEvento,
    val estado: Estado,
    val archivoAdjunto: ByteArray?
) {
}//fin clase