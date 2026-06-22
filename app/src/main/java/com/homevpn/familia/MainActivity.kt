package com.homevpn.familia

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.homevpn.familia.data.api.ApiClient
import com.homevpn.familia.data.repository.AuthRepository
import com.homevpn.familia.data.repository.ResultadoLogin
import com.homevpn.familia.data.session.SessionManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.inicializar(applicationContext)

        sessionManager = SessionManager(applicationContext)
        authRepository = AuthRepository(ApiClient.homeVpnApi)

        probarLoginFamiliar()
    }

    private fun probarLoginFamiliar() {
        lifecycleScope.launch {
            val resultado = authRepository.login(
                nombreUsuario = "familiar_pg_test",
                contrasena = "familiar123"
            )

            when (resultado) {
                is ResultadoLogin.Exito -> {
                    val datos = resultado.datos

                    sessionManager.guardarSesion(
                        token = datos.token ?: "",
                        nombreUsuario = datos.nombreUsuario ?: "",
                        rol = datos.rol ?: "",
                        estado = datos.estado ?: ""
                    )

                    Log.d("HOMEVPN_TEST", "Login exitoso")
                    Log.d("HOMEVPN_TEST", "Usuario: ${datos.nombreUsuario}")
                    Log.d("HOMEVPN_TEST", "Rol: ${datos.rol}")
                    Log.d("HOMEVPN_TEST", "Token: ${datos.token}")

                    Toast.makeText(
                        this@MainActivity,
                        "Login OK: ${datos.nombreUsuario}",
                        Toast.LENGTH_LONG
                    ).show()
                }

                is ResultadoLogin.Error -> {
                    Log.e("HOMEVPN_TEST", "Error login: ${resultado.mensaje}")

                    Toast.makeText(
                        this@MainActivity,
                        "Error: ${resultado.mensaje}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}