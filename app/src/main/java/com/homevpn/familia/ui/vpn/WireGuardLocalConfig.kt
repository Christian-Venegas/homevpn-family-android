package com.homevpn.familia.vpn

object WireGuardLocalConfig {

    const val NOMBRE_TUNEL = "homevpn-family"

    const val CONFIG_PRUEBA = """
[Interface]
PrivateKey = TU_CLAVE_PRIVADA_ANDROID
Address = 10.8.0.2/32
DNS = 1.1.1.1

[Peer]
PublicKey = CLAVE_PUBLICA_SERVIDOR_CASA
AllowedIPs = 0.0.0.0/0
Endpoint = IP_PUBLICA_O_DDNS_DE_TU_CASA:51820
PersistentKeepalive = 25
"""
}