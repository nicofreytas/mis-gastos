# Mis Gastos

App Android para registrar gastos personales que funciona sin conexión y sincroniza con una API propia.

| Lista | Filtro | Edición | Modo oscuro |
|---|---|---|---|
| <img src="MisGastos/docs/capturas/lista.png" width="200" alt="Lista de gastos"> | <img src="MisGastos/docs/capturas/filtro.png" width="200" alt="Filtro por categoría"> | <img src="MisGastos/docs/capturas/editar.png" width="200" alt="Edición de un gasto"> | <img src="MisGastos/docs/capturas/oscuro.png" width="200" alt="Modo oscuro"> |

## Proyectos

- [`MisGastos`](MisGastos): app Android con Kotlin, Jetpack Compose, Room y Retrofit.
- [`MisGastosApi`](MisGastosApi): API REST con ASP.NET Core 10, Entity Framework Core y SQLite.

## Cómo funciona

Los gastos se guardan primero en el teléfono. Cuando hay conexión, la app envía sus cambios a la API y recibe los
que le faltan. Si un gasto se editó en dos dispositivos, queda la edición más nueva.

El README de cada carpeta explica cómo ejecutarla.

## Estado

Es un proyecto para correr en local: todavía no tiene usuarios ni login.
