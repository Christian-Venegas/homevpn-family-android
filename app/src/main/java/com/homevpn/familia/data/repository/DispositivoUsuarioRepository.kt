package com.homevpn.familia.data.repository

import com.homevpn.familia.data.api.HomeVpnApi
import com.homevpn.familia.data.model.DispositivoRegistroSolicitud
import com.homevpn.familia.data.model.DispositivoUsuarioRespuesta
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class DispositivoUsuarioRepository(
    private val api: HomeVpnApi
) {

    suspend fun registrarDispositivo(
        solicitud: DispositivoRegistroSolicitud
    ): ResultadoRegistroDispositivo {
        return try {
            val respuesta = api.registrarDispositivoUsuario(solicitud)

            if (respuesta.code() == 401 || respuesta.code() == 403) {
                ResultadoRegistroDispositivo.NoAutorizado(
                    "Tu sesión expiró. Inicia sesión nuevamente."
                )
            } else if (respuesta.code() == 409) {
                ResultadoRegistroDispositivo.YaRegistrado(
                    "Este dispositivo ya está registrado. Actualiza tu estado o espera la aprobación del administrador."
                )
            } else if (respuesta.isSuccessful) {
                val cuerpo = respuesta.body()

                if (cuerpo == null) {
                    ResultadoRegistroDispositivo.Error(
                        "No se pudo confirmar el registro del dispositivo. Intenta nuevamente."
                    )
                } else {
                    ResultadoRegistroDispositivo.Exito(cuerpo)
                }
            } else if (respuesta.code() >= 500) {
                ResultadoRegistroDispositivo.Error(
                    "Ocurrió un problema en el servidor. Intenta nuevamente."
                )
            } else {
                ResultadoRegistroDispositivo.Error(
                    "No se pudo registrar el dispositivo. Revisa los datos e intenta nuevamente."
                )
            }
        } catch (excepcion: SocketTimeoutException) {
            ResultadoRegistroDispositivo.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoRegistroDispositivo.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoRegistroDispositivo.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun listarMisDispositivos(): ResultadoListaMisDispositivos {
        return try {
            val respuesta = api.listarMisDispositivos()

            if (respuesta.code() == 401 || respuesta.code() == 403) {
                ResultadoListaMisDispositivos.NoAutorizado(
                    "Tu sesión expiró. Inicia sesión nuevamente."
                )
            } else if (respuesta.isSuccessful) {
                ResultadoListaMisDispositivos.Exito(
                    respuesta.body() ?: emptyList()
                )
            } else if (respuesta.code() >= 500) {
                ResultadoListaMisDispositivos.Error(
                    "Ocurrió un problema en el servidor. Intenta nuevamente."
                )
            } else {
                ResultadoListaMisDispositivos.Error(
                    "No se pudieron cargar tus dispositivos. Intenta nuevamente."
                )
            }
        } catch (excepcion: SocketTimeoutException) {
            ResultadoListaMisDispositivos.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoListaMisDispositivos.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoListaMisDispositivos.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }
}

sealed class ResultadoRegistroDispositivo {

    data class Exito(
        val dispositivo: DispositivoUsuarioRespuesta
    ) : ResultadoRegistroDispositivo()

    data class YaRegistrado(
        val mensaje: String
    ) : ResultadoRegistroDispositivo()

    data class Error(
        val mensaje: String
    ) : ResultadoRegistroDispositivo()

    data class NoAutorizado(
        val mensaje: String
    ) : ResultadoRegistroDispositivo()
}

sealed class ResultadoListaMisDispositivos {

    data class Exito(
        val dispositivos: List<DispositivoUsuarioRespuesta>
    ) : ResultadoListaMisDispositivos()

    data class Error(
        val mensaje: String
    ) : ResultadoListaMisDispositivos()

    data class NoAutorizado(
        val mensaje: String
    ) : ResultadoListaMisDispositivos()
}
