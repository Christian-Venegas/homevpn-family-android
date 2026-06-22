package com.homevpn.familia.data.model

data class DispositivoUsuarioRespuesta(
    val id: Long? = null,
    val usuarioId: Long? = null,
    val nombreUsuario: String? = null,
    val appDeviceId: String? = null,
    val nombreDispositivo: String? = null,
    val modeloDispositivo: String? = null,
    val versionAndroid: String? = null,
    val ipVpn: String? = null,
    val estado: String? = null,
    val registradoEn: String? = null,
    val aprobadoEn: String? = null,
    val rechazadoEn: String? = null,
    val revocadoEn: String? = null,
    val ultimoContactoEn: String? = null
)