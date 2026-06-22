package com.homevpn.familia.ui.admin.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.homevpn.familia.R
import com.homevpn.familia.data.model.SesionVpnRespuesta

class SesionVpnAdminAdapter : RecyclerView.Adapter<SesionVpnAdminAdapter.SesionVpnViewHolder>() {

    private val sesiones: MutableList<SesionVpnRespuesta> = mutableListOf()

    fun actualizarDatos(nuevasSesiones: List<SesionVpnRespuesta>) {
        sesiones.clear()
        sesiones.addAll(nuevasSesiones)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SesionVpnViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sesion_vpn_admin, parent, false)

        return SesionVpnViewHolder(
            tvTitulo = vista.findViewById(R.id.tvSesionTitulo),
            tvEstado = vista.findViewById(R.id.tvSesionEstado),
            tvDetalle = vista.findViewById(R.id.tvSesionDetalle)
        )
    }

    override fun onBindViewHolder(
        holder: SesionVpnViewHolder,
        position: Int
    ) {
        val sesion = sesiones[position]

        val estado = sesion.estado ?: "-"
        val bytesEnviadosTexto = formatearBytes(sesion.bytesEnviados)
        val bytesRecibidosTexto = formatearBytes(sesion.bytesRecibidos)

        holder.tvTitulo.text = "Sesión ID: ${sesion.id ?: "-"}"

        holder.tvEstado.text = "Estado: $estado"

        if (estado.equals("CONECTADA", ignoreCase = true)) {
            holder.tvEstado.setTextColor(Color.parseColor("#16A34A"))
        } else {
            holder.tvEstado.setTextColor(Color.parseColor("#DC2626"))
        }

        holder.tvDetalle.text = """
            Usuario ID: ${sesion.usuarioId ?: "-"}
            Usuario: ${sesion.nombreUsuario ?: "-"}
            Dispositivo ID: ${sesion.dispositivoId ?: "-"}
            Dispositivo: ${sesion.nombreDispositivo ?: "-"}
            App Device ID: ${sesion.appDeviceId ?: "-"}
            IP de red: ${sesion.ipVpn ?: "-"}
            
            Conectado en: ${sesion.conectadoEn ?: "-"}
            Desconectado en: ${sesion.desconectadoEn ?: "-"}
            Motivo desconexión: ${sesion.motivoDesconexion ?: "-"}
            
            Bytes enviados: $bytesEnviadosTexto
            Bytes recibidos: $bytesRecibidosTexto
            
            Creado en: ${sesion.creadoEn ?: "-"}
            Actualizado en: ${sesion.actualizadoEn ?: "-"}
        """.trimIndent()
    }

    override fun getItemCount(): Int {
        return sesiones.size
    }

    private fun formatearBytes(bytes: Long?): String {
        if (bytes == null) {
            return "-"
        }

        if (bytes < 1024) {
            return "$bytes B"
        }

        val kilobytes = bytes / 1024.0

        if (kilobytes < 1024) {
            return String.format("%.2f KB", kilobytes)
        }

        val megabytes = kilobytes / 1024.0

        if (megabytes < 1024) {
            return String.format("%.2f MB", megabytes)
        }

        val gigabytes = megabytes / 1024.0

        return String.format("%.2f GB", gigabytes)
    }

    class SesionVpnViewHolder(
        val tvTitulo: TextView,
        val tvEstado: TextView,
        val tvDetalle: TextView
    ) : RecyclerView.ViewHolder(tvTitulo.rootView)
}