package com.homevpn.familia.data.repository

import com.homevpn.familia.data.api.HomeVpnApi
import com.homevpn.familia.data.model.SesionVpnRespuesta
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class VpnRepository(
    private val api: HomeVpnApi
) {

    suspend fun conectarVpn(): ResultadoVpn {
        return try {
            val respuesta = api.conectarVpn()

            if (respuesta.code() == 401 || respuesta.code() == 403) {
                ResultadoVpn.NoAutorizado(
                    "Tu sesión expiró. Inicia sesión nuevamente."
                )
            } else if (respuesta.isSuccessful) {
                val cuerpo = respuesta.body()

                if (cuerpo == null) {
                    ResultadoVpn.Error(
                        "No se pudo confirmar la conexión a la red. Intenta nuevamente."
                    )
                } else {
                    ResultadoVpn.Exito(cuerpo)
                }
            } else if (respuesta.code() == 409) {
                ResultadoVpn.Error(
                    "No se pudo conectar a la red porque tu acceso no está disponible en este momento."
                )
            } else if (respuesta.code() >= 500) {
                ResultadoVpn.Error(
                    "Ocurrió un problema en el servidor. Intenta nuevamente."
                )
            } else {
                ResultadoVpn.Error(
                    "No se pudo conectar a la red. Revisa tu acceso e intenta nuevamente."
                )
            }
        } catch (excepcion: SocketTimeoutException) {
            ResultadoVpn.Error(
                "El servidor tardó demasiado en responder. Intenta conectar nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoVpn.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoVpn.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun obtenerSesionActual(): ResultadoVpn {
        return try {
            val respuesta = api.obtenerSesionActual()

            if (respuesta.code() == 401 || respuesta.code() == 403) {
                ResultadoVpn.NoAutorizado(
                    "Tu sesión expiró. Inicia sesión nuevamente."
                )
            } else if (respuesta.code() == 204) {
                ResultadoVpn.SinSesionActiva
            } else if (respuesta.isSuccessful) {
                val cuerpo = respuesta.body()

                if (cuerpo == null) {
                    ResultadoVpn.SinSesionActiva
                } else {
                    ResultadoVpn.Exito(cuerpo)
                }
            } else if (respuesta.code() >= 500) {
                ResultadoVpn.Error(
                    "Ocurrió un problema en el servidor. Intenta nuevamente."
                )
            } else {
                ResultadoVpn.Error(
                    "No se pudo consultar el estado de la red. Intenta nuevamente."
                )
            }
        } catch (excepcion: SocketTimeoutException) {
            ResultadoVpn.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoVpn.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoVpn.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun desconectarVpn(): ResultadoVpn {
        return try {
            val respuesta = api.desconectarVpn()

            if (respuesta.code() == 401 || respuesta.code() == 403) {
                ResultadoVpn.NoAutorizado(
                    "Tu sesión expiró. Inicia sesión nuevamente."
                )
            } else if (respuesta.isSuccessful) {
                val cuerpo = respuesta.body()

                if (cuerpo == null) {
                    ResultadoVpn.Error(
                        "No se pudo confirmar la desconexión de la red. Intenta nuevamente."
                    )
                } else {
                    ResultadoVpn.Exito(cuerpo)
                }
            } else if (respuesta.code() >= 500) {
                ResultadoVpn.Error(
                    "Ocurrió un problema en el servidor. Intenta nuevamente."
                )
            } else {
                ResultadoVpn.Error(
                    "No se pudo desconectar de la red. Intenta nuevamente."
                )
            }
        } catch (excepcion: SocketTimeoutException) {
            ResultadoVpn.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoVpn.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoVpn.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun obtenerHistorialVpn(): ResultadoHistorialVpn {
        return try {
            val respuesta = api.obtenerHistorialVpn()

            if (respuesta.code() == 401 || respuesta.code() == 403) {
                ResultadoHistorialVpn.NoAutorizado(
                    "Tu sesión expiró. Inicia sesión nuevamente."
                )
            } else if (respuesta.isSuccessful) {
                val cuerpo = respuesta.body()

                if (cuerpo == null) {
                    ResultadoHistorialVpn.Exito(emptyList())
                } else {
                    ResultadoHistorialVpn.Exito(cuerpo)
                }
            } else if (respuesta.code() >= 500) {
                ResultadoHistorialVpn.Error(
                    "Ocurrió un problema en el servidor. Intenta nuevamente."
                )
            } else {
                ResultadoHistorialVpn.Error(
                    "No se pudo cargar el historial de red. Intenta nuevamente."
                )
            }
        } catch (excepcion: SocketTimeoutException) {
            ResultadoHistorialVpn.Error(
                "El servidor tardó demasiado en responder. Intenta actualizar nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoHistorialVpn.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoHistorialVpn.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }
}

sealed class ResultadoVpn {

    data class Exito(
        val datos: SesionVpnRespuesta
    ) : ResultadoVpn()

    data class Error(
        val mensaje: String
    ) : ResultadoVpn()

    data class NoAutorizado(
        val mensaje: String
    ) : ResultadoVpn()

    object SinSesionActiva : ResultadoVpn()
}

sealed class ResultadoHistorialVpn {

    data class Exito(
        val sesiones: List<SesionVpnRespuesta>
    ) : ResultadoHistorialVpn()

    data class Error(
        val mensaje: String
    ) : ResultadoHistorialVpn()

    data class NoAutorizado(
        val mensaje: String
    ) : ResultadoHistorialVpn()
}