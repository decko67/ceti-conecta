# CETI Conecta

Aplicación móvil Android para consultar **avisos escolares** y reportar **objetos perdidos y encontrados** dentro del plantel del CETI.

> Desarrollo para Dispositivos Móviles II · CETI Guadalajara
> Docente: Luis Manuel López Hernández

## Equipo

| Integrante | Módulo a cargo |
|---|---|
| Derek Castellanos Rojo | Proyecto base, acceso con Google, navegación (menú lateral y barra inferior), reglas de seguridad |
| Diego Arturo Aguilar Moreno | Base de datos Firestore, avisos escolares, perfil y administración de usuarios |
| Diego Martínez Hernández | Objetos perdidos y encontrados, cámara, localización GPS, búsqueda y filtros |
| Johan Zaid Pérez Bocanegra | Notificaciones y alarmas, sensor acelerómetro, video y sonido, componentes visuales |

## Problemática

Los avisos del plantel y los reportes de objetos perdidos se comparten de forma verbal, en carteles o en grupos de mensajería. La información queda dispersa, no llega a todos y muchas veces falta lo básico para reconocer un objeto (descripción, lugar y fecha).

**CETI Conecta** reúne en un solo lugar los avisos escolares y los reportes de objetos, con acceso exclusivo para la comunidad institucional.

## Cumplimiento de requisitos

| Requisito | Implementación | Archivos principales |
|---|---|---|
| 1. Acceso con cuenta de Google | Credential Manager + Firebase Authentication. Sólo se aceptan cuentas **@ceti.mx**: filtro de dominio en el selector de cuentas, validación en la app y en las reglas de Firestore. Una cuenta personal es rechazada. | `LoginActivity.kt`, `firestore.rules` |
| 2. Componentes gráficos | Tarjetas, pestañas, chips de filtro, botones segmentados, switches, checkbox, listas desplegables, calendario, diálogos, snackbars, botones flotantes | `ui/componentes/Componentes.kt` y `ui/pantallas/` |
| 3. Menú | Menú lateral (ModalNavigationDrawer) + barra inferior de 4 opciones + pestañas en Inicio | `MainActivity.kt`, `InicioScreen.kt` |
| 4. Base de datos externa | Cloud Firestore con colecciones `usuarios`, `categorias`, `avisos` y `reportes`, actualizadas en tiempo real | `data/Repositorio.kt`, `data/Modelos.kt` |
| 5. Diseño, multimedia y localización | Paleta y logotipo del Proyecto de Diseño; **video** de presentación con controles en "Acerca de"; **sonido** propio en las notificaciones; **GPS** del lugar del objeto con apertura en Google Maps | `AcercaDeScreen.kt`, `res/raw/`, `util/Ubicacion.kt` |
| 6. Notificaciones y alarmas | Notificación al publicarse un aviso o reporte nuevo; notificaciones push (FCM, tema `avisos`); alarma "Recordarme" con AlarmManager | `notificaciones/` |
| 7. Sensor o cámara | **Cámara** (o galería) para la foto del objeto; **acelerómetro**: agitar el teléfono sincroniza la lista con el servidor | `ReportarObjetoScreen.kt`, `util/Imagenes.kt`, `DetectorAgitar.kt` |
| 8. Registro, modificación, consulta y búsqueda | Avisos y reportes: crear, editar, eliminar, consultar detalle, buscar por palabra clave, filtrar por tipo y categoría, marcar como recuperado; perfil editable; cambio de rol | `ui/pantallas/`, `viewmodel/` |

## Pantallas

1. **Ingreso**: "Continuar con Google" (sólo @ceti.mx).
2. **Inicio**: pestañas Avisos / Perdidos / Encontrados, filtro por categoría.
3. **Detalle del aviso**: información completa, "Recordarme" (alarma), compartir, editar y eliminar.
4. **Publicar aviso**: formulario con validación (sólo docentes y administradores).
5. **Objetos**: búsqueda y filtros Todos / Perdidos / Encontrados.
6. **Detalle del reporte**: foto, lugar, fecha, mapa GPS, contacto, marcar como recuperado.
7. **Reportar objeto**: perdido o encontrado, cámara o galería, ubicación GPS, aviso de privacidad.
8. **Mis reportes**: reportes propios con acciones de editar, recuperar y eliminar.
9. **Mi perfil**, **Administrar usuarios** (admin) y **Acerca de** (video).

## Tecnologías

- Kotlin + Jetpack Compose (Material 3), Navigation Compose, ViewModel + StateFlow
- Firebase Authentication (Google), Cloud Firestore, Firebase Cloud Messaging
- Credential Manager, Google Play Services Location, AlarmManager, SensorManager
- minSdk 26 · targetSdk 36

## Estructura

```
app/src/main/java/mx/ceti/conecta/
├── CetiConectaApp.kt          Canales de notificación
├── LoginActivity.kt           Acceso con Google (@ceti.mx)
├── MainActivity.kt            Menú lateral, barra inferior y navegación
├── data/                      Modelos, repositorio Firestore y datos de ejemplo
├── viewmodel/                 Estado de sesión, avisos y reportes
├── notificaciones/            Notificaciones, alarmas y FCM
├── util/                      Fechas, imágenes (cámara) y ubicación (GPS)
└── ui/
    ├── theme/                 Paleta de colores
    ├── componentes/           Componentes reutilizables y sensor acelerómetro
    └── pantallas/             Pantallas de la aplicación
```

## Cómo ejecutar

1. Abrir la carpeta del proyecto en Android Studio.
2. El archivo `app/google-services.json` ya apunta al proyecto de Firebase del equipo. Para que el inicio de sesión funcione en una computadora nueva, se debe registrar su huella SHA-1 en Firebase (Configuración del proyecto → Tus apps → Agregar huella digital). La huella se obtiene con:
   ```
   ./gradlew signingReport
   ```
3. Ejecutar en un teléfono o emulador con Google Play e iniciar sesión con una cuenta @ceti.mx.

### Configuración de Firebase (una sola vez)

1. Authentication → Método de acceso → **Google** → Habilitar.
2. Firestore Database → Crear base de datos → pegar el contenido de [`firestore.rules`](firestore.rules) en **Reglas** → Publicar.
3. El primer administrador se asigna en Firestore → colección `usuarios` → documento con su correo institucional → campo `rol` = `admin`. Desde la app, el administrador puede cambiar el rol de los demás y cargar datos de ejemplo.
4. Para probar notificaciones push: Messaging → Nueva campaña → Notificación → destino **Tema** `avisos`.
