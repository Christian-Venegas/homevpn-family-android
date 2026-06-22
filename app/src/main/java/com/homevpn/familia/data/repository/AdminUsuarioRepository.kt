package com.homevpn.familia.data.repository

import com.homevpn.familia.data.api.HomeVpnApi
import com.homevpn.familia.data.model.CrearUsuarioAdminSolicitud
import com.homevpn.familia.data.model.RenovarUsuarioAdminSolicitud
import com.homevpn.familia.data.model.UsuarioAdminRespuesta
import java.net.SocketTimeoutException
import java.net.UnknownHostException

import com.homevpn.familia.data.model.RestablecerContrasenaAdminSolicitud

class AdminUsuarioRepository(
    private val api: HomeVpnApi
) {

    suspend fun listarUsuarios(): ResultadoListaUsuariosAdmin {
        return try {
            val respuesta = api.adminListarUsuarios()

            if (respuesta.code() == 401 || respuesta.code() == 403) {
                ResultadoListaUsuariosAdmin.NoAutorizado(
                    "Tu sesión expiró. Inicia sesión nuevamente."
                )
            } else if (respuesta.isSuccessful) {
                ResultadoListaUsuariosAdmin.Exito(
                    respuesta.body() ?: emptyList()
                )
            } else {
                ResultadoListaUsuariosAdmin.Error(
                    mensajeErrorAdminUsuario(
                        codigoHttp = respuesta.code(),
                        accion = "cargar los usuarios autorizados"
                    )
                )
            }
        } catch (excepcion: SocketTimeoutException) {
            ResultadoListaUsuariosAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoListaUsuariosAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoListaUsuariosAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun activarUsuario(
        id: Long
    ): ResultadoAccionUsuarioAdmin {
        return try {
            val respuesta = api.adminActivarUsuario(id)

            procesarAccionUsuario(
                codigo = respuesta.code(),
                esExitosa = respuesta.isSuccessful,
                cuerpo = respuesta.body(),
                accion = "activar el usuario"
            )
        } catch (excepcion: SocketTimeoutException) {
            ResultadoAccionUsuarioAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun restablecerContrasena(
        id: Long,
        nuevaContrasena: String
    ): ResultadoAccionUsuarioAdmin {
        return try {
            val solicitud = RestablecerContrasenaAdminSolicitud(
                nuevaContrasena = nuevaContrasena
            )

            val respuesta = api.adminRestablecerContrasena(
                id = id,
                solicitud = solicitud
            )

            procesarAccionUsuario(
                codigo = respuesta.code(),
                esExitosa = respuesta.isSuccessful,
                cuerpo = respuesta.body(),
                accion = "restablecer la contraseña"
            )
        } catch (excepcion: java.net.SocketTimeoutException) {
            ResultadoAccionUsuarioAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: java.net.UnknownHostException) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun suspenderUsuario(
        id: Long
    ): ResultadoAccionUsuarioAdmin {
        return try {
            val respuesta = api.adminSuspenderUsuario(id)

            procesarAccionUsuario(
                codigo = respuesta.code(),
                esExitosa = respuesta.isSuccessful,
                cuerpo = respuesta.body(),
                accion = "suspender el usuario"
            )
        } catch (excepcion: SocketTimeoutException) {
            ResultadoAccionUsuarioAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun bloquearUsuario(
        id: Long
    ): ResultadoAccionUsuarioAdmin {
        return try {
            val respuesta = api.adminBloquearUsuario(id)

            procesarAccionUsuario(
                codigo = respuesta.code(),
                esExitosa = respuesta.isSuccessful,
                cuerpo = respuesta.body(),
                accion = "bloquear el usuario"
            )
        } catch (excepcion: SocketTimeoutException) {
            ResultadoAccionUsuarioAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun crearUsuarioFamiliar(
        nombresCompletos: String,
        nombreUsuario: String,
        contrasena: String,
        telefono: String?,
        fechaExpiracion: String?
    ): ResultadoAccionUsuarioAdmin {
        return try {
            val solicitud = CrearUsuarioAdminSolicitud(
                nombresCompletos = nombresCompletos,
                nombreUsuario = nombreUsuario,
                contrasena = contrasena,
                telefono = telefono,
                fechaExpiracion = fechaExpiracion
            )

            val respuesta = api.adminCrearUsuarioFamiliar(solicitud)

            procesarAccionUsuario(
                codigo = respuesta.code(),
                esExitosa = respuesta.isSuccessful,
                cuerpo = respuesta.body(),
                accion = "crear el usuario autorizado"
            )
        } catch (excepcion: SocketTimeoutException) {
            ResultadoAccionUsuarioAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    suspend fun renovarUsuario(
        id: Long,
        fechaExpiracion: String?
    ): ResultadoAccionUsuarioAdmin {
        return try {
            val solicitud = RenovarUsuarioAdminSolicitud(
                fechaExpiracion = fechaExpiracion
            )

            val respuesta = api.adminRenovarUsuario(
                id = id,
                solicitud = solicitud
            )

            procesarAccionUsuario(
                codigo = respuesta.code(),
                esExitosa = respuesta.isSuccessful,
                cuerpo = respuesta.body(),
                accion = "renovar el acceso del usuario"
            )
        } catch (excepcion: SocketTimeoutException) {
            ResultadoAccionUsuarioAdmin.Error(
                "El servidor tardó demasiado en responder. Intenta nuevamente."
            )
        } catch (excepcion: UnknownHostException) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo encontrar el servidor. Revisa tu conexión."
            )
        } catch (excepcion: Exception) {
            ResultadoAccionUsuarioAdmin.Error(
                "No se pudo conectar con el servidor. Intenta nuevamente."
            )
        }
    }

    private fun procesarAccionUsuario(
        codigo: Int,
        esExitosa: Boolean,
        cuerpo: UsuarioAdminRespuesta?,
        accion: String
    ): ResultadoAccionUsuarioAdmin {
        if (codigo == 401 || codigo == 403) {
            return ResultadoAccionUsuarioAdmin.NoAutorizado(
                "Tu sesión expiró. Inicia sesión nuevamente."
            )
        }

        if (esExitosa) {
            if (cuerpo == null) {
                return ResultadoAccionUsuarioAdmin.Error(
                    "No se pudo confirmar la acción. Intenta nuevamente."
                )
            }

            return ResultadoAccionUsuarioAdmin.Exito(cuerpo)
        }

        return ResultadoAccionUsuarioAdmin.Error(
            mensajeErrorAdminUsuario(
                codigoHttp = codigo,
                accion = accion
            )
        )
    }

    private fun mensajeErrorAdminUsuario(
        codigoHttp: Int,
        accion: String
    ): String {
        return when (codigoHttp) {
            400 -> "No se pudo completar la acción. Revisa los datos ingresados."
            401 -> "Tu sesión expiró. Inicia sesión nuevamente."
            403 -> "No tienes permiso para realizar esta acción."
            404 -> "No se encontró el usuario solicitado."
            409 -> "No se pudo completar la acción porque ya existe un conflicto con este usuario."
            in 500..599 -> "Ocurrió un problema en el servidor. Intenta nuevamente."
            else -> "No se pudo $accion. Intenta nuevamente."
        }
    }
}

sealed class ResultadoListaUsuariosAdmin {
    data class Exito(
        val usuarios: List<UsuarioAdminRespuesta>
    ) : ResultadoListaUsuariosAdmin()

    data class Error(
        val mensaje: String
    ) : ResultadoListaUsuariosAdmin()

    data class NoAutorizado(
        val mensaje: String
    ) : ResultadoListaUsuariosAdmin()
}

sealed class ResultadoAccionUsuarioAdmin {
    data class Exito(
        val usuario: UsuarioAdminRespuesta
    ) : ResultadoAccionUsuarioAdmin()

    data class Error(
        val mensaje: String
    ) : ResultadoAccionUsuarioAdmin()

    data class NoAutorizado(
        val mensaje: String
    ) : ResultadoAccionUsuarioAdmin()
}