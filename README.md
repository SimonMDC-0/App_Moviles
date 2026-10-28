# TeqRuta G11 🚑

**Aplicación Android de Gestión y Auditoría de Traslados en Terreno**  
Desarrollada en **Kotlin + Jetpack Compose** para la empresa ficticia **TEQMED SpA**  
*Asignatura: Desarrollo de Aplicaciones Móviles (DSY1105) – DUOC UC*

---

## Descripción del Proyecto

TeqRuta es una aplicación móvil de gestión de rutas y traslados en terreno diseñada para técnicos y personal de soporte médico. Permite registrar, auditar y gestionar los traslados de equipamiento médico a clínicas y hospitales, con control de odómetro, costo de combustible, geolocalización GPS y soporte para contingencias offline de hasta 8 horas.

---

## Capturas de Pantalla (Flujo de la App)

> Las capturas se generan al ejecutar la app en el emulador o dispositivo físico.

| Pantalla de Login | Panel del Técnico | Registrar Ruta | Mis Traslados |
|---|---|---|---|
| *(Login con roles)* | *(TopBar con Modo Offline)* | *(Formulario compacto)* | *(Historial de rutas)* |

---

## Tecnologías y Stack

| Tecnología | Versión | Rol en el proyecto |
|---|---|---|
| **Kotlin** | 2.2.10 | Lenguaje principal de la app |
| **Jetpack Compose** | BOM 2024.08.00 | Framework de UI declarativa |
| **Material3** | BOM 2024.08.00 | Componentes visuales y theming |
| **Android Gradle Plugin** | 9.4.1 | Sistema de build |
| **Navigation Compose** | 2.7.7 | Navegación entre pantallas |
| **Room Database** | 2.6.1 | Persistencia local de traslados (SQLite) |
| **DataStore Preferences** | 1.1.0 | Guardado de preferencias (Modo Offline) |
| **ViewModel + StateFlow** | 2.8.4 | Arquitectura MVVM reactiva |
| **Coroutines** | 1.7.3 | Operaciones asíncronas |
| **Coil Compose** | 2.7.0 | Carga de imágenes (foto de perfil / evidencia) |
| **Google Play Services Location** | 21.3.0 | Geolocalización GPS en terreno |
| **FileProvider** | AndroidX | Captura segura de fotos con la cámara |

---

## Arquitectura: MVVM

```
┌──────────────────────────────────────────────────────────┐
│                         UI Layer                         │
│   PanelTrabajadorScreen, PanelAdminScreen, LoginScreen   │
│   RegistroRutaView, MisTrasladosTrabajadorView, etc.     │
└─────────────────────────┬────────────────────────────────┘
                          │  observa StateFlow / collectAsState
┌─────────────────────────▼────────────────────────────────┐
│                      ViewModel Layer                      │
│         TeqRutaViewModel, MainViewModel                   │
│    (lógica de negocio, validación, cálculos, estado)     │
└─────────────────────────┬────────────────────────────────┘
                          │  lee / escribe
┌─────────────────────────▼────────────────────────────────┐
│                       Data Layer                          │
│   RepositorioTeqRuta → Room (TrasladoDao, TrasladoEntity) │
│                      → DataStore (EstadoDataStore)         │
└──────────────────────────────────────────────────────────┘
```

---

## Estructura de Carpetas

```
ENTREGA/
├── app/
│   └── src/main/java/com/example/teqruta_g11/
│       ├── MainActivity.kt              # Punto de entrada, NavHost
│       ├── data/
│       │   ├── EstadoDataStore.kt       # Persistencia Modo Offline con DataStore
│       │   ├── RepositorioTeqRuta.kt    # Capa de acceso a datos (Room + en memoria)
│       │   └── room/
│       │       ├── TeqRutaDatabase.java # Base de datos Room
│       │       ├── TrasladoDao.java     # Interfaz DAO de traslados
│       │       ├── TrasladoEntity.java  # Entidad de la tabla traslados
│       │       └── RoomMappers.kt       # Mappers dominio ↔ entidad Room
│       ├── model/
│       │   ├── ModelosTeqRuta.kt        # Modelos de dominio: Traslado, Destino, Vehículo
│       │   ├── TrasladoFormUiState.kt   # Estado reactivo del formulario (UiState + Errores)
│       │   ├── JerarquiaPersonal.kt     # Clases: Empleado, Técnico, Jefe (herencia OOP)
│       │   └── ResultadoOperacion.kt    # Sellados de resultado (Success / Error)
│       ├── navigation/
│       │   ├── Screen.kt                # Rutas de navegación tipadas (sealed class)
│       │   └── NavigationEvent.kt       # Eventos de navegación del ViewModel
│       ├── ui/
│       │   ├── components/
│       │   │   └── ImagenInteligente.kt # Componente circular de imagen (cámara/galería/asset)
│       │   ├── screens/
│       │   │   ├── LoginScreen.kt           # Autenticación con roles (TRABAJADOR / ADMIN)
│       │   │   ├── PanelTrabajadorScreen.kt # Panel técnico: historial, registro, modo offline
│       │   │   ├── PanelAdminScreen.kt      # Panel administrador: validación de rutas
│       │   │   ├── PerfilScreen.kt          # Perfil técnico: foto, DataStore, POO
│       │   │   ├── ResumenTrasladoScreen.kt # Comprobante de traslado registrado
│       │   │   └── DetalleRutaScreen.kt     # Detalle de traslado individual (Admin)
│       │   └── theme/
│       │       ├── Color.kt            # Paleta de colores corporativa
│       │       ├── Theme.kt            # MaterialTheme con soporte Dynamic Color
│       │       └── Type.kt             # Tipografía Montserrat personalizada
│       └── viewmodel/
│           ├── TeqRutaViewModel.kt     # ViewModel principal: formulario, traslados, GPS, offline
│           └── MainViewModel.kt        # ViewModel de navegación y autenticación
├── gradle/
│   └── libs.versions.toml             # Catálogo centralizado de versiones
└── build.gradle.kts                   # Configuración raíz de build
```

---

## Funcionalidades Principales

### 👷 Panel del Técnico / Trabajador
- **Pantalla principal**: Historial de traslados realizados con estado de validación (Pendiente / Aprobada).
- **Modo Offline** desde el botón en la barra superior: activa contingencia de hasta 8 horas con guardado local en Room. El estado persiste en DataStore.
- **Registro de Ruta** compacto y ergonómico:
  - Selección de destino (clínica/hospital) y vehículo asignado.
  - Horarios con formato estricto `HH:mm` y selector nativo de reloj (24h).
  - Odómetro inicial y final con regla: **el final no puede ser menor al inicial**.
  - Cálculo automático de kilometraje y costo estimado de combustible.
  - Evidencia fotográfica (cámara con permiso de runtime / galería).
  - Geolocalización GPS en terreno con FusedLocationProviderClient.

### 🔐 Autenticación con Roles
- Login con correo y contraseña.
- Roles: **TRABAJADOR** (técnico en terreno) y **ADMIN** (administración).
- Navegación diferenciada según el rol.

### 🛡️ Panel Administrador
- Visualización y validación de todos los traslados recibidos.
- Detalle de ruta individual con estado de aprobación y desviación de kilometraje.
- Panel adaptativo con soporte para pantallas compactas y expandidas (`WindowSizeClass`).

### 💾 Persistencia con Room
- Base de datos SQLite local para traslados.
- Sincronización del estado Offline/Online con Room + DataStore.
- DAO con consultas tipadas en Java.

---

## Permisos Utilizados

| Permiso | Motivo |
|---|---|
| `CAMERA` | Captura de evidencia fotográfica del odómetro y visitas |
| `READ_MEDIA_IMAGES` | Selección de imagen desde la galería (API 33+) |
| `READ_EXTERNAL_STORAGE` | Selección de imagen desde almacenamiento (API ≤ 32) |
| `ACCESS_FINE_LOCATION` | Geolocalización GPS de alta precisión en terreno |
| `ACCESS_COARSE_LOCATION` | Geolocalización GPS de baja precisión (fallback) |

---

## Requisitos para Ejecutar

| Requisito | Detalle |
|---|---|
| **Android Studio** | Meerkat 2024.3.1 o superior |
| **JDK** | 17 (incluido en Android Studio JBR) |
| **compileSdk / targetSdk** | API 36 |
| **minSdk** | API 33 (Android 13) |
| **Dispositivo / Emulador** | Android 13+ con cámara y GPS disponibles |

---

## Cómo Clonar y Ejecutar

```bash
# 1. Clonar el repositorio
git clone <URL-del-repositorio>

# 2. Abrir la carpeta ENTREGA/ en Android Studio

# 3. Sincronizar Gradle
#    File > Sync Project with Gradle Files

# 4. Ejecutar la app
#    Run > Run 'app'  (Shift+F10)
```

> **Nota:** La app no requiere conexión a internet ni backend externo. Todos los datos son locales (Room + DataStore + listas precargadas en memoria).

---

## Credenciales de Prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Técnico | cualquier@correo.com | cualquier valor |
| Admin | admin@teqmed.cl | admin123 |

> La autenticación es simulada. El rol se determina por el correo ingresado (si contiene `admin` se accede como administrador).

---

## Diagrama de Flujo de Datos (MVVM)

```
Usuario  →  Compose UI  →  ViewModel  →  Repositorio  →  Room / DataStore
              (eventos)      (State)       (suspend fn)      (persistencia)
              ←─────────── collectAsState ←─────────── StateFlow / Flow
```

---

## Autor y Contexto Académico

| Campo | Detalle |
|---|---|
| **Institución** | DUOC UC |
| **Asignatura** | Desarrollo de Aplicaciones Móviles (DSY1105) |
| **Evaluación** | Evaluación Parcial 2 (EVA 2) |
| **Grupo** | G11 |
| **App ID** | `com.example.teqruta_g11` |
| **Versión** | 1.0 |

---

## Licencia

Este proyecto fue desarrollado con fines académicos para la asignatura DSY1105 de DUOC UC. No se permite su uso comercial.
