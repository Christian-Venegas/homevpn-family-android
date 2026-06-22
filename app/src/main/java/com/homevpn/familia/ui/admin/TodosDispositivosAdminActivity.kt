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
import com.homevpn.familia.data.repository.ResultadoAccionDispositivoAdmin
import com.homevpn.familia.data.repository.ResultadoListaDispositivosAdmin
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.util.NavegacionSesion
import kotlinx.coroutines.launch

import com.homevpn.familia.R

import android.app.AlertDialog

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.homevpn.familia.ui.admin.adapter.DispositivoAdminAdapter

class TodosDispositivosAdminActivity : AppCompatActivity(),
    DispositivoAdminAdapter.DispositivoAdminListener {

    private lateinit var sessionManager: SessionManager
    private lateinit var adminRepository: AdminRepository

    private lateinit var tvTitulo: TextView
    private lateinit var tvMensaje: TextView
    private lateinit var tvCantidad: TextView
    private lateinit var progressBar: ProgressBar

    private lateinit var rvTodosDispositivos: RecyclerView
    private lateinit var dispositivoAdminAdapter: DispositivoAdminAdapter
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
        consultarTodos()
    }

    private fun crearInterfaz() {
        setContentView(R.layout.activity_todos_dispositivos_admin)

        tvTitulo = findViewById(R.id.tvTituloTodosDispositivos)
        tvMensaje = findViewById(R.id.tvMensajeTodosDispositivos)
        tvCantidad = findViewById(R.id.tvCantidadTodosDispositivos)
        progressBar = findViewById(R.id.progressTodosDispositivos)
        rvTodosDispositivos = findViewById(R.id.rvTodosDispositivosAdmin)
        btnActualizar = findViewById(R.id.btnActualizarTodosDispositivos)
        btnVolver = findViewById(R.id.btnVolverTodosDispositivos)

        dispositivoAdminAdapter = DispositivoAdminAdapter(this)

        rvTodosDispositivos.layoutManager = LinearLayoutManager(this)
        rvTodosDispositivos.adapter = dispositivoAdminAdapter
    }

    private fun configurarEventos() {
        btnActualizar.setOnClickListener {
            consultarTodos()
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }

    private fun consultarTodos() {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Consultando todos los dispositivos...", false)

        lifecycleScope.launch {
            val resultado = adminRepository.listarDispositivos()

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
                    this@TodosDispositivosAdminActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun mostrarDispositivos(
        dispositivos: List<DispositivoAdminRespuesta>
    ) {
        tvCantidad.text = "Dispositivos encontrados: ${dispositivos.size}"

        if (dispositivos.isEmpty()) {
            dispositivoAdminAdapter.actualizarDatos(emptyList())
            mostrarMensaje("No hay dispositivos registrados.", false)
            return
        }

        dispositivoAdminAdapter.actualizarDatos(dispositivos)
        mostrarMensaje("Dispositivos actualizados correctamente.", false)
    }



    private fun revocarDispositivo(idDispositivo: Long) {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Revocando dispositivo...", false)

        lifecycleScope.launch {
            val resultado = adminRepository.revocarDispositivo(idDispositivo)

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoAccionDispositivoAdmin.Exito) {
                Toast.makeText(
                    this@TodosDispositivosAdminActivity,
                    "Dispositivo revocado correctamente",
                    Toast.LENGTH_LONG
                ).show()

                consultarTodos()
                return@launch
            }

            if (resultado is ResultadoAccionDispositivoAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoAccionDispositivoAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@TodosDispositivosAdminActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun reactivarDispositivo(idDispositivo: Long) {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Reactivando dispositivo...", false)

        lifecycleScope.launch {
            val resultado = adminRepository.reactivarDispositivo(idDispositivo)

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoAccionDispositivoAdmin.Exito) {
                Toast.makeText(
                    this@TodosDispositivosAdminActivity,
                    "Dispositivo reactivado correctamente",
                    Toast.LENGTH_LONG
                ).show()

                consultarTodos()
                return@launch
            }

            if (resultado is ResultadoAccionDispositivoAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoAccionDispositivoAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@TodosDispositivosAdminActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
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

    override fun onRevocarDispositivo(idDispositivo: Long) {
        mostrarConfirmacion(
            titulo = "Quitar acceso",
            mensaje = "¿Deseas quitar el acceso de este dispositivo? Ya no podrá conectarse a la red privada.",
            textoConfirmar = "Quitar acceso"
        ) {
            revocarDispositivo(idDispositivo)
        }
    }

    override fun onReactivarDispositivo(idDispositivo: Long) {
        mostrarConfirmacion(
            titulo = "Reactivar acceso",
            mensaje = "¿Deseas reactivar este dispositivo para que pueda conectarse nuevamente a la red privada?",
            textoConfirmar = "Reactivar"
        ) {
            reactivarDispositivo(idDispositivo)
        }
    }

    override fun onDesvincularDispositivo(idDispositivo: Long) {
        mostrarConfirmacion(
            titulo = "Desvincular dispositivo",
            mensaje = "¿Deseas desvincular este dispositivo? El usuario podrá registrar un nuevo dispositivo.",
            textoConfirmar = "Desvincular"
        ) {
            desvincularDispositivo(idDispositivo)
        }
    }

    private fun desvincularDispositivo(
        idDispositivo: Long
    ) {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Desvinculando dispositivo...", false)

        lifecycleScope.launch {
            val resultado = adminRepository.desvincularDispositivo(idDispositivo)

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoAccionDispositivoAdmin.Exito) {
                Toast.makeText(
                    this@TodosDispositivosAdminActivity,
                    "Dispositivo desvinculado correctamente.",
                    Toast.LENGTH_LONG
                ).show()

                mostrarMensaje(
                    "Dispositivo desvinculado correctamente.",
                    false
                )

                consultarTodos()
                return@launch
            }

            if (resultado is ResultadoAccionDispositivoAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoAccionDispositivoAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@TodosDispositivosAdminActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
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