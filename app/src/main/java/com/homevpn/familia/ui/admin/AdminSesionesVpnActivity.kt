package com.homevpn.familia.ui.admin

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.homevpn.familia.R
import com.homevpn.familia.data.api.ApiClient
import com.homevpn.familia.data.model.SesionVpnRespuesta
import com.homevpn.familia.data.repository.AdminRepository
import com.homevpn.familia.data.repository.ResultadoSesionesVpnAdmin
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.ui.admin.adapter.SesionVpnAdminAdapter
import com.homevpn.familia.util.NavegacionSesion
import kotlinx.coroutines.launch

class AdminSesionesVpnActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var adminRepository: AdminRepository

    private lateinit var tvTitulo: TextView
    private lateinit var tvMensaje: TextView
    private lateinit var tvCantidad: TextView
    private lateinit var progressBar: ProgressBar

    private lateinit var rvSesionesVpn: RecyclerView
    private lateinit var sesionVpnAdminAdapter: SesionVpnAdminAdapter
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
        consultarSesiones()
    }

    private fun crearInterfaz() {
        setContentView(R.layout.activity_admin_sesiones_vpn)

        tvTitulo = findViewById(R.id.tvTituloAdminSesionesVpn)
        tvMensaje = findViewById(R.id.tvMensajeAdminSesionesVpn)
        tvCantidad = findViewById(R.id.tvCantidadAdminSesionesVpn)
        progressBar = findViewById(R.id.progressAdminSesionesVpn)
        rvSesionesVpn = findViewById(R.id.rvAdminSesionesVpn)
        btnActualizar = findViewById(R.id.btnActualizarAdminSesionesVpn)
        btnVolver = findViewById(R.id.btnVolverAdminSesionesVpn)

        sesionVpnAdminAdapter = SesionVpnAdminAdapter()

        rvSesionesVpn.layoutManager = LinearLayoutManager(this)
        rvSesionesVpn.adapter = sesionVpnAdminAdapter
    }

    private fun configurarEventos() {
        btnActualizar.setOnClickListener {
            consultarSesiones()
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }

    private fun consultarSesiones() {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Consultando sesiones de red...", false)

        lifecycleScope.launch {
            val resultado = adminRepository.listarSesionesVpn()

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoSesionesVpnAdmin.Exito) {
                mostrarSesiones(resultado.sesiones)
                return@launch
            }

            if (resultado is ResultadoSesionesVpnAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoSesionesVpnAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@AdminSesionesVpnActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun mostrarSesiones(
        sesiones: List<SesionVpnRespuesta>
    ) {
        tvCantidad.text = "Sesiones encontradas: ${sesiones.size}"

        if (sesiones.isEmpty()) {
            sesionVpnAdminAdapter.actualizarDatos(emptyList())
            mostrarMensaje("No hay sesiones de red.", false)
            return
        }

        sesionVpnAdminAdapter.actualizarDatos(sesiones)
        mostrarMensaje("Sesiones de red actualizadas correctamente.", false)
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
}