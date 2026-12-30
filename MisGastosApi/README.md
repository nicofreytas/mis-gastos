# Mis Gastos API

API que sincroniza los gastos de la app Android. Hecha con ASP.NET Core 10, Entity Framework Core y SQLite.

## Cómo correrla

```
dotnet run --project src/MisGastos.Api
```

Queda en http://localhost:5080. La base (`misgastos.db`) se crea sola la primera vez.
En VS Code también podés usar Terminal > Run Build Task. Tests: `dotnet test`.

## Endpoints

| Método | Ruta | Qué hace |
|---|---|---|
| POST | `/api/sync` | Recibe los cambios del dispositivo y devuelve los que le faltan |
| GET | `/api/gastos?anio=2026&mes=12` | Gastos y total de un mes |
| GET | `/openapi/v1.json` | Documentación OpenAPI (solo en desarrollo) |

## Cómo sincroniza

- La app genera el `uid` de cada gasto, así puede crearlos sin conexión.
- El servidor numera cada cambio con una revisión. El dispositivo guarda la última que vio (`cursor`)
  y en el próximo pedido recibe solo lo posterior.
- Si un gasto se editó en dos lados, gana el `actualizadoEn` más alto.
- Los borrados viajan como `borrado: true`.
- Repetir un pedido es seguro, por ejemplo si se cortó la conexión antes de la respuesta.

## Limitación actual

No hay usuarios ni login: todos los dispositivos comparten los mismos gastos. Por eso escucha solo en
`localhost`. Antes de publicarla en internet hay que agregar autenticación.
