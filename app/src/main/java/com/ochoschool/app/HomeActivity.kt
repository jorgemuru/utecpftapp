@file:Suppress("DEPRECATION")

package com.ochoschool.app

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.ochoschool.app.servicios.UsuarioServicio
import com.ochoschool.app.ui.configuracion.ConfigFragment
import com.ochoschool.app.ui.eventos.AsistenciaEventosFragment
import com.ochoschool.app.ui.eventos.ListaEventosFragment
import com.ochoschool.app.ui.home.HomeFragment
import com.ochoschool.app.ui.justificaciones.AltaJustificacionFragment
import com.ochoschool.app.ui.justificaciones.ListaJustificacionesFragment
import com.ochoschool.app.ui.reclamos.AltaReclamoFragment
import com.ochoschool.app.ui.reclamos.ListaReclamosFragment
import com.ochoschool.app.ui.reclamos.RegistrarReclamoFragment
import com.ochoschool.app.ui.usuarios.UsuariosFragment

class HomeActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener{

    private lateinit var drawer: DrawerLayout
    private lateinit var toggle: ActionBarDrawerToggle
    //Traigo el usuario logueado
    private val usuarioServicio = UsuarioServicio.getUsuarioServicio()
    private val usuario = usuarioServicio.getUsuario()

    @SuppressLint("WrongViewCast")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val toolbar: Toolbar = findViewById(R.id.toolbar_main)
        setSupportActionBar(toolbar)

        drawer = findViewById(R.id.drawer_Layout)

        toggle = ActionBarDrawerToggle(this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close)
        drawer.addDrawerListener(toggle)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeButtonEnabled(true)

        if(savedInstanceState == null) {
            supportFragmentManager.beginTransaction().replace(R.id.home_contenedor, HomeFragment())
                .commit()
        }

        //Para "escuchar" las opciones del menu
        val navigationView: NavigationView = findViewById(R.id.nav_view)
        val tituloHeader: TextView = navigationView.getHeaderView(0).findViewById(R.id.nav_header_titulo)
        val subTituloHeader: TextView = navigationView.getHeaderView(0).findViewById(R.id.nav_header_subtitulo)

        navigationView.setNavigationItemSelectedListener(this)

        when(usuario.tipo_usuario){
            "ANALISTA" -> {
                navigationView.menu.findItem(R.id.nav_item_alta_reclamo).isVisible = false
                navigationView.menu.findItem(R.id.nav_gestion_justificaciones).isVisible = false
            }
            "ESTUDIANTE" -> {
                navigationView.menu.findItem(R.id.nav_item_registrar_reclamo).isVisible = false
            }
            "TUTOR" -> {
                navigationView.menu.findItem(R.id.nav_gestion_reclamos).isVisible = false
                navigationView.menu.findItem(R.id.nav_gestion_justificaciones).isVisible = false
            }
            else -> {
                // Vista por defecto
                navigationView.menu.findItem(R.id.nav_gestion_eventos).isVisible = false
                navigationView.menu.findItem(R.id.nav_gestion_reclamos).isVisible = false
                navigationView.menu.findItem(R.id.nav_gestion_justificaciones).isVisible = false
            }
        }
        tituloHeader.setText("${usuario.primer_apellido}, ${usuario.primer_nombre}")
        subTituloHeader.setText("${usuario.tipo_usuario} (${usuario.usuario})")

    }//onCreate

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.nav_item_usuarios -> supportFragmentManager.beginTransaction().replace(R.id.home_contenedor, UsuariosFragment())
                .commit()
            R.id.nav_item_asistencia_evento -> supportFragmentManager.beginTransaction().replace(R.id.home_contenedor, AsistenciaEventosFragment())
                .commit()
            R.id.nav_item_lista_eventos -> supportFragmentManager.beginTransaction().replace(R.id.home_contenedor, ListaEventosFragment())
                .commit()
            R.id.nav_item_alta_reclamo -> supportFragmentManager.beginTransaction().replace(R.id.home_contenedor, AltaReclamoFragment())
                .commit()
            R.id.nav_item_registrar_reclamo -> supportFragmentManager.beginTransaction().replace(R.id.home_contenedor, RegistrarReclamoFragment())
                .commit()
            R.id.nav_item_lista_reclamos -> supportFragmentManager.beginTransaction().replace(R.id.home_contenedor, ListaReclamosFragment())
                .commit()
            R.id.nav_item_lista_justificaciones -> supportFragmentManager.beginTransaction().replace(R.id.home_contenedor, ListaJustificacionesFragment())
                .commit()
            R.id.nav_item_alta_justificacion -> supportFragmentManager.beginTransaction().replace(R.id.home_contenedor, AltaJustificacionFragment())
                .commit()
            R.id.nav_item_conf -> supportFragmentManager.beginTransaction().replace(R.id.home_contenedor, ConfigFragment())
                .commit()
            R.id.nav_item_logout -> logout()
        }
        drawer.closeDrawer(GravityCompat.START)
        return true
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        toggle.syncState()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        toggle.onConfigurationChanged(newConfig)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if(toggle.onOptionsItemSelected(item)){
            return true
        }
        return super.onOptionsItemSelected(item)
    }
    private fun logout(){
        val i: Intent = Intent(this, MainActivity::class.java)
        startActivity(i)
        finish()
    }
}//fin clase
