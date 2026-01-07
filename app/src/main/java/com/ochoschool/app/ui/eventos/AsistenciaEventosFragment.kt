package com.ochoschool.app.ui.eventos

import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import com.google.android.material.textfield.TextInputEditText
import com.ochoschool.app.R
import com.ochoschool.app.modelos.Analista
import com.ochoschool.app.modelos.ConvocadoEvento
import com.ochoschool.app.modelos.Estudiante
import com.ochoschool.app.modelos.Evento
import com.ochoschool.app.modelos.Reclamo
import com.ochoschool.app.modelos.Tutor
import com.ochoschool.app.servicios.ApiServicios
import com.ochoschool.app.servicios.UsuarioServicio
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDateTime
import kotlin.properties.Delegates

class AsistenciaEventosFragment : Fragment() {
    private var usuarioServicio = UsuarioServicio.getUsuarioServicio()
    //private var elAnalista: Analista? = usuarioServicio.getAnalista()
    //private var elEstudiante: Estudiante? = usuarioServicio.getEstudiante()
    //private var elTutor: Tutor? = usuarioServicio.getTutor()
    private var tipoUsuario: String = usuarioServicio.getUsuario().tipo_usuario

    private lateinit var btnGenerarToken: Button
    private lateinit var btnPasarLista: Button
    private lateinit var btnPresente: Button
    private lateinit var txtMsjs: TextView
    private lateinit var txt_debugg: String

    private var eventos: List<Evento>? = null
    private var listaConvocados: List<ConvocadoEvento>? = null
    private var eventosUsuario: MutableList<Evento> = mutableListOf()

    private val BASE_URL:String = usuarioServicio.getBaseURL()
    private val redInsti:Boolean = usuarioServicio.getRedInsti()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_asistencia_evento, container, false)

        btnGenerarToken = view.findViewById(R.id.btn_Asistencia_generar_token)
        btnPasarLista = view.findViewById(R.id.btn_asistencia_pasarLista)
        btnPresente = view.findViewById(R.id.btn_asistencia_presente)
        txtMsjs = view.findViewById(R.id.txt_Msjs_Asistencia_Evento)
        var clic: Int = 0

        when (tipoUsuario) {
            "ANALISTA" -> {
                btnGenerarToken.visibility = View.VISIBLE
                btnPasarLista.visibility = View.VISIBLE
                //Toast.makeText(this@MainActivity,"Entraste al WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
            }
            "ESTUDIANTE" -> {
                if(redInsti){
                    btnPresente.visibility = View.VISIBLE
                }else{
                    txtMsjs.text = "Debe conectarse a la red academica"
                }
                //Toast.makeText(this@MainActivity,"Entraste al WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
            }
            "TUTOR" -> {
                btnGenerarToken.visibility = View.VISIBLE
                btnPasarLista.visibility = View.VISIBLE
                //Toast.makeText(this@MainActivity,"Entraste al WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
            }
            else -> {
                btnGenerarToken.visibility = View.GONE
                btnPasarLista.visibility = View.GONE
                btnPresente.visibility = View.GONE
                txtMsjs.text = "Error al determinar el Tipo de Usuario"
                //Toast.makeText(this@MainActivity,"Entraste al default del WHEN de $tipoUsuario", Toast.LENGTH_LONG).show()
            }
        }

        //Generar Token
        btnGenerarToken.setOnClickListener {
            clic = clic + 1
            txtMsjs.text = "ABC$clic"
        }//btnGenerarToken

        //Generar Pasar Lista
        btnPasarLista.setOnClickListener {
            Toast.makeText(requireContext(),"Listado generado correctamente", Toast.LENGTH_SHORT).show()
        }//btnPasarLista

        //Generar Presente
        btnPresente.setOnClickListener {

            //Genero la ventana de dialogo para la modificacion
            val builder = AlertDialog.Builder(view.context)
            builder.setTitle("Registrar Asistencia")

            // Inflar el diseño del AlertDialog personalizado
            val dialogLayout = LayoutInflater.from(view.context).inflate(R.layout.dialogo_presente_asistencia, null)
            builder.setView(dialogLayout)

            val txtToken = dialogLayout.findViewById<EditText>(R.id.txtIE_Token_PteAsistencia)

            builder.setPositiveButton("Guardar") { dialog, _ ->
                val miToken = txtToken.text.toString()
                txtMsjs.text = "Asistencia registrada correctamente con el TOKEN: $miToken"

            }//fin flujo btnGuardar del dialogo

            builder.setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }//btnCanelar del dialogo

            val dialog = builder.create()
            dialog.show()

        }//btnPresente

        return view

    }//fin oncreate
}//fin clase