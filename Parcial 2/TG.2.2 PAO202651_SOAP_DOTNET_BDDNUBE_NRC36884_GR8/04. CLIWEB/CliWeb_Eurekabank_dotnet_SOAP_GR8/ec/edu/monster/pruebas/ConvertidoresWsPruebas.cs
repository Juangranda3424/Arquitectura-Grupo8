using ec.edu.monster.dto;
using ec.edu.monster.ws;
using Xunit;
using Aut = ec.edu.monster.ws.generado.autenticacion;
using Rep = ec.edu.monster.ws.generado.reporte;
using Tra = ec.edu.monster.ws.generado.transaccion;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Los envoltorios <c>…ClienteWS</c> copian los tipos generados a DTO propios: ningún tipo generado sale de <c>ws</c>.
/// Esa copia es código escrito a mano, así que se comprueba campo a campo.
/// </summary>
public class ConvertidoresWsPruebas
{
    [Fact]
    public void LoginCopiaLaEnvolturaYTodosLosDatosDelEmpleado()
    {
        var generado = new Aut.RespuestaLogin
        {
            estado = "OK", codigo = "200", mensaje = "Operación exitosa",
            codigoEmpleado = "0001", paterno = "Romero", materno = "Castillo", nombre = "Carlos Alberto",
            ciudad = "Trujillo", direccion = "Calle 1", usuario = "cromero"
        };

        RespuestaLoginDto dto = AutenticacionClienteWS.Convertir(generado)!;

        Assert.True(dto.EsOk);
        Assert.Equal("200", dto.Codigo);
        Assert.Equal("Operación exitosa", dto.Mensaje);
        Assert.Equal("0001", dto.CodigoEmpleado);
        Assert.Equal("Romero", dto.Paterno);
        Assert.Equal("Castillo", dto.Materno);
        Assert.Equal("Carlos Alberto", dto.Nombre);
        Assert.Equal("Trujillo", dto.Ciudad);
        Assert.Equal("Calle 1", dto.Direccion);
        Assert.Equal("cromero", dto.Usuario);
    }

    [Fact]
    public void UnErrorDeLoginDejaLosCamposPropiosSinValor()
    {
        var generado = new Aut.RespuestaLogin { estado = "ERROR", codigo = "AUTH-001", mensaje = "Usuario o clave incorrectos" };

        RespuestaLoginDto dto = AutenticacionClienteWS.Convertir(generado)!;

        Assert.False(dto.EsOk);
        Assert.Equal("AUTH-001", dto.Codigo);
        Assert.Null(dto.CodigoEmpleado);
        Assert.Null(dto.Usuario);
    }

    [Fact]
    public void UnaRespuestaNulaDelProxySeConvierteEnNula()
    {
        Assert.Null(AutenticacionClienteWS.Convertir((Aut.RespuestaLogin?)null));
        Assert.Null(TransaccionClienteWS.Convertir((Tra.RespuestaDeposito?)null));
        Assert.Null(TransaccionClienteWS.Convertir((Tra.RespuestaRetiro?)null));
        Assert.Null(TransaccionClienteWS.Convertir((Tra.RespuestaTransferencia?)null));
        Assert.Null(ReporteClienteWS.Convertir(null));
    }

    [Fact]
    public void DepositoYRetiroCopianTodosSusCampos()
    {
        RespuestaDepositoDto deposito = TransaccionClienteWS.Convertir(new Tra.RespuestaDeposito
        {
            estado = "OK", codigo = "200", mensaje = "Operación exitosa", codigoCuenta = "00100001",
            importe = "100.50", saldoAnterior = "6900.00", saldoNuevo = "7000.50", numeroMovimiento = "8"
        })!;
        RespuestaRetiroDto retiro = TransaccionClienteWS.Convertir(new Tra.RespuestaRetiro
        {
            estado = "OK", codigo = "200", mensaje = "Operación exitosa", codigoCuenta = "00100001",
            importe = "50.00", saldoAnterior = "7000.00", saldoNuevo = "6950.00", numeroMovimiento = "9"
        })!;

        Assert.Equal(("00100001", "100.50", "6900.00", "7000.50", "8"),
            (deposito.CodigoCuenta, deposito.Importe, deposito.SaldoAnterior, deposito.SaldoNuevo, deposito.NumeroMovimiento));
        Assert.Equal(("00100001", "50.00", "7000.00", "6950.00", "9"),
            (retiro.CodigoCuenta, retiro.Importe, retiro.SaldoAnterior, retiro.SaldoNuevo, retiro.NumeroMovimiento));
    }

    [Fact]
    public void LaTransferenciaCopiaLosDatosDeAmbasCuentas()
    {
        RespuestaTransferenciaDto dto = TransaccionClienteWS.Convertir(new Tra.RespuestaTransferencia
        {
            estado = "OK", codigo = "200", mensaje = "Operación exitosa",
            cuentaOrigen = "00200001", cuentaDestino = "00200002", importe = "200.00",
            saldoAnteriorOrigen = "7000.00", saldoNuevoOrigen = "6800.00",
            saldoAnteriorDestino = "6800.00", saldoNuevoDestino = "7000.00",
            numeroMovimientoOrigen = "16", numeroMovimientoDestino = "4"
        })!;

        Assert.Equal("00200001", dto.CuentaOrigen);
        Assert.Equal("00200002", dto.CuentaDestino);
        Assert.Equal("200.00", dto.Importe);
        Assert.Equal("7000.00", dto.SaldoAnteriorOrigen);
        Assert.Equal("6800.00", dto.SaldoNuevoOrigen);
        Assert.Equal("6800.00", dto.SaldoAnteriorDestino);
        Assert.Equal("7000.00", dto.SaldoNuevoDestino);
        Assert.Equal("16", dto.NumeroMovimientoOrigen);
        Assert.Equal("4", dto.NumeroMovimientoDestino);
    }

    [Fact]
    public void LosMovimientosConservanElOrdenYLaCuentaDeReferenciaOpcional()
    {
        var generado = new Rep.RespuestaMovimientos
        {
            estado = "OK", codigo = "200", mensaje = "Operación exitosa",
            movimientos = new Rep.ListaMovimientos
            {
                new Rep.MovimientoDetalle
                {
                    codigoCuenta = "00200001", numeroMovimiento = "16", fecha = "2026-10-26",
                    tipoMovimiento = "Transferencia salida", accion = "SALIDA", importe = "200.00",
                    empleadoNombre = "Romero Carlos Alberto", cuentaReferencia = "00200002"
                },
                new Rep.MovimientoDetalle
                {
                    codigoCuenta = "00200001", numeroMovimiento = "15", fecha = "2022-03-15",
                    tipoMovimiento = "Deposito", accion = "INGRESO", importe = "1000.00",
                    empleadoNombre = "Ramos Angelica", cuentaReferencia = null
                }
            }
        };

        RespuestaMovimientosDto dto = ReporteClienteWS.Convertir(generado)!;

        Assert.Equal(2, dto.Movimientos.Count);
        Assert.Equal("16", dto.Movimientos[0].NumeroMovimiento);
        Assert.Equal("2026-10-26", dto.Movimientos[0].Fecha);
        Assert.Equal("SALIDA", dto.Movimientos[0].Accion);
        Assert.Equal("00200002", dto.Movimientos[0].CuentaReferencia);
        Assert.Equal("15", dto.Movimientos[1].NumeroMovimiento);
        Assert.Null(dto.Movimientos[1].CuentaReferencia);
    }

    [Fact]
    public void UnaListaAusenteEnElProxySeConvierteEnListaVaciaNuncaNula()
    {
        var generado = new Rep.RespuestaMovimientos { estado = "ERROR", codigo = "CTA-001", mensaje = "La cuenta no existe", movimientos = null };

        RespuestaMovimientosDto dto = ReporteClienteWS.Convertir(generado)!;

        Assert.False(dto.EsOk);
        Assert.NotNull(dto.Movimientos);
        Assert.Empty(dto.Movimientos);
    }
}
