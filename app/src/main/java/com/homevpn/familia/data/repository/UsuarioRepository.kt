package com.homevpn.familia.data.repository

import com.homevpn.familia.data.api.HomeVpnApi
import com.homevpn.familia.data.model.EstadoUsuarioRespuesta
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class UsuarioRepository(
    private val api: HomeVpnApi
) {

    suspend fun obtenerEstadoUsuario(): ResultadoEstadoUsuario {
        return try {
            val respuesta = api.obtenerEstadoUsuario()

            if (respuesta.code() == 401 || respuesta.code() == 403) {
                ResultadoEstadoUsuario.NoAutorizado(
                    "Tu sesión expiró. Inicia sesión nuevamente."
                )
            } else if (respuesta.isSuccessful) {
                val cuerpo = respuesta.body()

                if (cuerpo == null) {
                    ResultadoEstadoUsuario.Error(
                        "No se pudo obtener el estado de tu cuenta. Intenta nuevamente."
                    )
                } else {
                    ResultadoEstadoUsuario.Exito(cuerpo)
                }
            } else if (respuesta.code() >= 500) {
                ResultadoEstadoUsuario.Error(
                    "Ocurrió un problema en el servidor. Intenta nuevamente."
                )
            } else {
                ResultadoEstadoUsuario.Error(
                    "No se pudo consultar tu estado. Intenta nuevamente."
                )
            }
        } catch (excepcion: SocketTimeoutException) {
            ResultadoEstadoUsuario.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoEstadoUsuario.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoEstadoUsuario.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }
}

sealed class ResultadoEstadoUsuario {

    data class Exito(
        val datos: EstadoUsuarioRespuesta
    ) : ResultadoEstadoUsuario()

    data class Error(
        val mensaje: String
    ) : ResultadoEstadoUsuario()

    data class NoAutorizado(
        val mensaje: String
    ) : ResultadoEstadoUsuario()
}