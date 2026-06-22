package com.homevpn.familia.vpn

import android.content.Context
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets

class WireGuardManager(
    context: Context
) {

    private val backend: GoBackend = GoBackend(context.applicationContext)

    private val tunnel: Tunnel = HomeVpnTunnel(
        WireGuardLocalConfig.NOMBRE_TUNEL
    )

    suspend fun conectarConConfigPrueba(): ResultadoWireGuard {
        return withContext(Dispatchers.IO) {
            try {
                val config = convertirTextoAConfig(
                    WireGuardLocalConfig.CONFIG_PRUEBA
                )

                backend.setState(
                    tunnel,
                    Tunnel.State.UP,
                    config
                )

                ResultadoWireGuard.Exito(
                    "Tunel WireGuard iniciado correctamente."
                )
            } catch (excepcion: Exception) {
                ResultadoWireGuard.Error(
                    excepcion.message
                        ?: "No se pudo iniciar el tunel WireGuard."
                )
            }
        }
    }

    suspend fun desconectar(): ResultadoWireGuard {
        return withContext(Dispatchers.IO) {
            try {
                backend.setState(
                    tunnel,
                    Tunnel.State.DOWN,
                    null
                )

                ResultadoWireGuard.Exito(
                    "Tunel WireGuard detenido correctamente."
                )
            } catch (excepcion: Exception) {
                ResultadoWireGuard.Error(
                    excepcion.message
                        ?: "No se pudo detener el tunel WireGuard."
                )
            }
        }
    }

    suspend fun obtenerEstado(): ResultadoEstadoWireGuard {
        return withContext(Dispatchers.IO) {
            try {
                val estado = backend.getState(tunnel)

                ResultadoEstadoWireGuard.Exito(
                    estado.name
                )
            } catch (excepcion: Exception) {
                ResultadoEstadoWireGuard.Error(
                    excepcion.message
                        ?: "No se pudo consultar el estado WireGuard."
                )
            }
        }
    }

    private fun convertirTextoAConfig(
        textoConfig: String
    ): Config {
        val bytes = textoConfig
            .trimIndent()
            .trim()
            .toByteArray(StandardCharsets.UTF_8)

        val inputStream = ByteArrayInputStream(bytes)

        return Config.parse(inputStream)
    }

    private class HomeVpnTunnel(
        private val nombreTunel: String
    ) : Tunnel {

        override fun getName(): String {
            return nombreTunel
        }

        override fun onStateChange(
            newState: Tunnel.State
        ) {
            // Luego podemos usar esto para actualizar UI o logs internos.
        }
    }
}

sealed class ResultadoWireGuard {
    data class Exito(
        val mensaje: String
    ) : ResultadoWireGuard()

    data class Error(
        val mensaje: String
    ) : ResultadoWireGuard()
}

sealed class ResultadoEstadoWireGuard {
    data class Exito(
        val estado: String
    ) : ResultadoEstadoWireGuard()

    data class Error(
        val mensaje: String
    ) : ResultadoEstadoWireGuard()
}