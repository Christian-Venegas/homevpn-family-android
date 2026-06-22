package com.homevpn.familia.data.session

import android.content.Context

class SessionManager(
    context: Context
) {

    private val preferencias = context.getSharedPreferences(
        "homevpn_session",
        Context.MODE_PRIVATE
    )

    fun guardarSesion(
        token: String,
        nombreUsuario: String,
        rol: String,
        estado: String
    ) {
        preferencias.edit()
            .putString(CLAVE_TOKEN, token)
            .putString(CLAVE_NOMBRE_USUARIO, nombreUsuario)
            .putString(CLAVE_ROL, rol)
            .putString(CLAVE_ESTADO, estado)
            .apply()
    }

    fun obtenerToken(): String? {
        return preferencias.getString(CLAVE_TOKEN, null)
    }

    fun obtenerNombreUsuario(): String? {
        return preferencias.getString(CLAVE_NOMBRE_USUARIO, null)
    }

    fun obtenerRol(): String? {
        return preferencias.getString(CLAVE_ROL, null)
    }

    fun obtenerEstado(): String? {
        return preferencias.getString(CLAVE_ESTADO, null)
    }

    fun haySesionActiva(): Boolean {
        val token = obtenerToken()
        return !token.isNullOrBlank()
    }

    fun cerrarSesion() {
        preferencias.edit()
            .clear()
            .apply()
    }

    companion object {
        private const val CLAVE_TOKEN = "token"
        private const val CLAVE_NOMBRE_USUARIO = "nombre_usuario"
        private const val CLAVE_ROL = "rol"
        private const val CLAVE_ESTADO = "estado"
    }
}