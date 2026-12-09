package ec.edu.monster.controlador;

import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.vista.CuentaVista;
import ec.edu.monster.vista.Textos;
import java.util.List;

/** Depósito, retiro y transferencia: pide los datos, valida vacíos y presenta el resultado. */
public class CuentaControlador extends ControladorBase {

    private final CuentaVista vista;
    private final CuentaServicio servicio;

    public CuentaControlador(CuentaVista vista, CuentaServicio servicio) {
        super(vista);
        this.vista = vista;
        this.servicio = servicio;
    }

    public Resultado depositar() {
        vista.mostrarTitulo(Textos.TITULO_DEPOSITO);
        String cuenta = vista.pedirCodigoCuenta();
        if (vacio(cuenta)) {
            return campoObligatorio(Textos.CODIGO_CUENTA);
        }
        String importe = vista.pedirImporte();
        if (vacio(importe)) {
            return campoObligatorio(Textos.IMPORTE);
        }
        vista.mostrar(Textos.PROCESANDO);
        try {
            RespuestaDepositoDto r = servicio.depositar(cuenta, importe);
            return exito(Textos.EXITO_DEPOSITO, List.of(
                    Textos.CUENTA + ": " + r.getCodigoCuenta(),
                    Textos.IMPORTE + ": " + Textos.moneda(r.getImporte()),
                    Textos.SALDO_ANTERIOR + ": " + Textos.moneda(r.getSaldoAnterior()),
                    Textos.SALDO_NUEVO + ": " + Textos.moneda(r.getSaldoNuevo()),
                    Textos.NUMERO_MOVIMIENTO + ": " + r.getNumeroMovimiento()));
        } catch (ExcepcionServicio e) {
            return manejar(e);
        } catch (RuntimeException e) {
            return inesperado();
        }
    }

    public Resultado retirar() {
        vista.mostrarTitulo(Textos.TITULO_RETIRO);
        String cuenta = vista.pedirCodigoCuenta();
        if (vacio(cuenta)) {
            return campoObligatorio(Textos.CODIGO_CUENTA);
        }
        String importe = vista.pedirImporte();
        if (vacio(importe)) {
            return campoObligatorio(Textos.IMPORTE);
        }
        vista.mostrar(Textos.PROCESANDO);
        try {
            RespuestaRetiroDto r = servicio.retirar(cuenta, importe);
            return exito(Textos.EXITO_RETIRO, List.of(
                    Textos.CUENTA + ": " + r.getCodigoCuenta(),
                    Textos.IMPORTE + ": " + Textos.moneda(r.getImporte()),
                    Textos.SALDO_ANTERIOR + ": " + Textos.moneda(r.getSaldoAnterior()),
                    Textos.SALDO_NUEVO + ": " + Textos.moneda(r.getSaldoNuevo()),
                    Textos.NUMERO_MOVIMIENTO + ": " + r.getNumeroMovimiento()));
        } catch (ExcepcionServicio e) {
            return manejar(e);
        } catch (RuntimeException e) {
            return inesperado();
        }
    }

    public Resultado transferir() {
        vista.mostrarTitulo(Textos.TITULO_TRANSFERENCIA);
        String origen = vista.pedirCuentaOrigen();
        if (vacio(origen)) {
            return campoObligatorio(Textos.CUENTA_ORIGEN);
        }
        String destino = vista.pedirCuentaDestino();
        if (vacio(destino)) {
            return campoObligatorio(Textos.CUENTA_DESTINO);
        }
        String importe = vista.pedirImporte();
        if (vacio(importe)) {
            return campoObligatorio(Textos.IMPORTE);
        }
        vista.mostrar(Textos.PROCESANDO);
        try {
            RespuestaTransferenciaDto r = servicio.transferir(origen, destino, importe);
            return exito(Textos.EXITO_TRANSFERENCIA, List.of(
                    Textos.IMPORTE + ": " + Textos.moneda(r.getImporte()),
                    "",
                    Textos.CUENTA_ORIGEN + ": " + r.getCuentaOrigen(),
                    "  " + Textos.SALDO_ANTERIOR + ": " + Textos.moneda(r.getSaldoAnteriorOrigen()),
                    "  " + Textos.SALDO_NUEVO + ": " + Textos.moneda(r.getSaldoNuevoOrigen()),
                    "  " + Textos.NUMERO_MOVIMIENTO + ": " + r.getNumeroMovimientoOrigen(),
                    "",
                    Textos.CUENTA_DESTINO + ": " + r.getCuentaDestino(),
                    "  " + Textos.SALDO_ANTERIOR + ": " + Textos.moneda(r.getSaldoAnteriorDestino()),
                    "  " + Textos.SALDO_NUEVO + ": " + Textos.moneda(r.getSaldoNuevoDestino()),
                    "  " + Textos.NUMERO_MOVIMIENTO + ": " + r.getNumeroMovimientoDestino()));
        } catch (ExcepcionServicio e) {
            return manejar(e);
        } catch (RuntimeException e) {
            return inesperado();
        }
    }

    private Resultado exito(String mensaje, List<String> lineas) {
        vista.mostrarResultado(mensaje, lineas);
        vista.pausar();
        return Resultado.OPERACION_TERMINADA;
    }
}
