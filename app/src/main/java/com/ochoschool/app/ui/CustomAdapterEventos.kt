package com.ochoschool.app.ui

import android.os.Build
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.ochoschool.app.R
import com.ochoschool.app.modelos.ConvocadoEvento
import com.ochoschool.app.modelos.ConvocatoriaEvento
import com.ochoschool.app.modelos.Estudiante
import com.ochoschool.app.modelos.Evento
import com.ochoschool.app.servicios.UsuarioServicio
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.Optional
import java.util.stream.Collectors

class CustomAdapterEventos(private val pEven: List<Evento>, private val pConvo: List<ConvocadoEvento>): RecyclerView.Adapter<CustomAdapterEventos.ViewHolder>() {
    var usuarioServicio = UsuarioServicio.getUsuarioServicio()

    @RequiresApi(Build.VERSION_CODES.O)
    var misEventos: List<Evento> =  filtrarEventos(pEven, pConvo)

    override fun onCreateViewHolder(viewGroup: ViewGroup, i: Int): ViewHolder {
        val v = LayoutInflater.from(viewGroup.context).inflate(R.layout.card_layout_evento, viewGroup, false)
        return ViewHolder(v)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(viewHolder: ViewHolder, i: Int) {

        val evento = misEventos[i]

        viewHolder.bind(evento)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getItemCount(): Int {
        return misEventos.size
    }
    inner class ViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
        private var itemTitulo: TextView = itemView.findViewById(R.id.txt_card_titulo_evento)
        private var itemFechaHoraInicio: TextView = itemView.findViewById(R.id.txt_card_fechahorainicio_evento)
        private var itemItr: TextView = itemView.findViewById(R.id.txt_card_itr_evento)
        //private var btnEliminar: ImageButton = itemView.findViewById(R.id.btn_eliminar_evento)
        private var btnVerEvento: ImageButton = itemView.findViewById(R.id.btn_ver_evento)

        @RequiresApi(Build.VERSION_CODES.O)
        fun bind(evento: Evento) {
            val fechaString : String = convertirFechaStringLegible(evento.fechaHoraInicio)
            //convertirFechaAString(convertirFechaStringALong())
            val horaString : String = convertirHoraStringLegible(evento.fechaHoraInicio)
            //convertirHoraAString(convertirFechaStringALong())

            if(usuarioServicio.getUsuario().tipo_usuario.equals("ESTUDIANTE") || usuarioServicio.getUsuario().tipo_usuario.equals("TUTOR")){
                //btnEliminar.visibility = View.INVISIBLE
            }

            itemTitulo.text = evento.titulo
            itemFechaHoraInicio.text = "$fechaString, $horaString"
            itemItr.text = evento.itr.nombre

            btnVerEvento.setOnClickListener {

                Toast.makeText(itemView.context, "Quisiste ver los detalles del Evento", Toast.LENGTH_LONG).show()

            }//btnVerEvento clic

        }//fin bind
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun filtrarEventos(losEven: List<Evento>, losConvo: List<ConvocadoEvento>): List<Evento> {
        val ahora = LocalDateTime.now()
        if(usuarioServicio.getUsuario().tipo_usuario.equals("ESTUDIANTE")){

            return losConvo.stream()
                .filter { convocado -> convocado.estudiante.idUsuario == usuarioServicio.getEstudiante().idUsuario }
                .map { convocado -> convocado.convocatoriaEvento.evento }
                .filter{evento ->
                    //val unaFecha = convertirFechaStringALocalDate(convertirFechaCompletaAString(convertirFechaStringALong(evento.fechaHoraInicio)))
                    val unaFecha = convertirFechaStringALocalDate(convertirFechaCompletaStringLegible(evento.fechaHoraInicio))
                    unaFecha >= ahora
                }
                .collect(Collectors.toList())
/*            if(losConvo.size == 0){

            }*/
        }else{
            return losEven
        }

    }//fin filtrarEventos

    @RequiresApi(Build.VERSION_CODES.O)
    fun aplicarFiltros(losConvocados: List<ConvocadoEvento>) : List<Evento>{
        val ahora = LocalDateTime.now()

        if(usuarioServicio.getUsuario().tipo_usuario.equals("ESTUDIANTE")){
/*            return losConvocados.stream()
                .map { convocado -> convocado.convocatoriaEvento.evento }
                .collect(Collectors.toList())*/
            return losConvocados.stream()
                .filter { convocado -> convocado.estudiante.idUsuario == usuarioServicio.getEstudiante().idUsuario }
                .map { convocado -> convocado.convocatoriaEvento.evento }
                .filter{evento ->
                    //val unaFecha = convertirFechaStringALocalDate(convertirFechaCompletaAString(convertirFechaStringALong(evento.fechaHoraInicio)))
                    val unaFecha = convertirFechaStringALocalDate(convertirFechaCompletaStringLegible(evento.fechaHoraInicio))
                    unaFecha >= ahora
                }
                .distinct()
                .collect(Collectors.toList())
        }

        return losConvocados.map { it.convocatoriaEvento.evento }.distinct()

    }//aplicarFiltros

    //---------------------------Manejo de fechas nuevo ----------------------------------------
    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaStringLegible(unaFecha:String) : String{
        val zonedDateTime = convertirStringAZonedDateTime(unaFecha)

        if (zonedDateTime != null) {
            // Formatear la fecha a "yyyy-MM-dd"
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            return zonedDateTime.format(formatter)
        }else{
            return "0000-00-00"
        }

    }//fin convertirFechaStringLegible()

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirHoraStringLegible(unaFecha: String): String {
        val zonedDateTime = convertirStringAZonedDateTime(unaFecha)

        return if (zonedDateTime != null) {
            // Formatear la hora a "HH:mm:ss"
            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            zonedDateTime.format(formatter)
        } else {
            "00:00" // Valor predeterminado si la conversión falla
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaCompletaStringLegible(unaFecha: String): String {
        val zonedDateTime = convertirStringAZonedDateTime(unaFecha)

        return if (zonedDateTime != null) {
            // Formatear la fecha y hora al formato "yyyy-MM-dd'T'HH:mm:ss"
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
            zonedDateTime.format(formatter)
        } else {
            "0000-00-00T00:00:00" // Valor predeterminado si la conversión falla
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun convertirStringAZonedDateTime(fechaString: String): ZonedDateTime? {
        val epochMilli = fechaString.toLongOrNull()

        if (epochMilli != null) {
            return ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault())
        } else {
            return ZonedDateTime.parse(fechaString)
        }

    }
    //----------------------------FIN manejo nuevo de fechas --------------------------------




    fun convertirFechaAString(timestamp: Long): String {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fecha = Date(timestamp)
        return formato.format(fecha)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaCompletaAString(fecha: Long): String {
        val formato = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())//
        val fecha = Date(fecha)

        return formato.format(fecha)

    }

    fun convertirHoraAString(timestamp: Long): String {
        val formato = SimpleDateFormat("HH:mm", Locale.getDefault())
        val fecha = Date(timestamp)
        return formato.format(fecha)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaStringALocalDate(fechaString: String): LocalDateTime {
        //val fechaCortada = fechaString.substring(0, 16)

        //Debug:
        //Log.e("LST-EVENTOS", "FechaHoraIni: " + fechaString)

        return LocalDateTime.parse(fechaString, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))//
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaStringALong(fecha: String): Long {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssX'['VV']'")
        val zonedDateTime = ZonedDateTime.parse(fecha, formatter)
        return zonedDateTime.toInstant().toEpochMilli()
    }

}//fin clase