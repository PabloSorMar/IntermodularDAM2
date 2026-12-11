# Aplicación Android (Capacitor)

La app Android reutiliza las pantallas Ionic y el servicio de autenticación del cliente web.

## Preparar el proyecto Android

1. Instala dependencias en `IntermodularDAM/` con `npm ci`.
2. Añade/sincroniza la plataforma con `npx cap add android` y `npx cap sync android`.
3. En Android Studio instala Android SDK y un emulador o conecta un dispositivo.
4. En un terminal PowerShell situado en la raíz del repositorio, arranca el backend con HTTP solo para el emulador local:
   ```powershell
   $env:SSL_ENABLED = 'false'
   $env:BACKEND_PORT = '8080'
   Set-Location .\backend
   .\mvnw.cmd spring-boot:run
   ```
   Usa un terminal separado para que el backend permanezca ejecutándose. Si defines `CORS_ALLOWED_ORIGINS`, incluye `https://localhost` (origen Android de Capacitor) además de los orígenes web.
5. Desde `IntermodularDAM/`, genera el cliente de desarrollo y sincroniza Android permitiendo cleartext solo para esta configuración local:
   ```powershell
   npm run build -- --configuration development
   $env:CAPACITOR_DEV_HTTP = 'true'
   npx cap sync android
   Remove-Item Env:CAPACITOR_DEV_HTTP
   ```
   El emulador Android alcanza el host de desarrollo mediante `10.0.2.2`; por eso `environment.ts` apunta a `http://10.0.2.2:8080/api`. En un teléfono físico, sustituye `10.0.2.2` por la IP/hostname LAN del equipo.
6. Para una versión real, sustituye `https://api.example.com/api` en `environment.prod.ts` por la URL HTTPS publicada, compila en producción y sincroniza sin `CAPACITOR_DEV_HTTP`. El certificado debe ser válido y confiable. No habilites HTTP ni desactives la validación TLS en producción.
7. Abre el proyecto con `npx cap open android`. Desde Android Studio compila y ejecuta el APK.

En web, Angular sigue llamando a `/api` mediante el proxy de desarrollo. En Android, `AuthService` usa `nativeApiBaseUrl` para no intentar resolver `/api` contra el servidor local de Capacitor. El permiso de HTTP queda desactivado si no se define explícitamente `CAPACITOR_DEV_HTTP=true` al sincronizar.

El inicio de sesión móvil usa `POST /api/auth/login` y muestra el usuario/rol devueltos por el backend. Este es el esqueleto del Hito 60; todavía no incluye listado offline ni caché local.
