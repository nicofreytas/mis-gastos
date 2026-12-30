namespace MisGastos.Api.Datos;

public class Gasto
{
    /// <summary>Lo genera la app, así puede crear gastos sin conexión.</summary>
    public Guid Uid { get; init; }

    public required string Descripcion { get; set; }

    /// <summary>En centavos, para no perder precisión.</summary>
    public long MontoCentavos { get; set; }

    public required string Categoria { get; set; }
    public DateOnly Fecha { get; set; }

    /// <summary>Momento de la edición en el dispositivo (milisegundos Unix). Resuelve los conflictos.</summary>
    public long ActualizadoEn { get; set; }

    /// <summary>Los gastos no se eliminan de la tabla: se marcan, para avisarles a los demás dispositivos.</summary>
    public bool Borrado { get; set; }

    /// <summary>Número creciente que asigna el servidor en cada cambio. Es el cursor de la sincronización.</summary>
    public long Revision { get; set; }
}
