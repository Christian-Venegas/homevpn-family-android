package com.homevpn.familia.data.repository

import com.homevpn.familia.data.api.HomeVpnApi
import com.homevpn.familia.data.model.DispositivoAdminRespuesta
import com.homevpn.familia.data.model.SesionVpnRespuesta
import java.net.SocketTimeoutException
import java.net.UnknownHostException



class AdminRepository(
    private val api: HomeVpnApi
) {

    suspend fun listarDispositivos(): ResultadoListaDispositivosAdmin {
        return try {
            val respuesta = api.adminListarDispositivos()

            if (respuesta.code() == 401 || respuesta.code() == 403) {
                ResultadoListaDispositivosAdmin.NoAutorizado(
                    "Tu sesión expiró. Inicia sesión nuevamente."
                )
            } else if (respuesta.isSuccessful) {
                ResultadoListaDispositivosAdmin.Exito(
                    respuesta.body() ?: emptyList()
                )
            } else {
                ResultadoListaDispositivosAdmin.Error(
                    mensajeErrorAdmin(
                        codigoHttp = respuesta.code(),
                        accion = "cargar los dispositivos"
                    )
                )
            }
        } catch (excepcion: SocketTimeoutException) {
            ResultadoListaDispositivosAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoListaDispositivosAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoListaDispositivosAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun listarDispositivosPendientes(): ResultadoListaDispositivosAdmin {
        return try {
            val respuesta = api.adminListarDispositivosPendientes()

            if (respuesta.code() == 401 || respuesta.code() == 403) {
                ResultadoListaDispositivosAdmin.NoAutorizado(
                    "Tu sesión expiró. Inicia sesión nuevamente."
                )
            } else if (respuesta.isSuccessful) {
                ResultadoListaDispositivosAdmin.Exito(
                    respuesta.body() ?: emptyList()
                )
            } else {
                ResultadoListaDispositivosAdmin.Error(
                    mensajeErrorAdmin(
                        codigoHttp = respuesta.code(),
                        accion = "cargar las solicitudes pendientes"
                    )
                )
            }
        } catch (excepcion: SocketTimeoutException) {
            ResultadoListaDispositivosAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoListaDispositivosAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoListaDispositivosAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun aprobarDispositivo(
        id: Long
    ): ResultadoAccionDispositivoAdmin {
        return try {
            val respuesta = api.adminAprobarDispositivo(id)

            procesarRespuestaAccion(
                respuestaCode = respuesta.code(),
                esExitosa = respuesta.isSuccessful,
                cuerpo = respuesta.body(),
                accion = "aprobar el acceso del dispositivo"
            )
        } catch (excepcion: SocketTimeoutException) {
            ResultadoAccionDispositivoAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoAccionDispositivoAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoAccionDispositivoAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun rechazarDispositivo(
        id: Long
    ): ResultadoAccionDispositivoAdmin {
        return try {
            val respuesta = api.adminRechazarDispositivo(id)

            procesarRespuestaAccion(
                respuestaCode = respuesta.code(),
                esExitosa = respuesta.isSuccessful,
                cuerpo = respuesta.body(),
                accion = "rechazar la solicitud del dispositivo"
            )
        } catch (excepcion: SocketTimeoutException) {
            ResultadoAccionDispositivoAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoAccionDispositivoAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoAccionDispositivoAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun revocarDispositivo(
        id: Long
    ): ResultadoAccionDispositivoAdmin {
        return try {
            val respuesta = api.adminRevocarDispositivo(id)

            procesarRespuestaAccion(
                respuestaCode = respuesta.code(),
                esExitosa = respuesta.isSuccessful,
                cuerpo = respuesta.body(),
                accion = "quitar el acceso del dispositivo"
            )
        } catch (excepcion: SocketTimeoutException) {
            ResultadoAccionDispositivoAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoAccionDispositivoAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoAccionDispositivoAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun reactivarDispositivo(
        id: Long
    ): ResultadoAccionDispositivoAdmin {
        return try {
            val respuesta = api.adminReactivarDispositivo(id)

            procesarRespuestaAccion(
                respuestaCode = respuesta.code(),
                esExitosa = respuesta.isSuccessful,
                cuerpo = respuesta.body(),
                accion = "reactivar el acceso del dispositivo"
            )
        } catch (excepcion: SocketTimeoutException) {
            ResultadoAccionDispositivoAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoAccionDispositivoAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoAccionDispositivoAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun desvincularDispositivo(
        id: Long
    ): ResultadoAccionDispositivoAdmin {
        return try {
            val respuesta = api.adminDesvincularDispositivo(id)

            procesarRespuestaAccion(
                respuestaCode = respuesta.code(),
                esExitosa = respuesta.isSuccessful,
                cuerpo = respuesta.body(),
                accion = "desvincular el dispositivo"
            )
        } catch (excepcion: java.net.SocketTimeoutException) {
            ResultadoAccionDispositivoAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: java.net.UnknownHostException) {
            ResultadoAccionDispositivoAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoAccionDispositivoAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun listarSesionesVpn(): ResultadoSesionesVpnAdmin {
        return try {
            val respuesta = api.adminListarSesionesVpn()

            if (respuesta.code() == 401 || respuesta.code() == 403) {
                ResultadoSesionesVpnAdmin.NoAutorizado(
                    "Tu sesión expiró. Inicia sesión nuevamente."
                )
            } else if (respuesta.isSuccessful) {
                ResultadoSesionesVpnAdmin.Exito(
                    respuesta.body() ?: emptyList()
                )
            } else {
                ResultadoSesionesVpnAdmin.Error(
                    mensajeErrorAdmin(
                        codigoHttp = respuesta.code(),
                        accion = "cargar las sesiones de red"
                    )
                )
            }
        } catch (excepcion: SocketTimeoutException) {
            ResultadoSesionesVpnAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoSesionesVpnAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoSesionesVpnAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    private fun procesarRespuestaAccion(
        respuestaCode: Int,
        esExitosa: Boolean,
        cuerpo: DispositivoAdminRespuesta?,
        accion: String
    ): ResultadoAccionDispositivoAdmin {
        if (respuestaCode == 401 || respuestaCode == 403) {
            return ResultadoAccionDispositivoAdmin.NoAutorizado(
                "Tu sesión expiró. Inicia sesión nuevamente."
            )
        }

        if (esExitosa) {
            if (cuerpo == null) {
                return ResultadoAccionDispositivoAdmin.Error(
                    "No se pudo confirmar la acción. Intenta nuevamente."
                )
            }

            return ResultadoAccionDispositivoAdmin.Exito(cuerpo)
        }

        return ResultadoAccionDispositivoAdmin.Error(
            mensajeErrorAdmin(
                codigoHttp = respuestaCode,
                accion = accion
            )
        )
    }

    private fun mensajeErrorAdmin(
        codigoHttp: Int,
        accion: String
    ): String {
        return when (codigoHttp) {
            400 -> "No se pudo completar la acción. Revisa los datos enviados."
            401 -> "Tu sesión expiró. Inicia sesión nuevamente."
            403 -> "No tienes permiso para realizar esta acción."
            404 -> "No se encontró el registro solicitado."
            409 -> "No se pudo completar la acción porque el registro ya tiene otro estado."
            in 500..599 -> "Ocurrió un problema en el servidor. Intenta nuevamente."
            else -> "No se pudo $accion. Intenta nuevamente."
        }
    }
}




sealed class ResultadoListaDispositivosAdmin {
    data class Exito(
        val dispositivos: List<DispositivoAdminRespuesta>
    ) : ResultadoListaDispositivosAdmin()

    data class Error(
        val mensaje: String
    ) : ResultadoListaDispositivosAdmin()

    data class NoAutorizado(
        val mensaje: String
    ) : ResultadoListaDispositivosAdmin()
}

sealed class ResultadoAccionDispositivoAdmin {
    data class Exito(
        val dispositivo: DispositivoAdminRespuesta
    ) : ResultadoAccionDispositivoAdmin()

    data class Error(
        val mensaje: String
    ) : ResultadoAccionDispositivoAdmin()

    data class NoAutorizado(
        val mensaje: String
    ) : ResultadoAccionDispositivoAdmin()
}

sealed class ResultadoSesionesVpnAdmin {
    data class Exito(
        val sesiones: List<SesionVpnRespuesta>
    ) : ResultadoSesionesVpnAdmin()

    data class Error(
        val mensaje: String
    ) : ResultadoSesionesVpnAdmin()

    data class NoAutorizado(
        val mensaje: String
    ) : ResultadoSesionesVpnAdmin()
}