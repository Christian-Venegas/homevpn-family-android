package com.homevpn.familia.data.model

data class LoginRespuesta(
    val token: String?,
    val tipoToken: String?,
    val nombreUsuario: String?,
    val rol: String?,
    val estado: String?,
    val expiracionMinutos: Long?
)