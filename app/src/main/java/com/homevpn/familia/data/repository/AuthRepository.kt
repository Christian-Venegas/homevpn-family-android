package com.homevpn.familia.data.repository

import com.homevpn.familia.data.api.HomeVpnApi
import com.homevpn.familia.data.model.LoginRespuesta
import com.homevpn.familia.data.model.LoginSolicitud
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AuthRepository(
    private val api: HomeVpnApi
) {

    suspend fun login(
        nombreUsuario: String,
        contrasena: String
    ): ResultadoLogin {
        return try {
            val respuesta = api.login(
                LoginSolicitud(
                    nombreUsuario = nombreUsuario,
                    contrasena = contrasena
                )
            )

            if (respuesta.isSuccessful) {
                val cuerpo = respuesta.body()

                if (cuerpo?.token.isNullOrBlank()) {
                    ResultadoLogin.Error(
                        "No se pudo iniciar sesión. Intenta nuevamente."
                    )
                } else {
                    ResultadoLogin.Exito(cuerpo!!)
                }
            } else {
                manejarErrorHttpLogin(respuesta.code())
            }

        } catch (excepcion: SocketTimeoutException) {
            ResultadoLogin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoLogin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoLogin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    private fun manejarErrorHttpLogin(
        codigoHttp: Int
    ): ResultadoLogin.Error {
        return when (codigoHttp) {
            400 -> ResultadoLogin.Error(
                "Ingresa usuario y contraseña correctamente."
            )

            401 -> ResultadoLogin.Error(
                "Usuario o contraseña incorrectos."
            )

            403 -> ResultadoLogin.Error(
                "Tu cuenta no tiene permiso para ingresar."
            )

            404 -> ResultadoLogin.Error(
                "No se encontró el servicio de inicio de sesión."
            )

            in 500..599 -> ResultadoLogin.Error(
                "El servidor no pudo responder. Intenta nuevamente en unos minutos."
            )

            else -> ResultadoLogin.Error(
                "No se pudo iniciar sesión. Revisa tus datos e intenta nuevamente."
            )
        }
    }
}

sealed class ResultadoLogin {

    data class Exito(
        val datos: LoginRespuesta
    ) : ResultadoLogin()

    data class Error(
        val mensaje: String
    ) : ResultadoLogin()
}