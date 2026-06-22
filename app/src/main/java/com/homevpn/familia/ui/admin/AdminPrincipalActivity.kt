package com.homevpn.familia.ui.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.homevpn.familia.R
import com.homevpn.familia.data.api.ApiClient
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.util.NavegacionSesion

import android.app.AlertDialog

class AdminPrincipalActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    private lateinit var btnDispositivosPendientes: Button
    private lateinit var btnTodosDispositivos: Button
    private lateinit var btnSesionesVpn: Button
    private lateinit var btnUsuarios: Button
    private lateinit var btnCrearUsuario: Button
    private lateinit var btnCerrarSesionAdmin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_admin_principal)

        ApiClient.inicializar(applicationContext)

        sessionManager = SessionManager(applicationContext)

        inicializarVistas()
        configurarEventos()
    }

    private fun inicializarVistas() {
        btnDispositivosPendientes = findViewById(R.id.btnDispositivosPendientes)
        btnTodosDispositivos = findViewById(R.id.btnTodosDispositivos)
        btnSesionesVpn = findViewById(R.id.btnSesionesVpn)
        btnUsuarios = findViewById(R.id.btnUsuarios)
        btnCrearUsuario = findViewById(R.id.btnCrearUsuario)
        btnCerrarSesionAdmin = findViewById(R.id.btnCerrarSesionAdmin)
    }

    private fun configurarEventos() {
        btnDispositivosPendientes.setOnClickListener {
            abrirDispositivosPendientes()
        }

        btnTodosDispositivos.setOnClickListener {
            abrirTodosDispositivos()
        }

        btnSesionesVpn.setOnClickListener {
            abrirSesionesVpn()
        }

        btnUsuarios.setOnClickListener {
            abrirUsuarios()
        }

        btnCrearUsuario.setOnClickListener {
            abrirCrearUsuarioFamiliar()
        }

        btnCerrarSesionAdmin.setOnClickListener {
            confirmarCerrarSesion()
        }
    }

    private fun abrirDispositivosPendientes() {
        val intent = Intent(
            this,
            DispositivosPendientesAdminActivity::class.java
        )

        startActivity(intent)
    }

    private fun abrirTodosDispositivos() {
        val intent = Intent(
            this,
            TodosDispositivosAdminActivity::class.java
        )

        startActivity(intent)
    }

    private fun abrirSesionesVpn() {
        val intent = Intent(
            this,
            AdminSesionesVpnActivity::class.java
        )

        startActivity(intent)
    }

    private fun abrirUsuarios() {
        val intent = Intent(
            this,
            UsuariosAdminActivity::class.java
        )

        startActivity(intent)
    }

    private fun abrirCrearUsuarioFamiliar() {
        val intent = Intent(
            this,
            CrearUsuarioFamiliarAdminActivity::class.java
        )

        startActivity(intent)
    }

    private fun cerrarSesion() {
        NavegacionSesion.cerrarSesionYVolverAlLogin(
            activity = this,
            sessionManager = sessionManager
        )
    }

    private fun confirmarCerrarSesion() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar sesión")
            .setMessage("¿Deseas cerrar tu sesión de administrador?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Cerrar sesión") { _, _ ->
                cerrarSesion()
            }
            .show()
    }

}