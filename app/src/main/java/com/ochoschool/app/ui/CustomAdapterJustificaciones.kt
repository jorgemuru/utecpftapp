package com.ochoschool.app.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.app.ActivityCompat.startActivityForResult
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.GsonBuilder
import com.ochoschool.app.R
import com.ochoschool.app.modelos.Base64ToByteArrayAdapter
import com.ochoschool.app.modelos.Justificacion
import com.ochoschool.app.servicios.ApiServicios
import com.ochoschool.app.servicios.UsuarioServicio
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.jar.Manifest

class CustomAdapterJustificaciones(private val pJustif: List<Justificacion>): RecyclerView.Adapter<CustomAdapterJustificaciones.ViewHolder>() {
    var usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private var BASE_URL : String = usuarioServicio.getBaseURL()
    private var justificaciones: MutableList<Justificacion> = pJustif.toMutableList()
    private var REQUEST_CODE_PERMISSION_STORAGE = 100
    private var REQUEST_CODE_PICK_IMAGE = 101
    private var archivoAdjunto: ByteArray? = null
    private val REQUEST_IMAGE_CAPTURE = 1
    private val REQUEST_IMAGE_PICK = 2


    override fun onCreateViewHolder(viewGroup: ViewGroup, i: Int): ViewHolder {
        val v = LayoutInflater.from(viewGroup.context).inflate(R.layout.card_layout_justificacion, viewGroup, false)
        return ViewHolder(v)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(viewHolder: ViewHolder, i: Int) {
        val justificacion = justificaciones[i]
        viewHolder.bind(justificacion)
    }

    override fun getItemCount(): Int {
        return justificaciones.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private var itemTitulo: TextView = itemView.findViewById(R.id.txt_card_justificacion_evento)
        private var itemDetalle: TextView = itemView.findViewById(R.id.txt_card_justificacion_detalle)
        private var itemFecha: TextView = itemView.findViewById(R.id.txt_card_justificacion_fecha)
        private var btnEditar: ImageButton = itemView.findViewById(R.id.btn_modificar_justificacion)
        private var btnEliminar: ImageButton = itemView.findViewById(R.id.btn_eliminar_justificacion)
        private var nuevoArchivo: ByteArray? = null
        private var archivoModificado: Boolean = false
        private val REQUEST_IMAGE_PICK = 101

        private val imagePickerLauncher = null
/*            (itemView.context as Activity).registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val data = result.data
                    val imageUri = data?.data
                    if (imageUri != null) {
                        val imageBitmap =
                            MediaStore.Images.Media.getBitmap(itemView.context.contentResolver, imageUri)
                        val stream = ByteArrayOutputStream()
                        imageBitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
                        archivoAdjunto = stream.toByteArray()
                        archivoModificado = true
                        Toast.makeText(itemView.context, "El archivo se subió correctamente", Toast.LENGTH_SHORT).show()
                    }
                }
            }*/

        @RequiresApi(Build.VERSION_CODES.O)
        @SuppressLint("MissingInflatedId")
        fun bind(justificacion: Justificacion) {
            itemTitulo.text = justificacion.convocadoEvento.convocatoriaEvento.evento.toString()
            itemDetalle.text = justificacion.detalle
            itemFecha.text = convertirFechaStringLegible(justificacion.fechaHora ?: "0000-00-00")

            btnEditar.setOnClickListener {
                val builder = AlertDialog.Builder(itemView.context)
                builder.setTitle("Editar Justificación")

                val dialogLayout = LayoutInflater.from(itemView.context)
                    .inflate(R.layout.dialogo_editar_justificacion, null)
                builder.setView(dialogLayout)

                val txtDetalleEdit = dialogLayout.findViewById<EditText>(R.id.txtIE_EditJustifica_Detalle)
                txtDetalleEdit.setText(justificacion.detalle)

                val btnSubirArchivo: Button = dialogLayout.findViewById(R.id.btn_edit_justif_subir_certificado)

                btnSubirArchivo.setOnClickListener {
                    selectPicture()
                }

                builder.setPositiveButton("Guardar") { dialog, _ ->
                    val nuevoDetalle = txtDetalleEdit.text.toString()
                    val fechaHoy = LocalDateTime.now()
                    val fechaHoraActual = convertirFechaAString(fechaHoy)

                    nuevoArchivo = if (archivoModificado) nuevoArchivo else justificacion.archivoAdjunto

                    if (nuevoDetalle.isNotEmpty() && nuevoArchivo != null) {
                        val newJustifica = Justificacion(
                            idJustificacion = justificacion.idJustificacion,
                            detalle = nuevoDetalle,
                            fechaHora = fechaHoraActual,
                            convocadoEvento = justificacion.convocadoEvento,
                            estado = justificacion.estado,
                            archivoAdjunto = nuevoArchivo!!
                        )

                        guardarJustificacion(newJustifica, dialog)
                    } else {
                        Toast.makeText(itemView.context, "Debe completar todos los datos", Toast.LENGTH_SHORT).show()
                    }
                }

                builder.setNegativeButton("Cancelar") { dialog, _ -> dialog.dismiss() }

                val dialog = builder.create()
                dialog.show()
            }//btnEditar

            // Configuración de visibilidad según estado
            if (!justificacion.estado.descripcion.equals("INGRESADO")) {
                btnEditar.visibility = View.INVISIBLE
                btnEliminar.visibility = View.INVISIBLE
            } else {
                btnEliminar.visibility = View.VISIBLE
            }

            // Configuración del btnEliminar
            btnEliminar.setOnClickListener {
                eliminarJustificacion(justificacion)
            }

        }//bind

        private fun eliminarJustificacion(justificacion: Justificacion) {
            val builder = AlertDialog.Builder(itemView.context)
            builder.setTitle("Confirmación")
            builder.setMessage("¿Estás seguro que deseas eliminar esta justificación?")

            builder.setPositiveButton("Sí") { dialog, _ ->
                val retrofit = Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()

                val apiService = retrofit.create(ApiServicios::class.java)
                val call = apiService.eliminarJustificacion(token = "Bearer ${usuarioServicio.getToken()!!}", justificacion.idJustificacion!!)

                call.enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        if (response.isSuccessful) {
                            val position = justificaciones.indexOf(justificacion)
                            (justificaciones as MutableList).removeAt(position)
                            notifyItemRemoved(position)

                            Toast.makeText(
                                itemView.context,
                                "Justificación eliminada correctamente",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                itemView.context,
                                "Error al eliminar la justificación: ${response.message()}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(
                            itemView.context,
                            "Error al conectar con el servidor: ${t.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })

                dialog.dismiss()
            }

            builder.setNegativeButton("No") { dialog, _ -> dialog.dismiss() }
            val dialog = builder.create()
            dialog.show()

        }//eliminarJustificacion

        private fun selectPicture() {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            intent.type = "image/*"
            //imagePickerLauncher.launch(intent)
        }
/*        fun handleImageResult(requestCode: Int, resultCode: Int, data: Intent?) {
            if (resultCode == Activity.RESULT_OK && requestCode == REQUEST_IMAGE_PICK) {
                val imageUri = data?.data
                val imageBitmap =
                    MediaStore.Images.Media.getBitmap(itemView.context.contentResolver, imageUri)
                val stream = ByteArrayOutputStream()
                imageBitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
                archivoAdjunto = stream.toByteArray()
                archivoModificado = true
                Toast.makeText(itemView.context, "Imagen cargada correctamente", Toast.LENGTH_SHORT).show()
            }
        }*/

        private fun guardarJustificacion(newJustifica: Justificacion, dialog: DialogInterface) {
            val gson = GsonBuilder()
                .registerTypeAdapter(ByteArray::class.java, Base64ToByteArrayAdapter())
                .create()

            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()

            val apiService = retrofit.create(ApiServicios::class.java)
            val call = apiService.guardarJustificacion(
                token = "Bearer ${usuarioServicio.getToken()!!}",
                justificacion = newJustifica
            )

            call.enqueue(object : Callback<Justificacion> {
                override fun onResponse(call: Call<Justificacion>, response: Response<Justificacion>) {
                    if (response.isSuccessful) {
                        val position = justificaciones.indexOfFirst { it.idJustificacion == newJustifica.idJustificacion }
                        justificaciones[position] = newJustifica
                        bindingAdapter?.notifyItemChanged(position)

                        Toast.makeText(itemView.context, "Justificación modificada correctamente", Toast.LENGTH_LONG).show()
                        dialog.dismiss()
                    } else {
                        Toast.makeText(itemView.context, "Error al guardar los cambios", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<Justificacion>, t: Throwable) {
                    Toast.makeText(itemView.context, "Error al conectar con el servidor", Toast.LENGTH_LONG).show()
                }
            })
        }//guardarJustificacion

    }//inner class


    //Manejo de Fechas ---------------------------------------

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertirFechaAString(unaFecha: LocalDateTime): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        return unaFecha.format(formatter)
    }

    fun convertirFechaAString(timestamp: Long): String {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fecha = Date(timestamp)
        return formato.format(fecha)
    }

    fun soloFechaString(fechaString: String): String {
        val fechaCortada = fechaString.substring(0, 10)
        return fechaCortada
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

}//fin clase