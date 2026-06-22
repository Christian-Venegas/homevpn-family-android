package com.homevpn.familia.data.api

import com.homevpn.familia.data.model.DispositivoAdminRespuesta
import com.homevpn.familia.data.model.EstadoUsuarioRespuesta
import com.homevpn.familia.data.model.LoginRespuesta
import com.homevpn.familia.data.model.LoginSolicitud
import com.homevpn.familia.data.model.SesionVpnRespuesta
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.PUT

import com.homevpn.familia.data.model.UsuarioAdminRespuesta
import com.homevpn.familia.data.model.CrearUsuarioAdminSolicitud

import com.homevpn.familia.data.model.DispositivoRegistroSolicitud
import com.homevpn.familia.data.model.DispositivoUsuarioRespuesta

import com.homevpn.familia.data.model.RenovarUsuarioAdminSolicitud

import com.homevpn.familia.data.model.RestablecerContrasenaAdminSolicitud

interface HomeVpnApi {

    @POST("api/autenticacion/login")
    suspend fun login(
        @Body solicitud: LoginSolicitud
    ): Response<LoginRespuesta>

    @GET("api/usuario/estado")
    suspend fun obtenerEstadoUsuario(): Response<EstadoUsuarioRespuesta>

    @POST("api/usuario/vpn/conectar")
    suspend fun conectarVpn(): Response<SesionVpnRespuesta>

    @GET("api/usuario/vpn/sesion-actual")
    suspend fun obtenerSesionActual(): Response<SesionVpnRespuesta>

    @POST("api/usuario/vpn/desconectar")
    suspend fun desconectarVpn(): Response<SesionVpnRespuesta>

    @GET("api/usuario/vpn/mis-sesiones")
    suspend fun obtenerHistorialVpn(): Response<List<SesionVpnRespuesta>>

    @GET("api/admin/dispositivos")
    suspend fun adminListarDispositivos(): Response<List<DispositivoAdminRespuesta>>

    @GET("api/admin/dispositivos/pendientes")
    suspend fun adminListarDispositivosPendientes(): Response<List<DispositivoAdminRespuesta>>

    @POST("api/admin/dispositivos/{id}/aprobar")
    suspend fun adminAprobarDispositivo(
        @Path("id") id: Long
    ): Response<DispositivoAdminRespuesta>

    @POST("api/admin/dispositivos/{id}/rechazar")
    suspend fun adminRechazarDispositivo(
        @Path("id") id: Long
    ): Response<DispositivoAdminRespuesta>

    @POST("api/admin/dispositivos/{id}/revocar")
    suspend fun adminRevocarDispositivo(
        @Path("id") id: Long
    ): Response<DispositivoAdminRespuesta>

    @GET("api/admin/vpn/sesiones")
    suspend fun adminListarSesionesVpn(): Response<List<SesionVpnRespuesta>>

    @GET("api/admin/usuarios")
    suspend fun adminListarUsuarios(): Response<List<UsuarioAdminRespuesta>>

    @POST("api/admin/usuarios/{id}/activar")
    suspend fun adminActivarUsuario(
        @Path("id") id: Long
    ): Response<UsuarioAdminRespuesta>

    @POST("api/admin/usuarios/{id}/suspender")
    suspend fun adminSuspenderUsuario(
        @Path("id") id: Long
    ): Response<UsuarioAdminRespuesta>

    @POST("api/admin/usuarios/{id}/bloquear")
    suspend fun adminBloquearUsuario(
        @Path("id") id: Long
    ): Response<UsuarioAdminRespuesta>

    @POST("api/admin/usuarios")
    suspend fun adminCrearUsuarioFamiliar(
        @Body solicitud: CrearUsuarioAdminSolicitud
    ): Response<UsuarioAdminRespuesta>

    @POST("api/usuario/dispositivos/registrar")
    suspend fun registrarDispositivoUsuario(
        @Body solicitud: DispositivoRegistroSolicitud
    ): Response<DispositivoUsuarioRespuesta>

    @GET("api/usuario/dispositivos/mis-dispositivos")
    suspend fun listarMisDispositivos(): Response<List<DispositivoUsuarioRespuesta>>

    @POST("api/admin/dispositivos/{id}/reactivar")
    suspend fun adminReactivarDispositivo(
        @Path("id") id: Long
    ): Response<DispositivoAdminRespuesta>

    @POST("api/admin/usuarios/{id}/renovar")
    suspend fun adminRenovarUsuario(
        @Path("id") id: Long,
        @Body solicitud: RenovarUsuarioAdminSolicitud
    ): Response<UsuarioAdminRespuesta>

    @POST("api/admin/usuarios/{id}/restablecer-contrasena")
    suspend fun adminRestablecerContrasena(
        @Path("id") id: Long,
        @Body solicitud: RestablecerContrasenaAdminSolicitud
    ): Response<UsuarioAdminRespuesta>

    @PUT("api/admin/dispositivos/{id}/desvincular")
    suspend fun adminDesvincularDispositivo(
        @Path("id") id: Long
    ): Response<DispositivoAdminRespuesta>

}