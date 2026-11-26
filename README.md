# SoleVaultTV

Catálogo interactivo de tenis **SoleVault** desarrollado para **Android TV** utilizando **Kotlin**, **Jetpack Compose** y **TV Material 3**.

## Descripción del proyecto

**SoleVaultTV** está diseñado para navegar y comprar pares de tenis en pantallas grandes utilizando control remoto o teclado (flechas direccionales, Enter y botón de retroceso), con un tema oscuro y acentos en cian (`#00E5FF`).

### Flujo de pantallas y funcionalidades
* **Pantalla de bienvenida:** incluye el logotipo **SV**, el título **SoleVault**, el lema *"Cada paso cuenta. Encuentra tu par."*, un fondo panorámico (`fondo_bienvenida_solevault.jpg`) y el botón **Comenzar** con enfoque inicial.
* **Catálogo principal:** muestra los 10 modelos de tenis en una cuadrícula de 4 columnas con filtros por categoría (**Todos**, **Running**, **Urbano**, **Básquetbol**), animaciones de enfoque, carga de drawables desde `res/drawable` con respaldo vectorial por código (`IlustracionTenisCodigo`) y acceso rápido a **Inicio** y **Carrito**.
* **Pantalla de detalle:** oculta el botón **Inicio** en la barra superior dejando solo el carrito, muestra imagen, categoría, precio en MXN, selector de talla MX, descripción, estado de disponibilidad y botones para **Agregar al Carrito** o **Regresar**.
* **Carrito de compras:** permite revisar los tenis y tallas agregados, ver el total estimado, quitar pares individuales, vaciar el carrito o volver a explorar.

## Catálogo de 10 modelos

1. **AirStride Runner** (`tenis_airstride_runner`) — Running — $2,399 MXN
2. **MetroCourt Low** (`tenis_metrocourt_low`) — Urbano — $1,799 MXN
3. **HoopsPro Mid** (`tenis_hoopspro_mid`) — Básquetbol — $2,899 MXN
4. **CloudDash 90** (`tenis_clouddash_90`) — Running — $2,699 MXN
5. **StreetGrip Classic** (`tenis_streetgrip_classic`) — Urbano — $1,599 MXN
6. **AeroPulse Max** (`tenis_aeropulse_max`) — Básquetbol — $3,199 MXN
7. **RetroJump 88** (`tenis_retrojump_88`) — Básquetbol — $2,499 MXN
8. **TrailBlaze GTX** (`tenis_trailblaze_gtx`) — Running — $3,499 MXN
9. **VelvetStep Suede** (`tenis_velvetstep_suede`) — Urbano — $1,999 MXN
10. **TurboTrack Elite** (`tenis_turbotrack_elite`) — Running — $3,899 MXN

## Entorno y ejecución

* **IDE y lenguaje:** Android Studio con Kotlin y Jetpack Compose (`TV Material 3`).
* **Paquete:** `com.example.solevaulttv` (`MainActivity.kt`).
* **Emulador de prueba:** perfil **Television (1080p)** con API 36 (`x86_64`, Google APIs).
* **Recursos:** imágenes de los modelos en `app/src/main/res/drawable/` e ícono de aplicación (`ic_launcher`) con el distintivo **SV**.

## Repositorio

* **GitHub:** `https://github.com/BrandonSanjuan/SoleVaultTV`
