package com.ochoschool.app.modelos

class ConvocadoEvento (
    val idConvocadoEvento: Long?,
    val estudiante: Estudiante,
    val convocatoriaEvento: ConvocatoriaEvento,
    //val justificacion: Justificacion,
    val estadoAsistencia: String,
    val nota: Double,
    val registraAsistencia: String,
    val fechaHoraRegAsis: String,
    val token: String
) {
}//fin clase)