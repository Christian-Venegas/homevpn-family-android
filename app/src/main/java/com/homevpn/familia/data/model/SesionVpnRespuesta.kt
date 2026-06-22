package com.homevpn.familia.data.model

data class SesionVpnRespuesta(
    val id: Long? = null,
    val usuarioId: Long? = null,
    val nombreUsuario: String? = null,
    val dispositivoId: Long? = null,
    val appDeviceId: String? = null,
    val nombreDispositivo: String? = null,
    val estado: String? = null,
    val ipVpn: String? = null,
    val conectadoEn: String? = null,
    val desconectadoEn: String? = null,
    val bytesEnviados: Long? = null,
    val bytesRecibidos: Long? = null,
    val motivoDesconexion: String? = null,
    val creadoEn: String? = null,
    val actualizadoEn: String? = null
)