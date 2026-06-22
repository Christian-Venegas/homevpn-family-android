package com.homevpn.familia.data.api

import android.content.Context
import com.homevpn.familia.data.session.SessionManager
import com.homevpn.familia.util.Constantes
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private lateinit var sessionManager: SessionManager

    fun inicializar(context: Context) {
        sessionManager = SessionManager(context.applicationContext)
    }

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        val interceptor = HttpLoggingInterceptor()

        /*
         IMPORTANTE:
         BASIC solo muestra metodo, URL y codigo HTTP.
         No muestra Authorization.
         No muestra token.
         No muestra contrasena.
         No muestra body JSON.
        */
        interceptor.level = HttpLoggingInterceptor.Level.BASIC

        interceptor
    }

    private val authInterceptor: Interceptor = object : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val solicitudOriginal = chain.request()
            val ruta = solicitudOriginal.url.encodedPath

            val esLogin = ruta == "/api/autenticacion/login"

            if (esLogin) {
                return chain.proceed(solicitudOriginal)
            }

            val token = if (::sessionManager.isInitialized) {
                sessionManager.obtenerToken()
            } else {
                null
            }

            if (token.isNullOrBlank()) {
                return chain.proceed(solicitudOriginal)
            }

            val nuevaSolicitud = solicitudOriginal.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()

            return chain.proceed(nuevaSolicitud)
        }
    }

    private val clienteHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(Constantes.BASE_URL)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val homeVpnApi: HomeVpnApi by lazy {
        retrofit.create(HomeVpnApi::class.java)
    }
}