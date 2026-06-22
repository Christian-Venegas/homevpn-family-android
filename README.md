# HomeVPN Family Android

Aplicación Android nativa desarrollada para HomeVPN Family, un sistema de control de acceso seguro orientado a la gestión de usuarios, dispositivos autorizados y sesiones de red privada.

## Descripción

HomeVPN Family Android es la aplicación móvil cliente del sistema HomeVPN Family. Permite a usuarios y administradores interactuar con el backend mediante una API REST, gestionando autenticación, registro de dispositivos, estado de acceso, administración de usuarios y control de dispositivos autorizados.

El proyecto contempla escenarios reales como aprobación de dispositivos, rechazo de solicitudes, revocación de acceso, reactivación, desvinculación de equipos, cambio de celular, dispositivo perdido o robado, y restablecimiento de contraseña desde el panel administrador.

## Tecnologías utilizadas

- Android Studio
- Kotlin
- Java/Kotlin Android
- Retrofit
- Coroutines
- RecyclerView
- XML Layouts
- JWT Session Handling
- Logcat
- REST API
- WireGuard Android Backend

## Funcionalidades principales

### Usuario

- Inicio de sesión.
- Consulta de estado de cuenta.
- Visualización del estado del dispositivo.
- Registro de dispositivo.
- Consulta de permiso para acceder a la red.
- Acceso a pantalla principal de red.
- Consulta de sesión actual.
- Historial de sesiones.
- Cierre de sesión con confirmación.

### Administrador

- Panel principal de administración.
- Listado de usuarios autorizados.
- Creación de usuarios.
- Suspensión, bloqueo y activación de usuarios.
- Renovación de acceso.
- Restablecimiento de contraseña.
- Listado de dispositivos pendientes.
- Aprobación de dispositivos.
- Rechazo de solicitudes.
- Listado general de dispositivos.
- Revocación de dispositivos.
- Reactivación de dispositivos.
- Desvinculación de dispositivos.
- Confirmaciones antes de acciones sensibles.
- Visualización de sesiones de red.

## Gestión de dispositivos

El sistema maneja diferentes estados de dispositivos:

- `PENDIENTE`: dispositivo registrado esperando aprobación.
- `APROBADO`: dispositivo autorizado.
- `RECHAZADO`: solicitud rechazada por el administrador.
- `REVOCADO`: acceso retirado por seguridad.
- `DESVINCULADO`: dispositivo separado para permitir registrar otro equipo.

## Seguridad y control de acceso

La aplicación consume una API REST protegida mediante autenticación JWT. El token de sesión se almacena localmente y se utiliza para autenticar las solicitudes hacia el backend.

También se implementaron validaciones para evitar acciones no autorizadas y mensajes amigables para el usuario final, evitando mostrar errores técnicos como códigos HTTP directamente en pantalla.

## Integración con backend

Esta aplicación se conecta con el backend de HomeVPN Family, desarrollado con Java 21, Spring Boot y PostgreSQL.

Repositorio backend:

```text
homevpn-family-backend