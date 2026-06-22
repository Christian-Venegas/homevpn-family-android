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

class DispositivoPendienteAdminAdapter(
    private val listener: DispositivoPendienteAdminListener
) : RecyclerView.Adapter<DispositivoPendienteAdminAdapter.DispositivoPendienteViewHolder>() {

    private val dispositivos: MutableList<DispositivoAdminRespuesta> = mutableListOf()

    fun actualizarDatos(nuevosDispositivos: List<DispositivoAdminRespuesta>) {
        dispositivos.clear()
        dispositivos.addAll(nuevosDispositivos)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DispositivoPendienteViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dispositivo_pendiente_admin, parent, false)

        return DispositivoPendienteViewHolder(vista)
    }

    override fun onBindViewHolder(
        holder: DispositivoPendienteViewHolder,
        position: Int
    ) {
        val dispositivo = dispositivos[position]
        holder.bind(dispositivo, listener)
    }

    override fun getItemCount(): Int {
        return dispositivos.size
    }

    class DispositivoPendienteViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvTitulo: TextView =
            itemView.findViewById(R.id.tvDispositivoPendienteTitulo)

        private val tvEstado: TextView =
            itemView.findViewById(R.id.tvDispositivoPendienteEstado)

        private val tvDetalle: TextView =
            itemView.findViewById(R.id.tvDispositivoPendienteDetalle)

        private val btnAprobar: Button =
            itemView.findViewById(R.id.btnAprobarDispositivoPendienteItem)

        private val btnRechazar: Button =
            itemView.findViewById(R.id.btnRechazarDispositivoPendienteItem)

        fun bind(
            dispositivo: DispositivoAdminRespuesta,
            listener: DispositivoPendienteAdminListener
        ) {
            val idDispositivo = dispositivo.id
            val estado = dispositivo.estado ?: "PENDIENTE"

            tvTitulo.text = dispositivo.nombreDispositivo ?: "Dispositivo pendiente"
            tvEstado.text = "Estado: $estado"

            when (estado.uppercase()) {
                "PENDIENTE" -> tvEstado.setTextColor(Color.parseColor("#D97706"))
                "APROBADO" -> tvEstado.setTextColor(Color.parseColor("#16A34A"))
                "RECHAZADO" -> tvEstado.setTextColor(Color.parseColor("#DC2626"))
                "REVOCADO" -> tvEstado.setTextColor(Color.parseColor("#DC2626"))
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
            """.trimIndent()

            if (idDispositivo == null) {
                btnAprobar.isEnabled = false
                btnRechazar.isEnabled = false
                return
            }

            btnAprobar.isEnabled = true
            btnRechazar.isEnabled = true

            btnAprobar.setOnClickListener {
                listener.onAprobarDispositivo(idDispositivo)
            }

            btnRechazar.setOnClickListener {
                listener.onRechazarDispositivo(idDispositivo)
            }
        }
    }

    interface DispositivoPendienteAdminListener {
        fun onAprobarDispositivo(idDispositivo: Long)
        fun onRechazarDispositivo(idDispositivo: Long)
    }
}