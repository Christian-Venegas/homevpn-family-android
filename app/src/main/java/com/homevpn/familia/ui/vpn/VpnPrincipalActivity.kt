package com.homevpn.familia.ui.vpn

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.VpnService
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.homevpn.familia.R
import com.homevpn.familia.data.api.ApiClient
import com.homevpn.familia.data.model.SesionVpnRespuesta
import com.homevpn.familia.data.repository.ResultadoEstadoUsuario
import com.homevpn.familia.data.repository.ResultadoVpn
import com.homevpn.familia.data.repository.UsuarioRepository
import com.homevpn.familia.data.repository.VpnRepository
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.ui.estado.EstadoUsuarioActivity
import com.homevpn.familia.util.NavegacionSesion
import com.homevpn.familia.vpn.ResultadoWireGuard
import com.homevpn.familia.vpn.WireGuardLocalConfig
import com.homevpn.familia.vpn.WireGuardManager
import kotlinx.coroutines.launch

class VpnPrincipalActivity : AppCompatActivity() {

    private lateinit var tvEstadoVpn: TextView
    private lateinit var tvMensajeVpn: TextView
    private lateinit var tvUsuarioVpn: TextView
    private lateinit var tvDispositivoVpn: TextView
    private lateinit var tvAppDeviceIdVpn: TextView
    private lateinit var tvIpVpnPrincipal: TextView
    private lateinit var tvConectadoEn: TextView
    private lateinit var tvDesconectadoEn: TextView

    private lateinit var progressVpn: ProgressBar

    private lateinit var btnConectarVpn: Button
    private lateinit var btnSesionActualVpn: Button
    private lateinit var btnDesconectarVpn: Button
    private lateinit var btnHistorialVpn: Button
    private lateinit var btnVolverEstadoUsuario: Button

    private lateinit var sessionManager: SessionManager
    private lateinit var usuarioRepository: UsuarioRepository
    private lateinit var vpnRepository: VpnRepository
    private lateinit var wireGuardManager: WireGuardManager

    private var vpnConectada: Boolean = false
    private var operacionEnCurso: Boolean = false
    private var solicitudPermisoVpnEnCurso: Boolean = false

    private val permisoVpnLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        solicitudPermisoVpnEnCurso = false

        if (resultado.resultCode == Activity.RESULT_OK) {
            conectarVpn()
        } else {
            mostrarMensaje(
                "Permiso cancelado. No se pudo iniciar la conexión segura.",
                true
            )

            Toast.makeText(
                this,
                "Debes aceptar el permiso para conectarte a la red privada.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vpn_principal)

        ApiClient.inicializar(applicationContext)

        sessionManager = SessionManager(applicationContext)
        usuarioRepository = UsuarioRepository(ApiClient.homeVpnApi)
        vpnRepository = VpnRepository(ApiClient.homeVpnApi)
        wireGuardManager = WireGuardManager(applicationContext)

        inicializarVistas()
        configurarEventos()
        consultarSesionActual()
    }

    override fun onResume() {
        super.onResume()
        verificarPermisoVpnActivo()
    }

    private fun inicializarVistas() {
        tvEstadoVpn = findViewById(R.id.tvEstadoVpn)
        tvMensajeVpn = findViewById(R.id.tvMensajeVpn)
        tvUsuarioVpn = findViewById(R.id.tvUsuarioVpn)
        tvDispositivoVpn = findViewById(R.id.tvDispositivoVpn)
        tvAppDeviceIdVpn = findViewById(R.id.tvAppDeviceIdVpn)
        tvIpVpnPrincipal = findViewById(R.id.tvIpVpnPrincipal)
        tvConectadoEn = findViewById(R.id.tvConectadoEn)
        tvDesconectadoEn = findViewById(R.id.tvDesconectadoEn)

        progressVpn = findViewById(R.id.progressVpn)

        btnConectarVpn = findViewById(R.id.btnConectarVpn)
        btnSesionActualVpn = findViewById(R.id.btnSesionActualVpn)
        btnDesconectarVpn = findViewById(R.id.btnDesconectarVpn)
        btnHistorialVpn = findViewById(R.id.btnHistorialVpn)
        btnVolverEstadoUsuario = findViewById(R.id.btnVolverEstadoUsuario)
    }

    private fun configurarEventos() {
        btnSesionActualVpn.setOnClickListener {
            consultarSesionActual()
        }

        btnConectarVpn.setOnClickListener {
            validarPermisoAntesDeConectar()
        }

        btnDesconectarVpn.setOnClickListener {
            desconectarVpn()
        }

        btnHistorialVpn.setOnClickListener {
            abrirHistorialVpn()
        }

        btnVolverEstadoUsuario.setOnClickListener {
            volverAEstadoUsuario()
        }
    }

    private fun prepararPermisoVpnYConectar() {
        if (operacionEnCurso || solicitudPermisoVpnEnCurso) {
            return
        }

        val intentPermisoVpn = VpnService.prepare(this)

        if (intentPermisoVpn != null) {
            solicitudPermisoVpnEnCurso = true

            mostrarMensaje(
                "Solicitando permiso de Android para iniciar la conexión segura...",
                false
            )

            permisoVpnLauncher.launch(intentPermisoVpn)
            return
        }

        conectarVpn()
    }

    private fun configuracionWireGuardLista(): Boolean {
        val config = WireGuardLocalConfig.CONFIG_PRUEBA

        val tieneClaveAndroid = !config.contains("TU_CLAVE_PRIVADA_ANDROID")
        val tieneClaveServidor = !config.contains("CLAVE_PUBLICA_SERVIDOR_CASA")
        val tieneEndpoint = !config.contains("IP_PUBLICA_O_DDNS_DE_TU_CASA")

        return tieneClaveAndroid && tieneClaveServidor && tieneEndpoint
    }

    private suspend fun iniciarWireGuardSiEsPosible() {
        if (!configuracionWireGuardLista()) {
            mostrarMensaje(
                "Conexión de red registrada. La conexión segura real aún está pendiente de configuración.",
                false
            )
            return
        }

        val resultadoWireGuard = wireGuardManager.conectarConConfigPrueba()

        if (resultadoWireGuard is ResultadoWireGuard.Exito) {
            mostrarMensaje(resultadoWireGuard.mensaje, false)
            return
        }

        if (resultadoWireGuard is ResultadoWireGuard.Error) {
            mostrarMensaje(resultadoWireGuard.mensaje, true)

            Toast.makeText(
                this,
                resultadoWireGuard.mensaje,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private suspend fun detenerWireGuardSiEsPosible() {
        if (!configuracionWireGuardLista()) {
            return
        }

        val resultadoWireGuard = wireGuardManager.desconectar()

        if (resultadoWireGuard is ResultadoWireGuard.Error) {
            Toast.makeText(
                this,
                resultadoWireGuard.mensaje,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun validarPermisoAntesDeConectar() {
        if (operacionEnCurso || solicitudPermisoVpnEnCurso) {
            return
        }

        mostrarMensaje("Validando permiso de acceso a la red...", false)

        lifecycleScope.launch {
            val resultado = usuarioRepository.obtenerEstadoUsuario()

            if (resultado is ResultadoEstadoUsuario.Exito) {
                val puedeConectar = resultado.datos.puedeConectarVpn == true

                if (puedeConectar) {
                    prepararPermisoVpnYConectar()
                } else {
                    Toast.makeText(
                        this@VpnPrincipalActivity,
                        "Este dispositivo no tiene permiso para conectarse a la red.",
                        Toast.LENGTH_LONG
                    ).show()

                    volverAEstadoUsuario()
                }

                return@launch
            }

            if (resultado is ResultadoEstadoUsuario.NoAutorizado) {
                cerrarSesionPorTokenInvalido(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoEstadoUsuario.Error) {
                Toast.makeText(
                    this@VpnPrincipalActivity,
                    "No se pudo validar tu permiso de acceso a la red.",
                    Toast.LENGTH_LONG
                ).show()

                mostrarMensaje(
                    "No se pudo validar tu permiso de acceso a la red.",
                    true
                )
            }
        }
    }

    private fun conectarVpn() {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true

        cambiarEstadoCarga(true)
        mostrarMensaje("Conectando a la red privada...", false)

        lifecycleScope.launch {
            val resultado = vpnRepository.conectarVpn()

            cambiarEstadoCarga(false)
            operacionEnCurso = false

            if (resultado is ResultadoVpn.Exito) {
                mostrarSesion(resultado.datos)
                iniciarWireGuardSiEsPosible()

                Toast.makeText(
                    this@VpnPrincipalActivity,
                    "Conexión a la red iniciada.",
                    Toast.LENGTH_LONG
                ).show()

                return@launch
            }

            if (resultado is ResultadoVpn.NoAutorizado) {
                cerrarSesionPorTokenInvalido(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoVpn.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@VpnPrincipalActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }

            if (resultado is ResultadoVpn.SinSesionActiva) {
                mostrarSinSesion()
            }
        }
    }

    private fun consultarSesionActual() {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true

        cambiarEstadoCarga(true)
        mostrarMensaje("Consultando estado de la red...", false)

        lifecycleScope.launch {
            val resultado = vpnRepository.obtenerSesionActual()

            cambiarEstadoCarga(false)
            operacionEnCurso = false

            if (resultado is ResultadoVpn.Exito) {
                mostrarSesion(resultado.datos)
                return@launch
            }

            if (resultado is ResultadoVpn.NoAutorizado) {
                cerrarSesionPorTokenInvalido(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoVpn.SinSesionActiva) {
                mostrarSinSesion()
                return@launch
            }

            if (resultado is ResultadoVpn.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@VpnPrincipalActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun desconectarVpn() {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true

        cambiarEstadoCarga(true)
        mostrarMensaje("Desconectando de la red privada...", false)

        lifecycleScope.launch {
            val resultado = vpnRepository.desconectarVpn()

            cambiarEstadoCarga(false)
            operacionEnCurso = false

            if (resultado is ResultadoVpn.Exito) {
                detenerWireGuardSiEsPosible()
                mostrarSesion(resultado.datos)

                Toast.makeText(
                    this@VpnPrincipalActivity,
                    "Conexión a la red finalizada.",
                    Toast.LENGTH_LONG
                ).show()

                return@launch
            }

            if (resultado is ResultadoVpn.NoAutorizado) {
                cerrarSesionPorTokenInvalido(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoVpn.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@VpnPrincipalActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }

            if (resultado is ResultadoVpn.SinSesionActiva) {
                mostrarSinSesion()
            }
        }
    }

    private fun mostrarSesion(
        sesion: SesionVpnRespuesta
    ) {
        val estado = sesion.estado ?: "DESCONOCIDO"

        vpnConectada = estado == "CONECTADA"

        tvEstadoVpn.text = convertirEstadoVisible(estado)

        if (vpnConectada) {
            tvEstadoVpn.setTextColor(Color.parseColor("#16A34A"))
            mostrarMensaje("Red conectada correctamente.", false)
        } else {
            tvEstadoVpn.setTextColor(Color.parseColor("#DC2626"))
            mostrarMensaje("La red no está conectada.", false)
        }

        tvUsuarioVpn.text = "Usuario: ${sesion.nombreUsuario ?: "-"}"
        tvDispositivoVpn.text = "Dispositivo: ${sesion.nombreDispositivo ?: "-"}"
        tvAppDeviceIdVpn.text = "ID del dispositivo: ${sesion.appDeviceId ?: "-"}"
        tvIpVpnPrincipal.text = "IP de red: ${sesion.ipVpn ?: "-"}"
        tvConectadoEn.text = "Conectado en: ${sesion.conectadoEn ?: "-"}"
        tvDesconectadoEn.text = "Desconectado en: ${sesion.desconectadoEn ?: "-"}"

        actualizarBotones()
    }

    private fun mostrarSinSesion() {
        vpnConectada = false

        tvEstadoVpn.text = "DESCONECTADA"
        tvEstadoVpn.setTextColor(Color.parseColor("#DC2626"))

        tvUsuarioVpn.text = "Usuario: -"
        tvDispositivoVpn.text = "Dispositivo: -"
        tvAppDeviceIdVpn.text = "ID del dispositivo: -"
        tvIpVpnPrincipal.text = "IP de red: -"
        tvConectadoEn.text = "Conectado en: -"
        tvDesconectadoEn.text = "Desconectado en: -"

        mostrarMensaje("No hay una conexión de red activa.", false)
        actualizarBotones()
    }

    private fun convertirEstadoVisible(
        estado: String
    ): String {
        return when (estado.uppercase()) {
            "CONECTADA" -> "CONECTADA"
            "DESCONECTADA" -> "DESCONECTADA"
            else -> estado
        }
    }

    private fun cambiarEstadoCarga(
        cargando: Boolean
    ) {
        if (cargando) {
            progressVpn.visibility = View.VISIBLE
            btnConectarVpn.isEnabled = false
            btnSesionActualVpn.isEnabled = false
            btnDesconectarVpn.isEnabled = false
            btnHistorialVpn.isEnabled = false
            btnVolverEstadoUsuario.isEnabled = false
        } else {
            progressVpn.visibility = View.GONE
            btnSesionActualVpn.isEnabled = true
            btnHistorialVpn.isEnabled = true
            btnVolverEstadoUsuario.isEnabled = true
            actualizarBotones()
        }
    }

    private fun actualizarBotones() {
        if (vpnConectada) {
            btnConectarVpn.isEnabled = false
            btnDesconectarVpn.isEnabled = true
        } else {
            btnConectarVpn.isEnabled = true
            btnDesconectarVpn.isEnabled = false
        }
    }

    private fun mostrarMensaje(
        mensaje: String,
        esError: Boolean
    ) {
        tvMensajeVpn.text = mensaje

        if (esError) {
            tvMensajeVpn.setTextColor(Color.parseColor("#DC2626"))
        } else {
            tvMensajeVpn.setTextColor(Color.parseColor("#2563EB"))
        }
    }

    private fun abrirHistorialVpn() {
        val intent = Intent(this, HistorialVpnActivity::class.java)
        startActivity(intent)
    }

    private fun volverAEstadoUsuario() {
        val intent = Intent(
            this,
            EstadoUsuarioActivity::class.java
        )

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(intent)
        finish()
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

    private fun verificarPermisoVpnActivo() {
        lifecycleScope.launch {
            val resultado = usuarioRepository.obtenerEstadoUsuario()

            if (resultado is ResultadoEstadoUsuario.Exito) {
                val puedeConectar = resultado.datos.puedeConectarVpn == true

                if (!puedeConectar) {
                    Toast.makeText(
                        this@VpnPrincipalActivity,
                        "Tu dispositivo ya no tiene permiso para usar la red.",
                        Toast.LENGTH_LONG
                    ).show()

                    volverAEstadoUsuario()
                }

                return@launch
            }

            if (resultado is ResultadoEstadoUsuario.NoAutorizado) {
                Toast.makeText(
                    this@VpnPrincipalActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()

                volverAEstadoUsuario()
                return@launch
            }

            if (resultado is ResultadoEstadoUsuario.Error) {
                Toast.makeText(
                    this@VpnPrincipalActivity,
                    "No se pudo validar el permiso de acceso a la red.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}