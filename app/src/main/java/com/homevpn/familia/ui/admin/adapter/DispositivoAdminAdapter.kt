package com.homevpn.familia.ui.admin.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.homevpn.familia.R
import com.homevpn.familia.data.model.DispositivoAdminRespuesta

class DispositivoAdminAdapter(
    private val listener: DispositivoAdminListener
) : RecyclerView.Adapter<DispositivoAdminAdapter.DispositivoViewHolder>() {

    private val dispositivos: MutableList<DispositivoAdminRespuesta> = mutableListOf()

    fun actualizarDatos(nuevosDispositivos: List<DispositivoAdminRespuesta>) {
        dispositivos.clear()
        dispositivos.addAll(nuevosDispositivos)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DispositivoViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dispositivo_admin, parent, false)

        return DispositivoViewHolder(vista)
    }

    override fun onBindViewHolder(
        holder: DispositivoViewHolder,
        position: Int
    ) {
        val dispositivo = dispositivos[position]
        holder.bind(dispositivo, listener)
    }

    override fun getItemCount(): Int {
        return dispositivos.size
    }

    class DispositivoViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvTitulo: TextView = itemView.findViewById(R.id.tvDispositivoTitulo)
        private val tvEstado: TextView = itemView.findViewById(R.id.tvDispositivoEstado)
        private val tvDetalle: TextView = itemView.findViewById(R.id.tvDispositivoDetalle)

        private val btnRevocar: Button = itemView.findViewById(R.id.btnRevocarDispositivoItem)
        private val btnReactivar: Button = itemView.findViewById(R.id.btnReactivarDispositivoItem)

        private val btnDesvincular: Button =
            itemView.findViewById(R.id.btnDesvincularDispositivoItem)

        fun bind(
            dispositivo: DispositivoAdminRespuesta,
            listener: DispositivoAdminListener
        ) {
            val idDispositivo = dispositivo.id
            val estado = dispositivo.estado ?: "-"

            tvTitulo.text = dispositivo.nombreDispositivo ?: "Dispositivo sin nombre"
            tvEstado.text = "Estado: $estado"

            when (estado.uppercase()) {
                "APROBADO" -> tvEstado.setTextColor(Color.parseColor("#16A34A"))
                "PENDIENTE" -> tvEstado.setTextColor(Color.parseColor("#D97706"))
                "REVOCADO" -> tvEstado.setTextColor(Color.parseColor("#DC2626"))
                "RECHAZADO" -> tvEstado.setTextColor(Color.parseColor("#DC2626"))
                "DESVINCULADO" -> tvEstado.setTextColor(Color.parseColor("#6B7280"))
                else -> tvEstado.setTextColor(Color.parseColor("#374151"))
            }

            tvDetalle.text = """
                ID: ${dispositivo.id ?: "-"}
                Usuario: ${dispositivo.nombreUsuario ?: "-"}
                Dispositivo: ${dispositivo.nombreDispositivo ?: "-"}
                Modelo: ${dispositivo.modeloDispositivo ?: "-"}
                Android: ${dispositivo.versionAndroid ?: "-"}
                App Device ID: ${dispositivo.appDeviceId ?: "-"}
                IP de red: ${dispositivo.ipVpn ?: "-"}
                
                Registrado en: ${dispositivo.registradoEn ?: "-"}
                Aprobado en: ${dispositivo.aprobadoEn ?: "-"}
                Rechazado en: ${dispositivo.rechazadoEn ?: "-"}
                Revocado en: ${dispositivo.revocadoEn ?: "-"}
            """.trimIndent()

            if (idDispositivo == null) {
                btnRevocar.isEnabled = false
                btnReactivar.isEnabled = false
                btnDesvincular.isEnabled = false
                return
            }

            btnDesvincular.isEnabled = true
            btnDesvincular.setOnClickListener {
                listener.onDesvincularDispositivo(idDispositivo)
            }

            if (estado.equals("REVOCADO", ignoreCase = true)) {
                btnRevocar.isEnabled = false
                btnReactivar.isEnabled = true

                btnReactivar.setOnClickListener {
                    listener.onReactivarDispositivo(idDispositivo)
                }
            } else if (estado.equals("DESVINCULADO", ignoreCase = true)) {
                btnRevocar.isEnabled = false
                btnReactivar.isEnabled = false
                btnDesvincular.isEnabled = false
            } else {
                btnRevocar.isEnabled = true
                btnReactivar.isEnabled = false

                btnRevocar.setOnClickListener {
                    listener.onRevocarDispositivo(idDispositivo)
                }
            }
        }
    }

    interface DispositivoAdminListener {
        fun onRevocarDispositivo(idDispositivo: Long)
        fun onReactivarDispositivo(idDispositivo: Long)

        fun onDesvincularDispositivo(idDispositivo: Long)
    }
}