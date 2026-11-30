# AppHub
Tienda de APKs tipo ReVanced Manager, basada en GitHub.

## 1. Compilar el APK
Sube todo a GitHub → pestaña **Actions** → "Build APK" → descarga el artefacto **AppHub-apk**.

## 2. Configurar
En `MainActivity.kt` cambia `CATALOG_URL` por tu `usuario/repositorio`.

## 3. Subir apps
1. Crea un **Release** en tu repo y adjunta el `.apk`.
2. Añade/edita la entrada en `apps.json` (nombre, package, version, versionCode, link del apk).
3. Haz commit. La app mostrará "Actualizar" si el `versionCode` es mayor al instalado.
