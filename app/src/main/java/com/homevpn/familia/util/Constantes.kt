package com.homevpn.familia.util

object Constantes {

    /*
     URL para probar desde un celular fisico conectado
     a la misma red que tu PC.

     Segun tu ipconfig, tu IP local actual es:
     192.168.101.12
    */
    const val BASE_URL_FISICO = "http://192.168.101.3:8080/"

    /*
     URL para probar desde el emulador de Android Studio.

     En el emulador, 10.0.2.2 apunta al localhost de tu PC.
    */
    const val BASE_URL_EMULADOR = "http://10.0.2.2:8080/"

    /*
     Cambia esta constante segun donde estes probando.

     Si usas celular fisico:
     BASE_URL = BASE_URL_FISICO

     Si usas emulador:
     BASE_URL = BASE_URL_EMULADOR
    */
    const val BASE_URL = BASE_URL_FISICO
}