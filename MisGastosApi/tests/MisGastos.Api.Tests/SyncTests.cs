using System.Net;
using System.Net.Http.Json;
using System.Text;
using System.Text.Json;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.Data.Sqlite;
using MisGastos.Api.Sync;
using Xunit;

namespace MisGastos.Api.Tests;

/// <summary>Cada test levanta la API completa con su propia base de datos.</summary>
public sealed class SyncTests : IDisposable
{
    private readonly string _archivo = Path.Combine(Path.GetTempPath(), $"misgastos-{Guid.NewGuid()}.db");
    private readonly WebApplicationFactory<Program> _app;
    private readonly HttpClient _http;

    public SyncTests()
    {
        _app = new WebApplicationFactory<Program>().WithWebHostBuilder(b =>
            b.UseSetting("ConnectionStrings:Gastos", $"Data Source={_archivo}"));
        _http = _app.CreateClient();
    }

    public void Dispose()
    {
        _app.Dispose();
        SqliteConnection.ClearAllPools();
        File.Delete(_archivo);
    }

    [Fact]
    public async Task Un_gasto_subido_llega_a_otro_dispositivo()
    {
        var gasto = Nuevo("Pan");
        await Sync(0, gasto);

        var otro = await Sync(0);

        Assert.Equal(gasto, Assert.Single(otro.Cambios));
        Assert.Empty((await Sync(otro.Cursor)).Cambios);
    }

    [Fact]
    public async Task Repetir_el_pedido_no_cambia_nada_y_confirma_el_gasto()
    {
        var gasto = Nuevo("Pan");
        var primera = await Sync(0, gasto);
        var segunda = await Sync(primera.Cursor, gasto);

        Assert.Equal(primera.Cursor, segunda.Cursor);
        Assert.Equal(gasto, Assert.Single(segunda.Cambios));
    }

    [Fact]
    public async Task Gana_la_edicion_mas_nueva_aunque_llegue_primero()
    {
        var original = Nuevo("Pan") with { ActualizadoEn = 10 };
        var nueva = original with { Descripcion = "Pan integral", ActualizadoEn = 30 };
        var vieja = original with { Descripcion = "Facturas", ActualizadoEn = 20 };
        await Sync(0, original);
        var cursor = (await Sync(0, nueva)).Cursor;

        var respuesta = await Sync(cursor, vieja);

        Assert.Equal(nueva, Assert.Single(respuesta.Cambios));
    }

    [Fact]
    public async Task Un_borrado_se_propaga_y_no_aparece_en_el_mes()
    {
        var gasto = Nuevo("Pan");
        var cursor = (await Sync(0, gasto, Nuevo("Luz"))).Cursor;
        await Sync(cursor, gasto with { Borrado = true, ActualizadoEn = 2 });

        Assert.True(Assert.Single((await Sync(cursor)).Cambios).Borrado);

        var mes = await _http.GetFromJsonAsync<JsonElement>("/api/gastos?anio=2026&mes=12");
        Assert.Equal(150050, mes.GetProperty("totalCentavos").GetInt64());
        Assert.Equal("Luz", Assert.Single(mes.GetProperty("gastos").EnumerateArray()).GetProperty("descripcion").GetString());
    }

    [Fact]
    public async Task Pedidos_simultaneos_no_pierden_gastos()
    {
        var respuestas = await Task.WhenAll(Enumerable.Range(0, 20).Select(i => Sync(0, Nuevo($"Gasto {i}"))));

        Assert.Equal(20, respuestas.Select(r => r.Cursor).Distinct().Count());
        Assert.Equal(20, (await Sync(0)).Cambios.Count);
    }

    [Theory]
    [InlineData("""{"desde":0}""")]
    [InlineData("""{"desde":-1,"cambios":[]}""")]
    [InlineData("""{"desde":0,"cambios":[{"uid":"no-es-uuid"}]}""")]
    [InlineData("""{"desde":0,"cambios":[{"uid":"7f1b6c1e-6a1c-4a53-9f0e-0c5f3f1f2a11","descripcion":"Pan","montoCentavos":0,"categoria":"COMIDA","fecha":"2026-12-15","actualizadoEn":1,"borrado":false}]}""")]
    public async Task Rechaza_pedidos_invalidos(string json)
    {
        var respuesta = await _http.PostAsync("/api/sync", new StringContent(json, Encoding.UTF8, "application/json"));
        Assert.Equal(HttpStatusCode.BadRequest, respuesta.StatusCode);
    }

    private static GastoDto Nuevo(string descripcion) =>
        new(Guid.NewGuid(), descripcion, 150050, "COMIDA", new DateOnly(2026, 12, 15), 1, false);

    private async Task<SyncRespuesta> Sync(long desde, params GastoDto[] cambios)
    {
        var respuesta = await _http.PostAsJsonAsync("/api/sync", new SyncPedido(desde, [.. cambios]));
        respuesta.EnsureSuccessStatusCode();
        return (await respuesta.Content.ReadFromJsonAsync<SyncRespuesta>())!;
    }
}
