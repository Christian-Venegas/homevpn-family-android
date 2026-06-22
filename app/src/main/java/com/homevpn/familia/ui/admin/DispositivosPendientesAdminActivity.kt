package com.homevpn.familia.ui.admin

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.homevpn.familia.data.api.ApiClient
import com.homevpn.familia.data.model.DispositivoAdminRespuesta
import com.homevpn.familia.data.repository.AdminRepository
import com.homevpn.familia.data.repository.ResultadoListaDispositivosAdmin
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.util.NavegacionSesion
import kotlinx.coroutines.launch

import com.homevpn.familia.R

import android.app.AlertDialog

import com.homevpn.familia.data.repository.ResultadoAccionDispositivoAdmin

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.homevpn.familia.ui.admin.adapter.DispositivoPendienteAdminAdapter

class DispositivosPendientesAdminActivity : AppCompatActivity(),
    DispositivoPendienteAdminAdapter.DispositivoPendienteAdminListener {

    private lateinit var sessionManager: SessionManager
    private lateinit var adminRepository: AdminRepository

    private lateinit var tvTitulo: TextView
    private lateinit var tvMensaje: TextView
    private lateinit var tvCantidad: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var rvDispositivosPendientes: RecyclerView
    private lateinit var dispositivoPendienteAdminAdapter: DispositivoPendienteAdminAdapter
    private lateinit var btnActualizar: Button
    private lateinit var btnVolver: Button

    private var operacionEnCurso: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.inicializar(applicationContext)

        sessionManager = SessionManager(applicationContext)
        adminRepository = AdminRepository(ApiClient.homeVpnApi)

        crearInterfaz()
        configurarEventos()
        consultarPendientes()
    }

    private fun crearInterfaz() {
        setContentView(R.layout.activity_dispositivos_pendientes_admin)

        tvTitulo = findViewById(R.id.tvTituloDispositivosPendientes)
        tvMensaje = findViewById(R.id.tvMensajeDispositivosPendientes)
        tvCantidad = findViewById(R.id.tvCantidadDispositivosPendientes)
        progressBar = findViewById(R.id.progressDispositivosPendientes)
        rvDispositivosPendientes = findViewById(R.id.rvDispositivosPendientesAdmin)
        btnActualizar = findViewById(R.id.btnActualizarDispositivosPendientes)
        btnVolver = findViewById(R.id.btnVolverDispositivosPendientes)

        dispositivoPendienteAdminAdapter = DispositivoPendienteAdminAdapter(this)

        rvDispositivosPendientes.layoutManager = LinearLayoutManager(this)
        rvDispositivosPendientes.adapter = dispositivoPendienteAdminAdapter
    }

    private fun configurarEventos() {
        btnActualizar.setOnClickListener {
            consultarPendientes()
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }

    private fun consultarPendientes() {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Consultando dispositivos pendientes...", false)

        lifecycleScope.launch {
            val resultado = adminRepository.listarDispositivosPendientes()

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoListaDispositivosAdmin.Exito) {
                mostrarDispositivos(resultado.dispositivos)
                return@launch
            }

            if (resultado is ResultadoListaDispositivosAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoListaDispositivosAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@DispositivosPendientesAdminActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun mostrarDispositivos(
        dispositivos: List<DispositivoAdminRespuesta>
    ) {
        tvCantidad.text = "Solicitudes pendientes: ${dispositivos.size}"

        if (dispositivos.isEmpty()) {
            dispositivoPendienteAdminAdapter.actualizarDatos(emptyList())
            mostrarMensaje("No hay solicitudes pendientes.", false)
            return
        }

        dispositivoPendienteAdminAdapter.actualizarDatos(dispositivos)
        mostrarMensaje("Solicitudes actualizadas correctamente.", false)
    }

    private fun crearTarjetaDispositivo(
        dispositivo: DispositivoAdminRespuesta
    ): LinearLayout {
        val tarjeta = LinearLayout(this)
        tarjeta.orientation = LinearLayout.VERTICAL
        tarjeta.setPadding(24, 24, 24, 24)
        tarjeta.setBackgroundColor(Color.WHITE)

        val parametrosTarjeta = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        parametrosTarjeta.setMargins(0, 0, 0, 20)
        tarjeta.layoutParams = parametrosTarjeta

        val texto = """
        ID: ${dispositivo.id ?: "-"}
        Usuario: ${dispositivo.nombreUsuario ?: "-"}
        Dispositivo: ${dispositivo.nombreDispositivo ?: "-"}
        Modelo: ${dispositivo.modeloDispositivo ?: "-"}
        Android: ${dispositivo.versionAndroid ?: "-"}
        App Device ID: ${dispositivo.appDeviceId ?: "-"}
        Estado: ${dispositivo.estado ?: "-"}
        IP de red: ${dispositivo.ipVpn ?: "-"}
        Registrado en: ${dispositivo.registradoEn ?: "-"}
    """.trimIndent()

        val tvDispositivo = crearTexto(
            texto,
            "#374151",
            15f
        )

        val btnAprobar = Button(this)
        btnAprobar.text = "Aprobar dispositivo"

        val btnRechazar = Button(this)
        btnRechazar.text = "Rechazar dispositivo"

        val idDispositivo = dispositivo.id

        if (idDispositivo == null) {
            btnAprobar.isEnabled = false
            btnRechazar.isEnabled = false
        } else {
            btnAprobar.setOnClickListener {
                aprobarDispositivo(idDispositivo)
            }

            btnRechazar.setOnClickListener {
                rechazarDispositivo(idDispositivo)
            }
        }

        val separador = TextView(this)
        separador.text = ""
        separador.height = 32

        tarjeta.addView(tvDispositivo)
        tarjeta.addView(btnAprobar)
        tarjeta.addView(btnRechazar)
        tarjeta.addView(separador)

        return tarjeta
    }

    private fun aprobarDispositivo(idDispositivo: Long) {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Aprobando dispositivo...", false)

        lifecycleScope.launch {
            val resultado = adminRepository.aprobarDispositivo(idDispositivo)

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoAccionDispositivoAdmin.Exito) {
                Toast.makeText(
                    this@DispositivosPendientesAdminActivity,
                    "Dispositivo aprobado correctamente",
                    Toast.LENGTH_LONG
                ).show()

                consultarPendientes()
                return@launch
            }

            if (resultado is ResultadoAccionDispositivoAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoAccionDispositivoAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@DispositivosPendientesAdminActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun rechazarDispositivo(idDispositivo: Long) {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Rechazando dispositivo...", false)

        lifecycleScope.launch {
            val resultado = adminRepository.rechazarDispositivo(idDispositivo)

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoAccionDispositivoAdmin.Exito) {
                Toast.makeText(
                    this@DispositivosPendientesAdminActivity,
                    "Dispositivo rechazado correctamente",
                    Toast.LENGTH_LONG
                ).show()

                consultarPendientes()
                return@launch
            }

            if (resultado is ResultadoAccionDispositivoAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoAccionDispositivoAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@DispositivosPendientesAdminActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun crearTexto(
        texto: String,
        colorHex: String,
        tamano: Float
    ): TextView {
        val textView = TextView(this)
        textView.text = texto
        textView.textSize = tamano
        textView.setTextColor(Color.parseColor(colorHex))
        textView.setPadding(0, 0, 0, 16)
        return textView
    }

    private fun cambiarCarga(cargando: Boolean) {
        if (cargando) {
            progressBar.visibility = View.VISIBLE
            btnActualizar.isEnabled = false
            btnVolver.isEnabled = false
        } else {
            progressBar.visibility = View.GONE
            btnActualizar.isEnabled = true
            btnVolver.isEnabled = true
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

    override fun onAprobarDispositivo(idDispositivo: Long) {
        mostrarConfirmacion(
            titulo = "Aprobar acceso",
            mensaje = "¿Deseas aprobar este dispositivo para que pueda conectarse a la red privada?",
            textoConfirmar = "Aprobar"
        ) {
            aprobarDispositivo(idDispositivo)
        }
    }

    override fun onRechazarDispositivo(idDispositivo: Long) {
        mostrarConfirmacion(
            titulo = "Rechazar solicitud",
            mensaje = "¿Deseas rechazar esta solicitud de acceso? El dispositivo no podrá conectarse a la red.",
            textoConfirmar = "Rechazar"
        ) {
            rechazarDispositivo(idDispositivo)
        }
    }

    private fun mostrarConfirmacion(
        titulo: String,
        mensaje: String,
        textoConfirmar: String = "Confirmar",
        accionConfirmada: () -> Unit
    ) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton(textoConfirmar) { _, _ ->
                accionConfirmada()
            }
            .show()
    }

}