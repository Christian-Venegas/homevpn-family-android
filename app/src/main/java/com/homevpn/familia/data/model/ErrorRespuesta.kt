package com.homevpn.familia.data.model

data class ErrorRespuesta(
    val codigo: String?,
    val mensaje: String?,
    val estadoHttp: Int?,
    val ruta: String?,
    val fecha: String?,
    val detalles: List<String>?
)