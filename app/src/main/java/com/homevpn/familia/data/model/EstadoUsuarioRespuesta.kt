package com.homevpn.familia.data.model

data class EstadoUsuarioRespuesta(
    val usuario: UsuarioEstadoRespuesta? = null,
    val dispositivos: List<DispositivoEstadoRespuesta> = emptyList(),
    val tieneDispositivoAprobado: Boolean? = null,
    val puedeRegistrarDispositivo: Boolean? = null,
    val puedeConectarVpn: Boolean? = null,
    val mensaje: String? = null
)