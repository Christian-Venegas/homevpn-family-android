package com.homevpn.familia.data.model

data class CrearUsuarioAdminSolicitud(
    val nombresCompletos: String,
    val nombreUsuario: String,
    val contrasena: String,
    val telefono: String? = null,
    val fechaExpiracion: String? = null
)