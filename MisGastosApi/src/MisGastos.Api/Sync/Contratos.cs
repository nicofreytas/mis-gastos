using System.ComponentModel.DataAnnotations;

namespace MisGastos.Api.Sync;

public record GastoDto(
    Guid Uid,
    [Required, StringLength(500)] string Descripcion,
    [Range(1, long.MaxValue)] long MontoCentavos,
    [Required, StringLength(30)] string Categoria,
    DateOnly Fecha,
    long ActualizadoEn,
    bool Borrado);

/// <param name="Desde">Cursor de la última respuesta recibida, o 0 la primera vez.</param>
/// <param name="Cambios">Gastos creados, editados o borrados que el dispositivo todavía no subió.</param>
public record SyncPedido([Range(0, long.MaxValue)] long Desde, List<GastoDto> Cambios);

public record SyncRespuesta(long Cursor, List<GastoDto> Cambios);
