package com.homevpn.familia.ui.vpn

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.homevpn.familia.R
import com.homevpn.familia.data.api.ApiClient
import com.homevpn.familia.data.model.SesionVpnRespuesta
import com.homevpn.familia.data.repository.ResultadoHistorialVpn
import com.homevpn.familia.data.repository.VpnRepository
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.util.NavegacionSesion
import kotlinx.coroutines.launch

class HistorialVpnActivity : AppCompatActivity() {

    private lateinit var tvCantidadSesiones: TextView
    private lateinit var tvMensajeHistorial: TextView
    private lateinit var progressHistorial: ProgressBar
    private lateinit var contenedorListaSesiones: LinearLayout
    private lateinit var btnActualizarHistorial: Button
    private lateinit var btnVolverVpnDesdeHistorial: Button

    private lateinit var sessionManager: SessionManager
    private lateinit var vpnRepository: VpnRepository

    private var operacionEnCurso: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial_vpn)

        ApiClient.inicializar(applicationContext)

        sessionManager = SessionManager(applicationContext)
        vpnRepository = VpnRepository(ApiClient.homeVpnApi)

        inicializarVistas()
        configurarEventos()
        consultarHistorial()
    }

    private fun inicializarVistas() {
        tvCantidadSesiones = findViewById(R.id.tvCantidadSesiones)
        tvMensajeHistorial = findViewById(R.id.tvMensajeHistorial)
        progressHistorial = findViewById(R.id.progressHistorial)
        contenedorListaSesiones = findViewById(R.id.contenedorListaSesiones)
        btnActualizarHistorial = findViewById(R.id.btnActualizarHistorial)
        btnVolverVpnDesdeHistorial = findViewById(R.id.btnVolverVpnDesdeHistorial)
    }

    private fun configurarEventos() {
        btnActualizarHistorial.setOnClickListener {
            consultarHistorial()
        }

        btnVolverVpnDesdeHistorial.setOnClickListener {
            volverAVpn()
        }
    }

    private fun consultarHistorial() {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarEstadoCarga(true)

        mostrarMensaje("Consultando historial de red...", false)

        lifecycleScope.launch {
            val resultado = vpnRepository.obtenerHistorialVpn()

            cambiarEstadoCarga(false)
            operacionEnCurso = false

            if (resultado is ResultadoHistorialVpn.Exito) {
                mostrarHistorial(resultado.sesiones)
                return@launch
            }

            if (resultado is ResultadoHistorialVpn.NoAutorizado) {
                cerrarSesionPorTokenInvalido(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoHistorialVpn.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@HistorialVpnActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun mostrarHistorial(
        sesiones: List<SesionVpnRespuesta>
    ) {
        contenedorListaSesiones.removeAllViews()

        tvCantidadSesiones.text = "Sesiones encontradas: ${sesiones.size}"

        if (sesiones.isEmpty()) {
            val textoVacio = crearTextoSesion("No hay sesiones para mostrar.")
            contenedorListaSesiones.addView(textoVacio)
            mostrarMensaje("No se encontraron sesiones de red.", false)
            return
        }

        for (sesion in sesiones) {
            val textoSesion = crearTextoSesion(formatearSesion(sesion))
            contenedorListaSesiones.addView(textoSesion)
        }

        mostrarMensaje("Historial de red actualizado correctamente.", false)
    }

    private fun formatearSesion(
        sesion: SesionVpnRespuesta
    ): String {
        val id = sesion.id ?: 0
        val estado = sesion.estado ?: "-"
        val ipRed = sesion.ipVpn ?: "-"
        val conectadoEn = sesion.conectadoEn ?: "-"
        val desconectadoEn = sesion.desconectadoEn ?: "-"
        val motivo = sesion.motivoDesconexion ?: "-"

        return """
            Sesión #$id
            Estado: $estado
            IP de red: $ipRed
            Conectado en: $conectadoEn
            Desconectado en: $desconectadoEn
            Motivo: $motivo
        """.trimIndent()
    }

    private fun crearTextoSesion(
        texto: String
    ): TextView {
        val textView = TextView(this)

        textView.text = texto
        textView.textSize = 15f
        textView.setTextColor(Color.parseColor("#374151"))
        textView.setPadding(0, 0, 0, 24)

        return textView
    }

    private fun cambiarEstadoCarga(
        cargando: Boolean
    ) {
        if (cargando) {
            progressHistorial.visibility = View.VISIBLE
            btnActualizarHistorial.isEnabled = false
            btnVolverVpnDesdeHistorial.isEnabled = false
        } else {
            progressHistorial.visibility = View.GONE
            btnActualizarHistorial.isEnabled = true
            btnVolverVpnDesdeHistorial.isEnabled = true
        }
    }

    private fun mostrarMensaje(
        mensaje: String,
        esError: Boolean
    ) {
        tvMensajeHistorial.text = mensaje

        if (esError) {
            tvMensajeHistorial.setTextColor(Color.parseColor("#DC2626"))
        } else {
            tvMensajeHistorial.setTextColor(Color.parseColor("#2563EB"))
        }
    }

    private fun volverAVpn() {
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
}