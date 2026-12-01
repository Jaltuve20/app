# Remember 💕
App privada para compartir recuerdos en pareja (estilo feed).

## Demo (sin Firebase)
- Usuario: `mayodi`  ·  Contraseña: `1234`
- Los recuerdos se guardan en el teléfono.
- Más usuarios: edita `USERS` en `Data.kt`.

## Compilar
Sube a GitHub (rama `main`) → **Actions → Build APK → Run workflow** → descarga **Remember-apk**.

## Fase 2: Firebase
1. Crea un proyecto en console.firebase.google.com y registra la app con el paquete `com.remember.app`.
2. Descarga `google-services.json` y ponlo en `app/`.
3. Descomenta las líneas de Firebase en `build.gradle.kts` y `app/build.gradle.kts`.
4. Crea `FirebaseRepository : PostRepository` (Firestore para posts, Storage para fotos) y úsalo en `MainActivity`.
