package com.homevpn.familia.ui.estado

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.homevpn.familia.R
import com.homevpn.familia.data.api.ApiClient
import com.homevpn.familia.data.model.DispositivoEstadoRespuesta
import com.homevpn.familia.data.model.EstadoUsuarioRespuesta
import com.homevpn.familia.data.repository.ResultadoEstadoUsuario
import com.homevpn.familia.data.repository.UsuarioRepository
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.ui.dispositivo.RegistrarDispositivoActivity
import com.homevpn.familia.ui.vpn.VpnPrincipalActivity
import com.homevpn.familia.util.NavegacionSesion
import kotlinx.coroutines.launch

import android.app.AlertDialog

class EstadoUsuarioActivity : AppCompatActivity() {

    private lateinit var tvNombreUsuario: TextView
    private lateinit var tvRolUsuario: TextView
    private lateinit var tvEstadoCuenta: TextView
    private lateinit var tvNombreDispositivo: TextView
    private lateinit var tvModeloDispositivo: TextView
    private lateinit var tvEstadoDispositivo: TextView
    private lateinit var tvIpVpn: TextView
    private lateinit var tvPuedeConectarVpn: TextView
    private lateinit var tvMensajeEstado: TextView

    private lateinit var progressEstado: ProgressBar

    private lateinit var btnActualizarEstado: Button
    private lateinit var btnContinuarVpn: Button
    private lateinit var btnCerrarSesion: Button
    private lateinit var btnRegistrarDispositivo: Button

    private lateinit var sessionManager: SessionManager
    private lateinit var usuarioRepository: UsuarioRepository

    private var puedeEntrarAVpn: Boolean = false
    private var primeraCarga: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_estado_usuario)

        ApiClient.inicializar(applicationContext)

        sessionManager = SessionManager(applicationContext)
        usuarioRepository = UsuarioRepository(ApiClient.homeVpnApi)

        inicializarVistas()
        configurarEventos()
        consultarEstadoUsuario()
    }

    override fun onResume() {
        super.onResume()

        if (primeraCarga) {
            primeraCarga = false
            return
        }

        consultarEstadoUsuario()
    }

    private fun inicializarVistas() {
        tvNombreUsuario = findViewById(R.id.tvNombreUsuario)
        tvRolUsuario = findViewById(R.id.tvRolUsuario)
        tvEstadoCuenta = findViewById(R.id.tvEstadoCuenta)
        tvNombreDispositivo = findViewById(R.id.tvNombreDispositivo)
        tvModeloDispositivo = findViewById(R.id.tvModeloDispositivo)
        tvEstadoDispositivo = findViewById(R.id.tvEstadoDispositivo)
        tvIpVpn = findViewById(R.id.tvIpVpn)
        tvPuedeConectarVpn = findViewById(R.id.tvPuedeConectarVpn)
        tvMensajeEstado = findViewById(R.id.tvMensajeEstado)

        progressEstado = findViewById(R.id.progressEstado)

        btnActualizarEstado = findViewById(R.id.btnActualizarEstado)
        btnContinuarVpn = findViewById(R.id.btnContinuarVpn)
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion)
        btnRegistrarDispositivo = findViewById(R.id.btnRegistrarDispositivo)
    }

    private fun configurarEventos() {
        btnActualizarEstado.setOnClickListener {
            consultarEstadoUsuario()
        }

        btnContinuarVpn.setOnClickListener {
            abrirPantallaVpn()
        }

        btnCerrarSesion.setOnClickListener {
            confirmarCerrarSesion()
        }


        btnRegistrarDispositivo.setOnClickListener {
            abrirRegistroDispositivo()
        }
    }

    private fun abrirRegistroDispositivo() {
        val intent = Intent(
            this,
            RegistrarDispositivoActivity::class.java
        )

        startActivity(intent)
    }

    private fun consultarEstadoUsuario() {
        cambiarEstadoCarga(true)
        mostrarMensaje("Consultando estado...", false)

        lifecycleScope.launch {
            val resultado = usuarioRepository.obtenerEstadoUsuario()

            cambiarEstadoCarga(false)

            if (resultado is ResultadoEstadoUsuario.Exito) {
                mostrarEstado(resultado.datos)
                return@launch
            }

            if (resultado is ResultadoEstadoUsuario.NoAutorizado) {
                cerrarSesionPorTokenInvalido(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoEstadoUsuario.Error) {
                puedeEntrarAVpn = false
                btnContinuarVpn.isEnabled = false
                mostrarMensaje(resultado.mensaje, true)
            }
        }
    }

    private fun mostrarEstado(
        estadoUsuario: EstadoUsuarioRespuesta
    ) {
        val usuario = estadoUsuario.usuario
        val dispositivo = estadoUsuario.dispositivos.firstOrNull()

        tvNombreUsuario.text = "Usuario: ${usuario?.nombreUsuario ?: "-"}"
        tvRolUsuario.text = "Tipo de cuenta: ${convertirRolVisible(usuario?.rol)}"
        tvEstadoCuenta.text = "Estado: ${convertirEstadoCuentaVisible(usuario?.estado)}"

        mostrarDispositivo(dispositivo)

        val puedeConectarVpn = estadoUsuario.puedeConectarVpn == true
        val puedeRegistrarDispositivo = estadoUsuario.puedeRegistrarDispositivo == true
        val tieneDispositivoAprobado = estadoUsuario.tieneDispositivoAprobado == true

        if (puedeConectarVpn) {
            puedeEntrarAVpn = true
            tvPuedeConectarVpn.text = "Puede conectarse a la red: Sí"
            btnContinuarVpn.isEnabled = true

            mostrarMensaje(
                "Tu cuenta y dispositivo están listos para conectarse a la red.",
                false
            )

            return
        }

        puedeEntrarAVpn = false
        btnContinuarVpn.isEnabled = false
        tvPuedeConectarVpn.text = "Puede conectarse a la red: No"

        if (puedeRegistrarDispositivo) {
            mostrarMensaje("Debes registrar este dispositivo.", true)
            return
        }

        if (!tieneDispositivoAprobado) {
            mostrarMensaje(
                "Tu dispositivo aún no está aprobado por el administrador.",
                true
            )
            return
        }

        mostrarMensaje(
            estadoUsuario.mensaje ?: "Estado consultado correctamente.",
            false
        )
    }

    private fun mostrarDispositivo(
        dispositivo: DispositivoEstadoRespuesta?
    ) {
        if (dispositivo == null) {
            tvNombreDispositivo.text = "Dispositivo: No registrado"
            tvModeloDispositivo.text = "Modelo: -"
            tvEstadoDispositivo.text = "Estado dispositivo: -"
            tvIpVpn.text = "IP de red: -"
            return
        }

        tvNombreDispositivo.text =
            "Dispositivo: ${dispositivo.nombreDispositivo ?: "-"}"

        tvModeloDispositivo.text =
            "Modelo: ${dispositivo.modeloDispositivo ?: "-"}"

        tvEstadoDispositivo.text =
            "Estado dispositivo: ${convertirEstadoDispositivoVisible(dispositivo.estado)}"

        tvIpVpn.text =
            "IP de red: ${dispositivo.ipVpn ?: "-"}"
    }

    private fun abrirPantallaVpn() {
        if (!puedeEntrarAVpn) {
            Toast.makeText(
                this,
                "Tu dispositivo aún no está listo para usar la red.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val intent = Intent(this, VpnPrincipalActivity::class.java)
        startActivity(intent)
    }

    private fun cambiarEstadoCarga(
        cargando: Boolean
    ) {
        if (cargando) {
            progressEstado.visibility = View.VISIBLE
            btnActualizarEstado.isEnabled = false
            btnContinuarVpn.isEnabled = false
        } else {
            progressEstado.visibility = View.GONE
            btnActualizarEstado.isEnabled = true
            btnContinuarVpn.isEnabled = puedeEntrarAVpn
        }
    }

    private fun mostrarMensaje(
        mensaje: String,
        esError: Boolean
    ) {
        tvMensajeEstado.text = mensaje

        if (esError) {
            tvMensajeEstado.setTextColor(Color.parseColor("#DC2626"))
        } else {
            tvMensajeEstado.setTextColor(Color.parseColor("#2563EB"))
        }
    }

    private fun cerrarSesion() {
        NavegacionSesion.cerrarSesionYVolverAlLogin(
            activity = this,
            sessionManager = sessionManager
        )
    }

    private fun cerrarSesionPorTokenInvalido(
        mensaje: String
    ) {
        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()

        NavegacionSesion.cerrarSesionYVolverAlLogin(
            activity = this,
            sessionManager = sessionManager
        )
    }

    private fun convertirRolVisible(
        rol: String?
    ): String {
        if (rol.isNullOrBlank()) {
            return "-"
        }

        return when (rol.uppercase()) {
            "ADMIN" -> "Administrador"
            "FAMILIAR" -> "Usuario autorizado"
            "USUARIO" -> "Usuario autorizado"
            "CLIENTE" -> "Cliente autorizado"
            else -> "Usuario autorizado"
        }
    }

    private fun convertirEstadoCuentaVisible(
        estado: String?
    ): String {
        if (estado.isNullOrBlank()) {
            return "-"
        }

        return when (estado.uppercase()) {
            "ACTIVO" -> "Activa"
            "SUSPENDIDO" -> "Suspendida"
            "BLOQUEADO" -> "Bloqueada"
            else -> estado
        }
    }

    private fun convertirEstadoDispositivoVisible(
        estado: String?
    ): String {
        if (estado.isNullOrBlank()) {
            return "-"
        }

        return when (estado.uppercase()) {
            "PENDIENTE" -> "Pendiente de aprobación"
            "APROBADO" -> "Aprobado"
            "RECHAZADO" -> "Rechazado"
            "REVOCADO" -> "Sin acceso"
            else -> estado
        }
    }

    private fun confirmarCerrarSesion() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar sesión")
            .setMessage("¿Deseas cerrar tu sesión?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Cerrar sesión") { _, _ ->
                cerrarSesion()
            }
            .show()
    }

}