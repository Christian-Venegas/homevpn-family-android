package com.homevpn.familia.ui.login

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.homevpn.familia.R
import com.homevpn.familia.data.api.ApiClient
import com.homevpn.familia.data.repository.AuthRepository
import com.homevpn.familia.data.repository.ResultadoEstadoUsuario
import com.homevpn.familia.data.repository.ResultadoLogin
import com.homevpn.familia.data.repository.UsuarioRepository
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.ui.admin.AdminPrincipalActivity
import com.homevpn.familia.ui.estado.EstadoUsuarioActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etNombreUsuario: EditText
    private lateinit var etContrasena: EditText
    private lateinit var btnIniciarSesion: Button
    private lateinit var progressLogin: ProgressBar
    private lateinit var tvMensajeLogin: TextView

    private lateinit var sessionManager: SessionManager
    private lateinit var authRepository: AuthRepository
    private lateinit var usuarioRepository: UsuarioRepository

    private var operacionEnCurso: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        ApiClient.inicializar(applicationContext)

        sessionManager = SessionManager(applicationContext)
        authRepository = AuthRepository(ApiClient.homeVpnApi)
        usuarioRepository = UsuarioRepository(ApiClient.homeVpnApi)

        inicializarVistas()
        configurarEventos()
        validarSesionGuardada()
    }

    private fun inicializarVistas() {
        etNombreUsuario = findViewById(R.id.etNombreUsuario)
        etContrasena = findViewById(R.id.etContrasena)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        progressLogin = findViewById(R.id.progressLogin)
        tvMensajeLogin = findViewById(R.id.tvMensajeLogin)
    }

    private fun configurarEventos() {
        btnIniciarSesion.setOnClickListener {
            iniciarSesion()
        }
    }

    private fun validarSesionGuardada() {
        if (!sessionManager.haySesionActiva()) {
            mostrarMensaje("", false)
            return
        }

        val rolGuardado = sessionManager.obtenerRol()

        if (esRolAdmin(rolGuardado)) {
            abrirPantallaAdmin()
            return
        }

        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true

        cambiarEstadoCarga(true)
        mostrarMensaje("Validando sesion guardada...", false)

        lifecycleScope.launch {
            val resultado = usuarioRepository.obtenerEstadoUsuario()

            cambiarEstadoCarga(false)
            operacionEnCurso = false

            if (resultado is ResultadoEstadoUsuario.Exito) {
                abrirPantallaEstado()
                return@launch
            }

            if (resultado is ResultadoEstadoUsuario.NoAutorizado) {
                sessionManager.cerrarSesion()
                mostrarMensaje("Tu sesion expiro. Inicia sesion nuevamente.", true)
                return@launch
            }

            if (resultado is ResultadoEstadoUsuario.Error) {
                mostrarMensaje(
                    "No se pudo validar la sesion. Puedes iniciar sesion nuevamente.",
                    true
                )
            }
        }
    }

    private fun iniciarSesion() {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true

        val nombreUsuario = etNombreUsuario.text.toString().trim()
        val contrasena = etContrasena.text.toString().trim()

        if (nombreUsuario.isBlank()) {
            operacionEnCurso = false
            mostrarMensaje("Ingresa tu usuario", true)
            return
        }

        if (contrasena.isBlank()) {
            operacionEnCurso = false
            mostrarMensaje("Ingresa tu contrasena", true)
            return
        }

        cambiarEstadoCarga(true)
        mostrarMensaje("", false)

        lifecycleScope.launch {
            val resultadoLogin = authRepository.login(
                nombreUsuario = nombreUsuario,
                contrasena = contrasena
            )

            cambiarEstadoCarga(false)
            operacionEnCurso = false

            if (resultadoLogin is ResultadoLogin.Exito) {
                val datosLogin = resultadoLogin.datos

                val token = datosLogin.token ?: ""
                val usuario = datosLogin.nombreUsuario ?: ""
                val rol = datosLogin.rol ?: ""
                val estado = datosLogin.estado ?: ""

                sessionManager.guardarSesion(
                    token = token,
                    nombreUsuario = usuario,
                    rol = rol,
                    estado = estado
                )

                Toast.makeText(
                    this@LoginActivity,
                    "Bienvenido $usuario",
                    Toast.LENGTH_LONG
                ).show()

                abrirPantallaSegunRol(rol)
                return@launch
            }

            if (resultadoLogin is ResultadoLogin.Error) {
                mostrarMensaje(resultadoLogin.mensaje, true)

                Toast.makeText(
                    this@LoginActivity,
                    resultadoLogin.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun abrirPantallaSegunRol(rol: String?) {
        if (esRolAdmin(rol)) {
            abrirPantallaAdmin()
            return
        }

        abrirPantallaEstado()
    }

    private fun esRolAdmin(rol: String?): Boolean {
        return rol.equals("ADMIN", ignoreCase = true) ||
                rol.equals("ROLE_ADMIN", ignoreCase = true)
    }

    private fun abrirPantallaEstado() {
        val intent = Intent(this, EstadoUsuarioActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun abrirPantallaAdmin() {
        val intent = Intent(this, AdminPrincipalActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun cambiarEstadoCarga(cargando: Boolean) {
        if (cargando) {
            progressLogin.visibility = View.VISIBLE
            btnIniciarSesion.isEnabled = false
            etNombreUsuario.isEnabled = false
            etContrasena.isEnabled = false
        } else {
            progressLogin.visibility = View.GONE
            btnIniciarSesion.isEnabled = true
            etNombreUsuario.isEnabled = true
            etContrasena.isEnabled = true
        }
    }

    private fun mostrarMensaje(
        mensaje: String,
        esError: Boolean
    ) {
        tvMensajeLogin.text = mensaje

        if (esError) {
            tvMensajeLogin.setTextColor(Color.parseColor("#DC2626"))
        } else {
            tvMensajeLogin.setTextColor(Color.parseColor("#16A34A"))
        }
    }
}