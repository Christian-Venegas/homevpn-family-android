package com.homevpn.familia.ui.dispositivo

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.homevpn.familia.data.api.ApiClient
import com.homevpn.familia.data.model.DispositivoRegistroSolicitud
import com.homevpn.familia.data.repository.DispositivoUsuarioRepository
import com.homevpn.familia.data.repository.ResultadoRegistroDispositivo
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.util.DeviceIdManager
import com.homevpn.familia.util.NavegacionSesion
import kotlinx.coroutines.launch

class RegistrarDispositivoActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var deviceIdManager: DeviceIdManager
    private lateinit var dispositivoRepository: DispositivoUsuarioRepository

    private lateinit var tvTitulo: TextView
    private lateinit var tvMensaje: TextView
    private lateinit var tvAppDeviceId: TextView
    private lateinit var etNombreDispositivo: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var btnRegistrar: Button
    private lateinit var btnVolver: Button

    private var operacionEnCurso: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.inicializar(applicationContext)

        sessionManager = SessionManager(applicationContext)
        deviceIdManager = DeviceIdManager(applicationContext)
        dispositivoRepository = DispositivoUsuarioRepository(ApiClient.homeVpnApi)

        crearInterfaz()
        configurarEventos()
        cargarDatosIniciales()
    }

    private fun crearInterfaz() {
        val scrollView = ScrollView(this)
        scrollView.setBackgroundColor(Color.parseColor("#F5F7FA"))

        val contenedor = LinearLayout(this)
        contenedor.orientation = LinearLayout.VERTICAL
        contenedor.setPadding(32, 48, 32, 32)

        tvTitulo = TextView(this)
        tvTitulo.text = "Registrar dispositivo"
        tvTitulo.textSize = 26f
        tvTitulo.setTextColor(Color.parseColor("#111827"))
        tvTitulo.gravity = Gravity.CENTER
        tvTitulo.setPadding(0, 0, 0, 20)

        tvMensaje = TextView(this)
        tvMensaje.text = "Registra este celular para solicitar acceso VPN."
        tvMensaje.textSize = 15f
        tvMensaje.setTextColor(Color.parseColor("#2563EB"))
        tvMensaje.gravity = Gravity.CENTER
        tvMensaje.setPadding(0, 0, 0, 24)

        tvAppDeviceId = TextView(this)
        tvAppDeviceId.textSize = 13f
        tvAppDeviceId.setTextColor(Color.parseColor("#6B7280"))
        tvAppDeviceId.setPadding(0, 0, 0, 20)

        etNombreDispositivo = EditText(this)
        etNombreDispositivo.hint = "Nombre del dispositivo"

        progressBar = ProgressBar(this)
        progressBar.visibility = View.GONE

        btnRegistrar = Button(this)
        btnRegistrar.text = "Registrar este dispositivo"

        btnVolver = Button(this)
        btnVolver.text = "Volver"

        contenedor.addView(tvTitulo)
        contenedor.addView(tvMensaje)
        contenedor.addView(tvAppDeviceId)
        contenedor.addView(etNombreDispositivo)
        contenedor.addView(progressBar)
        contenedor.addView(btnRegistrar)
        contenedor.addView(btnVolver)

        scrollView.addView(contenedor)
        setContentView(scrollView)
    }

    private fun configurarEventos() {
        btnRegistrar.setOnClickListener {
            registrarDispositivo()
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }

    private fun cargarDatosIniciales() {
        val appDeviceId = deviceIdManager.obtenerAppDeviceId()

        tvAppDeviceId.text = "App Device ID: $appDeviceId"

        val nombreSugerido = "Android ${Build.MODEL ?: "Dispositivo"}"
        etNombreDispositivo.setText(nombreSugerido)
    }

    private fun registrarDispositivo() {
        if (operacionEnCurso) {
            return
        }

        val appDeviceId = deviceIdManager.obtenerAppDeviceId()
        val nombreDispositivo = etNombreDispositivo.text.toString().trim()

        if (nombreDispositivo.isBlank()) {
            mostrarMensaje("Ingresa un nombre para el dispositivo.", true)
            return
        }

        val solicitud = DispositivoRegistroSolicitud(
            appDeviceId = appDeviceId,
            nombreDispositivo = nombreDispositivo,
            modeloDispositivo = Build.MODEL ?: "Android",
            versionAndroid = Build.VERSION.RELEASE ?: "Desconocida",
            clavePublicaVpn = null
        )

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Registrando dispositivo...", false)

        lifecycleScope.launch {
            val resultado = dispositivoRepository.registrarDispositivo(solicitud)

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoRegistroDispositivo.Exito) {
                val estado = resultado.dispositivo.estado ?: "PENDIENTE"

                Toast.makeText(
                    this@RegistrarDispositivoActivity,
                    "Dispositivo registrado: $estado",
                    Toast.LENGTH_LONG
                ).show()

                mostrarMensaje(
                    "Dispositivo registrado. Estado actual: $estado",
                    false
                )

                return@launch
            }


            if (resultado is ResultadoRegistroDispositivo.YaRegistrado) {
                mostrarMensaje(resultado.mensaje, false)

                Toast.makeText(
                    this@RegistrarDispositivoActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()

                return@launch
            }

            if (resultado is ResultadoRegistroDispositivo.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoRegistroDispositivo.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@RegistrarDispositivoActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun cambiarCarga(cargando: Boolean) {
        if (cargando) {
            progressBar.visibility = View.VISIBLE
            btnRegistrar.isEnabled = false
            btnVolver.isEnabled = false
            etNombreDispositivo.isEnabled = false
        } else {
            progressBar.visibility = View.GONE
            btnRegistrar.isEnabled = true
            btnVolver.isEnabled = true
            etNombreDispositivo.isEnabled = true
        }
    }

    private fun mostrarMensaje(
        mensaje: String,
        esError: Boolean
    ) {
        tvMensaje.text = mensaje

        if (esError) {
            tvMensaje.setTextColor(Color.parseColor("#DC2626"))
        } else {
            tvMensaje.setTextColor(Color.parseColor("#2563EB"))
        }
    }

    private fun cerrarSesionPorNoAutorizado(mensaje: String) {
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