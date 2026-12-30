# Mis Gastos

App Android para registrar gastos personales, hecha con Kotlin y Jetpack Compose.

## Capturas

| Lista | Filtro | Edición | Modo oscuro |
|---|---|---|---|
| <img src="docs/capturas/lista.png" width="200" alt="Lista de gastos"> | <img src="docs/capturas/filtro.png" width="200" alt="Filtro por categoría"> | <img src="docs/capturas/editar.png" width="200" alt="Edición de un gasto"> | <img src="docs/capturas/oscuro.png" width="200" alt="Modo oscuro"> |

## Funciones

- Alta, edición y borrado de gastos
- Total por mes, con navegación entre meses
- Filtro por categoría
- Datos guardados en el teléfono con Room: funciona sin conexión
- Sincronización con la API en ASP.NET Core (carpeta `MisGastosApi`)
- Tema claro y oscuro

## Cómo correrla

1. Descomprimí el .zip y abrí la carpeta `MisGastos` en Android Studio (File > Open).
2. Esperá a que termine el Gradle Sync. La primera vez descarga las dependencias.
3. Si pide instalar el SDK de Android 35, aceptá.
4. Elegí un emulador o un teléfono con Android 8 o superior y tocá Run.

Si Android Studio ofrece actualizar el Android Gradle Plugin, primero corré la app con las versiones
que trae. Si el sync falla por la versión de Java, elegí un JDK 17 o 21 en
Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK.

Para sincronizar, dejá corriendo la API en la PC. La app busca el servidor en `http://10.0.2.2:5080/`,
que es la PC vista desde el emulador (`API_URL` en `app/build.gradle.kts`).

Tests: `./gradlew test` (en Windows, `gradlew.bat test`).

## Estructura

```
app/src/main/java/com/nico/misgastos/
├── data/         Entidad, DAO, base de datos y repositorio
├── sync/         Cliente de la API y sincronización
├── ui/lista/     Lista, resumen del mes y filtros
├── ui/editar/    Formulario de alta y edición
├── ui/           Tema y navegación
└── util/         Formato y lectura de montos y fechas
```

Los datos van en una sola dirección: Room → Repository → ViewModel → pantalla.
El sincronizador intercambia cambios entre Room y la API en segundo plano.
