package com.homevpn.familia.util

import android.content.Context
import java.util.UUID

class DeviceIdManager(
    context: Context
) {

    private val preferencias = context.getSharedPreferences(
        "homevpn_device",
        Context.MODE_PRIVATE
    )

    fun obtenerAppDeviceId(): String {
        val existente = preferencias.getString(CLAVE_APP_DEVICE_ID, null)

        if (!existente.isNullOrBlank()) {
            return existente
        }

        val nuevo = UUID.randomUUID().toString()

        preferencias.edit()
            .putString(CLAVE_APP_DEVICE_ID, nuevo)
            .apply()

        return nuevo
    }

    companion object {
        private const val CLAVE_APP_DEVICE_ID = "app_device_id"
    }
}