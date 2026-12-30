using Microsoft.EntityFrameworkCore;

namespace MisGastos.Api.Datos;

public class GastosDb(DbContextOptions<GastosDb> options) : DbContext(options)
{
    public DbSet<Gasto> Gastos => Set<Gasto>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        var gasto = modelBuilder.Entity<Gasto>();
        gasto.HasKey(g => g.Uid);
        gasto.Property(g => g.Uid).ValueGeneratedNever();
        gasto.Property(g => g.Descripcion).HasMaxLength(500);
        gasto.Property(g => g.Categoria).HasMaxLength(30);
        gasto.HasIndex(g => g.Revision).IsUnique();
        gasto.HasIndex(g => g.Fecha);
    }
}
