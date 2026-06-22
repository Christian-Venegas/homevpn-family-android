package com.homevpn.familia.ui.admin.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.homevpn.familia.R
import com.homevpn.familia.data.model.UsuarioAdminRespuesta

class UsuarioAdminAdapter(
    private val listener: UsuarioAdminListener
) : RecyclerView.Adapter<UsuarioAdminAdapter.UsuarioViewHolder>() {

    private val usuarios: MutableList<UsuarioAdminRespuesta> = mutableListOf()

    fun actualizarDatos(nuevosUsuarios: List<UsuarioAdminRespuesta>) {
        usuarios.clear()
        usuarios.addAll(nuevosUsuarios)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): UsuarioViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_usuario_admin, parent, false)

        return UsuarioViewHolder(vista)
    }

    override fun onBindViewHolder(
        holder: UsuarioViewHolder,
        position: Int
    ) {
        val usuario = usuarios[position]
        holder.bind(usuario, listener)
    }

    override fun getItemCount(): Int {
        return usuarios.size
    }

    class UsuarioViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvTitulo: TextView = itemView.findViewById(R.id.tvUsuarioTitulo)
        private val tvEstado: TextView = itemView.findViewById(R.id.tvUsuarioEstado)
        private val tvDetalle: TextView = itemView.findViewById(R.id.tvUsuarioDetalle)

        private val btnActivar: Button = itemView.findViewById(R.id.btnActivarUsuarioItem)
        private val btnSuspender: Button = itemView.findViewById(R.id.btnSuspenderUsuarioItem)
        private val btnBloquear: Button = itemView.findViewById(R.id.btnBloquearUsuarioItem)

        private val btnRenovar1Mes: Button = itemView.findViewById(R.id.btnRenovar1MesItem)
        private val btnRenovar3Meses: Button = itemView.findViewById(R.id.btnRenovar3MesesItem)
        private val btnRenovar1Anio: Button = itemView.findViewById(R.id.btnRenovar1AnioItem)
        private val btnSinExpiracion: Button = itemView.findViewById(R.id.btnSinExpiracionItem)

        private val btnRestablecerContrasena: Button =
            itemView.findViewById(R.id.btnRestablecerContrasenaItem)

        fun bind(
            usuario: UsuarioAdminRespuesta,
            listener: UsuarioAdminListener
        ) {
            val idUsuario = usuario.id
            val estado = usuario.estado ?: "-"
            val rol = usuario.rol ?: "-"
            val rolVisible = convertirRolVisible(rol)

            tvTitulo.text = usuario.nombreUsuario ?: "Usuario sin nombre"
            tvEstado.text = "Estado: $estado"

            if (estado.equals("ACTIVO", ignoreCase = true)) {
                tvEstado.setTextColor(Color.parseColor("#16A34A"))
            } else {
                tvEstado.setTextColor(Color.parseColor("#DC2626"))
            }

            tvDetalle.text = """
                ID: ${usuario.id ?: "-"}
                Nombre: ${usuario.nombresCompletos ?: "-"}
                Usuario: ${usuario.nombreUsuario ?: "-"}
                Teléfono: ${usuario.telefono ?: "-"}
                Rol: $rolVisible
                Expira: ${usuario.fechaExpiracion ?: "Sin expiración"}
                Creado en: ${usuario.creadoEn ?: "-"}
                Actualizado en: ${usuario.actualizadoEn ?: "-"}
            """.trimIndent()

            val tieneId = idUsuario != null
            val esAdmin = rol.equals("ADMIN", ignoreCase = true)

            btnActivar.isEnabled = tieneId
            btnSuspender.isEnabled = tieneId && !esAdmin
            btnBloquear.isEnabled = tieneId && !esAdmin

            btnRenovar1Mes.isEnabled = tieneId && !esAdmin
            btnRenovar3Meses.isEnabled = tieneId && !esAdmin
            btnRenovar1Anio.isEnabled = tieneId && !esAdmin
            btnSinExpiracion.isEnabled = tieneId && !esAdmin
            btnRestablecerContrasena.isEnabled = tieneId && !esAdmin

            if (idUsuario != null) {
                btnActivar.setOnClickListener {
                    listener.onActivarUsuario(idUsuario)
                }

                btnSuspender.setOnClickListener {
                    listener.onSuspenderUsuario(idUsuario)
                }

                btnBloquear.setOnClickListener {
                    listener.onBloquearUsuario(idUsuario)
                }

                btnRenovar1Mes.setOnClickListener {
                    listener.onRenovarUsuario(idUsuario, "1_MES")
                }

                btnRenovar3Meses.setOnClickListener {
                    listener.onRenovarUsuario(idUsuario, "3_MESES")
                }

                btnRenovar1Anio.setOnClickListener {
                    listener.onRenovarUsuario(idUsuario, "1_ANIO")
                }

                btnSinExpiracion.setOnClickListener {
                    listener.onRenovarUsuario(idUsuario, "SIN_EXPIRACION")
                }

                btnRestablecerContrasena.setOnClickListener {
                    listener.onRestablecerContrasena(idUsuario)
                }
            }
        }

        private fun convertirRolVisible(
            rol: String
        ): String {
            return when (rol.uppercase()) {
                "ADMIN" -> "Administrador"
                "FAMILIAR" -> "Usuario autorizado"
                "USUARIO" -> "Usuario autorizado"
                "CLIENTE" -> "Cliente autorizado"
                else -> rol
            }
        }
    }

    interface UsuarioAdminListener {
        fun onActivarUsuario(idUsuario: Long)
        fun onSuspenderUsuario(idUsuario: Long)
        fun onBloquearUsuario(idUsuario: Long)
        fun onRenovarUsuario(idUsuario: Long, tipo: String)

        fun onRestablecerContrasena(idUsuario: Long)
    }
}