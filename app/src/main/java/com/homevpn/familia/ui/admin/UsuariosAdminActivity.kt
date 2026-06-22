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
import com.homevpn.familia.data.api.ApiClient
import com.homevpn.familia.data.model.UsuarioAdminRespuesta
import com.homevpn.familia.data.repository.AdminUsuarioRepository
import com.homevpn.familia.data.repository.ResultadoAccionUsuarioAdmin
import com.homevpn.familia.data.repository.ResultadoListaUsuariosAdmin
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.util.NavegacionSesion
import kotlinx.coroutines.launch

import com.homevpn.familia.R

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.homevpn.familia.ui.admin.adapter.UsuarioAdminAdapter

import android.app.AlertDialog
import android.widget.EditText

class UsuariosAdminActivity : AppCompatActivity(),
    UsuarioAdminAdapter.UsuarioAdminListener {

    private lateinit var sessionManager: SessionManager
    private lateinit var adminUsuarioRepository: AdminUsuarioRepository

    private lateinit var tvTitulo: TextView
    private lateinit var tvMensaje: TextView
    private lateinit var tvCantidad: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var rvUsuariosAdmin: RecyclerView
    private lateinit var usuarioAdminAdapter: UsuarioAdminAdapter
    private lateinit var btnActualizar: Button
    private lateinit var btnVolver: Button

    private var operacionEnCurso: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.inicializar(applicationContext)

        sessionManager = SessionManager(applicationContext)
        adminUsuarioRepository = AdminUsuarioRepository(ApiClient.homeVpnApi)

        crearInterfaz()
        configurarEventos()
        consultarUsuarios()
    }

    private fun crearInterfaz() {
        setContentView(R.layout.activity_usuarios_admin)

        tvTitulo = findViewById(R.id.tvTituloUsuariosAdmin)
        tvMensaje = findViewById(R.id.tvMensajeUsuariosAdmin)
        tvCantidad = findViewById(R.id.tvCantidadUsuariosAdmin)
        progressBar = findViewById(R.id.progressUsuariosAdmin)
        rvUsuariosAdmin = findViewById(R.id.rvUsuariosAdmin)
        btnActualizar = findViewById(R.id.btnActualizarUsuariosAdmin)
        btnVolver = findViewById(R.id.btnVolverUsuariosAdmin)

        usuarioAdminAdapter = UsuarioAdminAdapter(this)

        rvUsuariosAdmin.layoutManager = LinearLayoutManager(this)
        rvUsuariosAdmin.adapter = usuarioAdminAdapter
    }

    private fun configurarEventos() {
        btnActualizar.setOnClickListener {
            consultarUsuarios()
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }

    private fun consultarUsuarios() {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Consultando usuarios...", false)

        lifecycleScope.launch {
            val resultado = adminUsuarioRepository.listarUsuarios()

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoListaUsuariosAdmin.Exito) {
                mostrarUsuarios(resultado.usuarios)
                return@launch
            }

            if (resultado is ResultadoListaUsuariosAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoListaUsuariosAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@UsuariosAdminActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun mostrarUsuarios(
        usuarios: List<UsuarioAdminRespuesta>
    ) {
        tvCantidad.text = "Usuarios encontrados: ${usuarios.size}"

        if (usuarios.isEmpty()) {
            usuarioAdminAdapter.actualizarDatos(emptyList())
            mostrarMensaje("No hay usuarios registrados.", false)
            return
        }

        usuarioAdminAdapter.actualizarDatos(usuarios)
        mostrarMensaje("Lista de usuarios actualizada.", false)
    }



    private fun cambiarEstadoUsuario(
        idUsuario: Long,
        accion: String
    ) {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)

        val mensajeAccion = when (accion) {
            "ACTIVAR" -> "Activando usuario..."
            "SUSPENDER" -> "Suspendiendo usuario..."
            "BLOQUEAR" -> "Bloqueando usuario..."
            else -> "Procesando usuario..."
        }

        mostrarMensaje(mensajeAccion, false)

        lifecycleScope.launch {
            val resultado = when (accion) {
                "ACTIVAR" -> adminUsuarioRepository.activarUsuario(idUsuario)
                "SUSPENDER" -> adminUsuarioRepository.suspenderUsuario(idUsuario)
                "BLOQUEAR" -> adminUsuarioRepository.bloquearUsuario(idUsuario)
                else -> ResultadoAccionUsuarioAdmin.Error("Accion no valida")
            }

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoAccionUsuarioAdmin.Exito) {
                Toast.makeText(
                    this@UsuariosAdminActivity,
                    "Usuario actualizado correctamente",
                    Toast.LENGTH_LONG
                ).show()

                consultarUsuarios()
                return@launch
            }

            if (resultado is ResultadoAccionUsuarioAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoAccionUsuarioAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@UsuariosAdminActivity,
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

    private fun calcularFechaRenovacion(
        tipo: String
    ): String? {
        if (tipo == "SIN_EXPIRACION") {
            return null
        }

        val calendario = Calendar.getInstance()

        when (tipo) {
            "1_MES" -> calendario.add(Calendar.MONTH, 1)
            "3_MESES" -> calendario.add(Calendar.MONTH, 3)
            "1_ANIO" -> calendario.add(Calendar.YEAR, 1)
        }

        val formato = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        return formato.format(calendario.time)
    }

    private fun renovarUsuario(
        idUsuario: Long,
        tipo: String
    ) {
        if (operacionEnCurso) {
            return
        }

        val fechaExpiracion = calcularFechaRenovacion(tipo)

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Renovando usuario...", false)

        lifecycleScope.launch {
            val resultado = adminUsuarioRepository.renovarUsuario(
                id = idUsuario,
                fechaExpiracion = fechaExpiracion
            )

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoAccionUsuarioAdmin.Exito) {
                Toast.makeText(
                    this@UsuariosAdminActivity,
                    "Usuario renovado correctamente",
                    Toast.LENGTH_LONG
                ).show()

                consultarUsuarios()
                return@launch
            }

            if (resultado is ResultadoAccionUsuarioAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoAccionUsuarioAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@UsuariosAdminActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    private fun mostrarDialogoRestablecerContrasena(
        idUsuario: Long
    ) {
        val inputContrasena = EditText(this)
        inputContrasena.hint = "Nueva contraseña temporal"
        inputContrasena.inputType =
            android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD

        AlertDialog.Builder(this)
            .setTitle("Restablecer contraseña")
            .setMessage("Ingresa una nueva contraseña temporal para este usuario.")
            .setView(inputContrasena)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar") { _, _ ->
                val nuevaContrasena = inputContrasena.text.toString().trim()

                if (nuevaContrasena.length < 6) {
                    Toast.makeText(
                        this,
                        "La contraseña debe tener al menos 6 caracteres.",
                        Toast.LENGTH_LONG
                    ).show()

                    return@setPositiveButton
                }

                restablecerContrasena(
                    idUsuario = idUsuario,
                    nuevaContrasena = nuevaContrasena
                )
            }
            .show()
    }

    private fun restablecerContrasena(
        idUsuario: Long,
        nuevaContrasena: String
    ) {
        if (operacionEnCurso) {
            return
        }

        operacionEnCurso = true
        cambiarCarga(true)
        mostrarMensaje("Restableciendo contraseña...", false)

        lifecycleScope.launch {
            val resultado = adminUsuarioRepository.restablecerContrasena(
                id = idUsuario,
                nuevaContrasena = nuevaContrasena
            )

            operacionEnCurso = false
            cambiarCarga(false)

            if (resultado is ResultadoAccionUsuarioAdmin.Exito) {
                Toast.makeText(
                    this@UsuariosAdminActivity,
                    "Contraseña restablecida correctamente.",
                    Toast.LENGTH_LONG
                ).show()

                mostrarMensaje(
                    "Contraseña restablecida correctamente.",
                    false
                )

                consultarUsuarios()
                return@launch
            }

            if (resultado is ResultadoAccionUsuarioAdmin.NoAutorizado) {
                cerrarSesionPorNoAutorizado(resultado.mensaje)
                return@launch
            }

            if (resultado is ResultadoAccionUsuarioAdmin.Error) {
                mostrarMensaje(resultado.mensaje, true)

                Toast.makeText(
                    this@UsuariosAdminActivity,
                    resultado.mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }



    override fun onActivarUsuario(
        idUsuario: Long
    ) {
        mostrarConfirmacion(
            titulo = "Activar usuario",
            mensaje = "¿Deseas activar este usuario autorizado?",
            textoConfirmar = "Activar"
        ) {
            cambiarEstadoUsuario(idUsuario, "ACTIVAR")
        }
    }

    override fun onSuspenderUsuario(
        idUsuario: Long
    ) {
        mostrarConfirmacion(
            titulo = "Suspender usuario",
            mensaje = "Este usuario no podrá usar la red mientras esté suspendido. ¿Deseas continuar?",
            textoConfirmar = "Suspender"
        ) {
            cambiarEstadoUsuario(idUsuario, "SUSPENDER")
        }
    }

    override fun onBloquearUsuario(
        idUsuario: Long
    ) {
        mostrarConfirmacion(
            titulo = "Bloquear usuario",
            mensaje = "Este usuario perderá el acceso. ¿Deseas bloquearlo?",
            textoConfirmar = "Bloquear"
        ) {
            cambiarEstadoUsuario(idUsuario, "BLOQUEAR")
        }
    }

    override fun onRenovarUsuario(
        idUsuario: Long,
        tipo: String
    ) {
        val textoRenovacion = when (tipo) {
            "1_MES" -> "1 mes"
            "3_MESES" -> "3 meses"
            "1_ANIO" -> "1 año"
            "SIN_EXPIRACION" -> "sin expiración"
            else -> "el periodo seleccionado"
        }

        mostrarConfirmacion(
            titulo = "Renovar acceso",
            mensaje = "¿Deseas renovar el acceso de este usuario por $textoRenovacion?",
            textoConfirmar = "Renovar"
        ) {
            renovarUsuario(idUsuario, tipo)
        }
    }

    override fun onRestablecerContrasena(idUsuario: Long) {
        mostrarDialogoRestablecerContrasena(idUsuario)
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