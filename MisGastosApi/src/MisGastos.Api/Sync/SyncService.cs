using Microsoft.EntityFrameworkCore;
using MisGastos.Api.Datos;

namespace MisGastos.Api.Sync;

public class SyncService(GastosDb db)
{
    /// <summary>
    /// Guarda los cambios del dispositivo y devuelve todo lo que cambió desde su cursor.
    /// Si un gasto se editó en dos lados, gana la edición con ActualizadoEn más alto.
    /// Repetir el mismo pedido es seguro: no vuelve a modificar nada.
    /// </summary>
    public async Task<SyncRespuesta> Sincronizar(SyncPedido pedido, CancellationToken ct)
    {
        // En SQLite esta transacción toma el bloqueo de escritura desde el principio,
        // así dos dispositivos a la vez no pueden recibir la misma revisión.
        await using var transaccion = await db.Database.BeginTransactionAsync(ct);

        var revision = await db.Gastos.MaxAsync(g => (long?)g.Revision, ct) ?? 0;
        var uids = pedido.Cambios.Select(c => c.Uid).Distinct().ToList();
        var guardados = await db.Gastos.Where(g => uids.Contains(g.Uid)).ToDictionaryAsync(g => g.Uid, ct);

        foreach (var cambio in pedido.Cambios)
        {
            if (!guardados.TryGetValue(cambio.Uid, out var gasto))
            {
                gasto = new Gasto { Uid = cambio.Uid, Descripcion = "", Categoria = "" };
                guardados.Add(cambio.Uid, gasto);
                db.Gastos.Add(gasto);
            }
            else if (cambio.ActualizadoEn <= gasto.ActualizadoEn)
            {
                continue; // El servidor ya tiene esta versión o una más nueva
            }

            gasto.Descripcion = cambio.Descripcion;
            gasto.MontoCentavos = cambio.MontoCentavos;
            gasto.Categoria = cambio.Categoria;
            gasto.Fecha = cambio.Fecha;
            gasto.ActualizadoEn = cambio.ActualizadoEn;
            gasto.Borrado = cambio.Borrado;
            gasto.Revision = ++revision;
        }
        await db.SaveChangesAsync(ct);

        // Incluye siempre los gastos enviados: así el dispositivo confirma qué versión quedó.
        var cambios = await db.Gastos.AsNoTracking()
            .Where(g => g.Revision > pedido.Desde || uids.Contains(g.Uid))
            .OrderBy(g => g.Revision)
            .Select(g => new GastoDto(
                g.Uid, g.Descripcion, g.MontoCentavos, g.Categoria, g.Fecha, g.ActualizadoEn, g.Borrado))
            .ToListAsync(ct);

        await transaccion.CommitAsync(ct);
        return new SyncRespuesta(revision, cambios);
    }
}
