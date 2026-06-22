package com.homevpn.familia.util

import android.app.Activity
import android.content.Intent
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.ui.login.LoginActivity

object NavegacionSesion {

    fun volverAlLoginLimpiandoPila(activity: Activity) {
        val intent = Intent(activity, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        activity.startActivity(intent)
        activity.finish()
    }

    fun cerrarSesionYVolverAlLogin(
        activity: Activity,
        sessionManager: SessionManager
    ) {
        sessionManager.cerrarSesion()
        volverAlLoginLimpiandoPila(activity)
    }
}