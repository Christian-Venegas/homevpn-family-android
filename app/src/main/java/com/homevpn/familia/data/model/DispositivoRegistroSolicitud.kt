package com.homevpn.familia.data.model

data class DispositivoRegistroSolicitud(
    val appDeviceId: String,
    val nombreDispositivo: String? = null,
    val modeloDispositivo: String? = null,
    val versionAndroid: String? = null,
    val clavePublicaVpn: String? = null
)