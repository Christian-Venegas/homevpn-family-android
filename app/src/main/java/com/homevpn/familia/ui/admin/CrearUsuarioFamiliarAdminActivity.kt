package com.homevpn.familia.ui.admin

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.homevpn.familia.R
import com.homevpn.familia.data.api.ApiClient
import com.homevpn.familia.data.repository.AdminUsuarioRepository
import com.homevpn.familia.data.repository.ResultadoAccionUsuarioAdmin
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.util.NavegacionSesion
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CrearUsuarioFamiliarAdminActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var adminUsuarioRepository: AdminUsuarioRepository

    private lateinit var tvTitulo: TextView
    private lateinit var tvMensaje: TextView
    private lateinit var etNombresCompletos: EditText
    private lateinit var etNombreUsuario: EditText
    private lateinit var etContrasena: EditText
    private lateinit var etTelefono: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var btnCrearUsuario: Button
    private lateinit var btnVolver: Button

    private lateinit var spDuracionAcceso: Spinner

    private var operacionEnCurso: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.inicializar(applicationContext)

        sessionManager = SessionManager(applicationContext)
        adminUsuarioRepository = AdminUsuarioRepository(ApiClient.homeVpnApi)

        crearInterfaz()
        configurarEventos()
    }

    private fun crearInterfaz() {
        setContentView(R.layout.activity_crear_usuario_familiar_admin)

        tvTitulo = findViewById(R.id.tvTituloCrearUsuarioFamiliar)
        tvMensaje = findViewById(R.id.tvMensajeCrearUsuarioFamiliar)

        etNombresCompletos = findViewById(R.id.etNombresCompletosCrearUsuario)
        etNombreUsuario = findViewById(R.id.etNombreUsuarioCrearUsuario)
        etContrasena = findViewById(R.id.etContrasenaCrearUsuario)
        etTelefono = findViewById(R.id.etTelefonoCrearUsuario)

        spDuracionAcceso = findViewById(R.id.spDuracionAccesoCrearUsuario)
        configurarSpinnerDuracion()

        progressBar = findViewById(R.id.progressCrearUsuarioFamiliar)

        btnCrearUsuario = findViewById(R.id.btnCrearUsuarioFamiliar)
        btnVolver = findViewById(R.id.btnVolverCrearUsuarioFamiliar)
    }

    private fun configurarSpinnerDuracion() {
        val opciones = listOf(
            "1 mes",
            "3 meses",
            "6 meses",
            "1 año",
            "Sin expiración"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            opciones
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spDuracionAcceso.adapter = adapter
    }

    private fun configurarEventos() {
        btnCrearUsuario.setOnClickListener {
            crearUsuarioAutorizado()
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }

    private fun crearUsuarioAutorizado() {
        if (operacionEnCurso) {
            return
        }

        val nombresCompletos = etNombresCompletos.text.toString().trim()
        val nombreUsuario = etNombreUsuario.text.toString().trim()
        val contrasena = etContrasena.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()

        if (nombresCompletos.isBlank()) {
            mostrarMensaje("Ingresa los nombres completos.", true)
            return
        }

        if (nombreUsuario.isBlank()) {
            mostrarMensaje("Ingresa el nombre de usuario.", true)
            return
        }

        if (contrasena.length < 6) {
            mostrarMensaje("La contraseña debe tener al menos 6 caracteres.", true)
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Creando usuario autorizado...", false)

        lifecycleScope.launch {
            val fechaExpiracion = calcularFechaExpiracion()

            val resultado = adminUsuarioRepository.crearUsuarioFamiliar(
                nombresCompletos = nombresCompletos,
                nombreUsuario = nombreUsuario,
                contrasena = contrasena,
                telefono = telefono.ifBlank { null },
                fechaExpiracion = fechaExpiracion
            )

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoAccionUsuarioAdmin.Exito) {
                Toast.makeText(
                    this@CrearUsuarioFamiliarAdminActivity,
                    "Usuario autorizado creado correctamente.",
                    Toast.LENGTH_LONG
                ).show()

                limpiarFormulario()

                mostrarMensaje(
                    "Usuario creado. Ya puede iniciar sesión y registrar su dispositivo.",
                    false
                )

                return@launch
            }

            if (resultado is ResultadoAccionUsuarioAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoAccionUsuarioAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@CrearUsuarioFamiliarAdminActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun limpiarFormulario() {
        etNombresCompletos.setText("")
        etNombreUsuario.setText("")
        etContrasena.setText("")
        etTelefono.setText("")
    }

    private fun cambiarCarga(cargando: Boolean) {
        if (cargando) {
            progressBar.visibility = View.VISIBLE
            btnCrearUsuario.isEnabled = false
            btnVolver.isEnabled = false
            etNombresCompletos.isEnabled = false
            etNombreUsuario.isEnabled = false
            etContrasena.isEnabled = false
            etTelefono.isEnabled = false
            spDuracionAcceso.isEnabled = false
        } else {
            progressBar.visibility = View.GONE
            btnCrearUsuario.isEnabled = true
            btnVolver.isEnabled = true
            etNombresCompletos.isEnabled = true
            etNombreUsuario.isEnabled = true
            etContrasena.isEnabled = true
            etTelefono.isEnabled = true
            spDuracionAcceso.isEnabled = true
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

    private fun calcularFechaExpiracion(): String? {
        val opcion = spDuracionAcceso.selectedItem?.toString() ?: "Sin expiración"

        if (opcion == "Sin expiración") {
            return null
        }

        val calendario = Calendar.getInstance()

        when (opcion) {
            "1 mes" -> calendario.add(Calendar.MONTH, 1)
            "3 meses" -> calendario.add(Calendar.MONTH, 3)
            "6 meses" -> calendario.add(Calendar.MONTH, 6)
            "1 año" -> calendario.add(Calendar.YEAR, 1)
        }

        val formato = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        return formato.format(calendario.time)
    }
}
