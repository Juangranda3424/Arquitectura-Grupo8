using ec.edu.monster.mashup.modelo;
using Microsoft.EntityFrameworkCore;

namespace ec.edu.monster.mashup.db;

/// <summary>
/// Mapeo de las tablas mash_* ya existentes. No hay migraciones: el esquema lo crean los scripts de 03. BDD.
/// </summary>
public class MashupDbContext : DbContext
{
    public MashupDbContext(DbContextOptions<MashupDbContext> opciones) : base(opciones)
    {
    }

    public DbSet<Cliente> Clientes => Set<Cliente>();
    public DbSet<Usuario> Usuarios => Set<Usuario>();
    public DbSet<Cuenta> Cuentas => Set<Cuenta>();
    public DbSet<Movimiento> Movimientos => Set<Movimiento>();
    public DbSet<Establecimiento> Establecimientos => Set<Establecimiento>();
    public DbSet<CodigoQR> CodigosQR => Set<CodigoQR>();
    public DbSet<Pago> Pagos => Set<Pago>();
    public DbSet<Agencia> Agencias => Set<Agencia>();

    protected override void OnModelCreating(ModelBuilder modelo)
    {
        modelo.Entity<Cliente>(e =>
        {
            e.ToTable("mash_clientes");
            e.HasKey(c => c.IdCliente);
            e.Property(c => c.IdCliente).HasColumnName("id_cliente");
            e.Property(c => c.Identificacion).HasColumnName("identificacion").IsUnicode(false);
            e.Property(c => c.Nombre).HasColumnName("nombre");
            e.Property(c => c.Apellido).HasColumnName("apellido");
            e.Property(c => c.Correo).HasColumnName("correo").IsUnicode(false);
            e.Property(c => c.Telefono).HasColumnName("telefono").IsUnicode(false);
            e.Ignore(c => c.NombreCompleto);
        });

        modelo.Entity<Usuario>(e =>
        {
            e.ToTable("mash_usuarios");
            e.HasKey(u => u.IdUsuario);
            e.Property(u => u.IdUsuario).HasColumnName("id_usuario");
            e.Property(u => u.IdCliente).HasColumnName("id_cliente");
            e.Property(u => u.Username).HasColumnName("username").HasMaxLength(50).IsUnicode(false);
            e.Property(u => u.PasswordHash).HasColumnName("password_hash").IsUnicode(false);
            e.Property(u => u.Rol).HasColumnName("rol").IsUnicode(false);
            e.Property(u => u.Activo).HasColumnName("activo");
            e.HasOne(u => u.Cliente).WithMany().HasForeignKey(u => u.IdCliente);
        });

        modelo.Entity<Cuenta>(e =>
        {
            e.ToTable("mash_cuentas");
            e.HasKey(c => c.IdCuenta);
            e.Property(c => c.IdCuenta).HasColumnName("id_cuenta");
            e.Property(c => c.IdCliente).HasColumnName("id_cliente");
            e.Property(c => c.NumeroCuenta).HasColumnName("numero_cuenta").IsUnicode(false);
            e.Property(c => c.Tipo).HasColumnName("tipo").IsUnicode(false);
            e.Property(c => c.Saldo).HasColumnName("saldo").HasPrecision(15, 2);
            e.Property(c => c.Moneda).HasColumnName("moneda").HasMaxLength(3).IsFixedLength().IsUnicode(false);
            e.Property(c => c.Estado).HasColumnName("estado").IsUnicode(false);
            e.HasOne(c => c.Cliente).WithMany().HasForeignKey(c => c.IdCliente);
        });

        modelo.Entity<Movimiento>(e =>
        {
            e.ToTable("mash_movimientos");
            e.HasKey(m => m.IdMovimiento);
            e.Property(m => m.IdMovimiento).HasColumnName("id_movimiento");
            e.Property(m => m.IdCuenta).HasColumnName("id_cuenta");
            e.Property(m => m.Tipo).HasColumnName("tipo").IsUnicode(false);
            e.Property(m => m.Valor).HasColumnName("valor").HasPrecision(15, 2);
            e.Property(m => m.Fecha).HasColumnName("fecha");
            e.Property(m => m.Descripcion).HasColumnName("descripcion");
            e.Property(m => m.SaldoResultante).HasColumnName("saldo_resultante").HasPrecision(15, 2);
        });

        modelo.Entity<Establecimiento>(e =>
        {
            e.ToTable("mash_establecimientos");
            e.HasKey(x => x.IdEstablecimiento);
            e.Property(x => x.IdEstablecimiento).HasColumnName("id_establecimiento");
            e.Property(x => x.Nombre).HasColumnName("nombre");
            e.Property(x => x.Ruc).HasColumnName("ruc").IsUnicode(false);
            e.Property(x => x.Direccion).HasColumnName("direccion");
            e.Property(x => x.Telefono).HasColumnName("telefono").IsUnicode(false);
            e.Property(x => x.Correo).HasColumnName("correo").IsUnicode(false);
            e.Property(x => x.IdCuentaReceptora).HasColumnName("id_cuenta_receptora");
            e.Property(x => x.Estado).HasColumnName("estado").IsUnicode(false);
            e.Property(x => x.FechaRegistro).HasColumnName("fecha_registro");
            e.HasOne(x => x.CuentaReceptora).WithMany().HasForeignKey(x => x.IdCuentaReceptora);
        });

        modelo.Entity<CodigoQR>(e =>
        {
            e.ToTable("mash_codigos_qr");
            e.HasKey(x => x.IdQR);
            e.Property(x => x.IdQR).HasColumnName("id_qr");
            e.Property(x => x.IdEstablecimiento).HasColumnName("id_establecimiento");
            e.Property(x => x.Token).HasColumnName("token").HasMaxLength(36).IsFixedLength().IsUnicode(false);
            e.Property(x => x.Estado).HasColumnName("estado").IsUnicode(false);
            e.Property(x => x.FechaCreacion).HasColumnName("fecha_creacion");
            e.Property(x => x.FechaExpiracion).HasColumnName("fecha_expiracion");
            e.HasOne(x => x.Establecimiento).WithMany().HasForeignKey(x => x.IdEstablecimiento);
        });

        modelo.Entity<Pago>(e =>
        {
            e.ToTable("mash_pagos");
            e.HasKey(x => x.IdPago);
            e.Property(x => x.IdPago).HasColumnName("id_pago");
            e.Property(x => x.Referencia).HasColumnName("referencia").HasMaxLength(50).IsUnicode(false);
            e.Property(x => x.IdCliente).HasColumnName("id_cliente");
            e.Property(x => x.IdCuentaOrigen).HasColumnName("id_cuenta_origen");
            e.Property(x => x.IdEstablecimiento).HasColumnName("id_establecimiento");
            e.Property(x => x.IdQR).HasColumnName("id_qr");
            e.Property(x => x.Importe).HasColumnName("importe").HasPrecision(15, 2);
            e.Property(x => x.Moneda).HasColumnName("moneda").HasMaxLength(3).IsFixedLength().IsUnicode(false);
            e.Property(x => x.Estado).HasColumnName("estado").IsUnicode(false);
            e.Property(x => x.ClaveIdempotencia).HasColumnName("clave_idempotencia").HasMaxLength(64).IsUnicode(false);
            e.Property(x => x.FechaPago).HasColumnName("fecha_pago");
            e.Property(x => x.FechaCreacion).HasColumnName("fecha_creacion");
            e.HasOne(x => x.Cliente).WithMany().HasForeignKey(x => x.IdCliente);
            e.HasOne(x => x.CuentaOrigen).WithMany().HasForeignKey(x => x.IdCuentaOrigen);
            e.HasOne(x => x.Establecimiento).WithMany().HasForeignKey(x => x.IdEstablecimiento);
        });

        modelo.Entity<Agencia>(e =>
        {
            e.ToTable("mash_agencias");
            e.HasKey(x => x.IdAgencia);
            e.Property(x => x.IdAgencia).HasColumnName("id_agencia");
            e.Property(x => x.Codigo).HasColumnName("codigo").IsUnicode(false);
            e.Property(x => x.Nombre).HasColumnName("nombre");
            e.Property(x => x.Direccion).HasColumnName("direccion");
            e.Property(x => x.Ciudad).HasColumnName("ciudad");
            e.Property(x => x.Provincia).HasColumnName("provincia");
            e.Property(x => x.Telefono).HasColumnName("telefono").IsUnicode(false);
            e.Property(x => x.Horario).HasColumnName("horario");
            e.Property(x => x.Servicios).HasColumnName("servicios");
            e.Property(x => x.Latitud).HasColumnName("latitud").HasPrecision(10, 7);
            e.Property(x => x.Longitud).HasColumnName("longitud").HasPrecision(10, 7);
            e.Property(x => x.Estado).HasColumnName("estado").IsUnicode(false);
        });
    }
}
