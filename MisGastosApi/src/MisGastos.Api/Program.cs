using Microsoft.EntityFrameworkCore;
using MisGastos.Api.Datos;
using MisGastos.Api.Sync;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddDbContext<GastosDb>((servicios, options) =>
    options.UseSqlite(servicios.GetRequiredService<IConfiguration>().GetConnectionString("Gastos")));
builder.Services.AddScoped<SyncService>();
builder.Services.AddValidation();
builder.Services.AddProblemDetails();
builder.Services.AddOpenApi();
// En desarrollo un JSON mal formado lanza una excepción y termina en 500: que sea siempre 400
builder.Services.Configure<RouteHandlerOptions>(rutas => rutas.ThrowOnBadRequest = false);
builder.Services.ConfigureHttpJsonOptions(json =>
{
    // Un campo faltante o null responde 400 en vez de llegar vacío
    json.SerializerOptions.RespectNullableAnnotations = true;
    json.SerializerOptions.RespectRequiredConstructorParameters = true;
});

var app = builder.Build();

using (var scope = app.Services.CreateScope())
{
    scope.ServiceProvider.GetRequiredService<GastosDb>().Database.Migrate();
}

app.UseExceptionHandler();
app.UseStatusCodePages();

if (app.Environment.IsDevelopment())
{
    app.MapOpenApi(); // /openapi/v1.json
}

app.MapGet("/", () => "Mis Gastos API");

app.MapPost("/api/sync", (SyncPedido pedido, SyncService sync, CancellationToken ct) =>
    sync.Sincronizar(pedido, ct));

app.MapGet("/api/gastos", async (int anio, int mes, GastosDb db, CancellationToken ct) =>
{
    if (anio is < 1 or > 9998 || mes is < 1 or > 12)
    {
        return Results.Problem("El año o el mes no son válidos.", statusCode: 400);
    }

    var desde = new DateOnly(anio, mes, 1);
    var hasta = desde.AddMonths(1);
    var gastos = await db.Gastos.AsNoTracking()
        .Where(g => !g.Borrado && g.Fecha >= desde && g.Fecha < hasta)
        .OrderByDescending(g => g.Fecha)
        .Select(g => new { g.Uid, g.Descripcion, g.MontoCentavos, g.Categoria, g.Fecha })
        .ToListAsync(ct);

    return Results.Ok(new { TotalCentavos = gastos.Sum(g => g.MontoCentavos), Gastos = gastos });
});

app.Run();

public partial class Program;
