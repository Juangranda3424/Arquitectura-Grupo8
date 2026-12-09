package ec.edu.monster.mashup.service;

import ec.edu.monster.mashup.config.Transaccional;
import ec.edu.monster.mashup.model.Cuenta;
import ec.edu.monster.mashup.model.CuentaResumen;
import ec.edu.monster.mashup.model.Movimiento;
import ec.edu.monster.mashup.model.MovimientoDetalle;
import ec.edu.monster.mashup.model.ResultadoOperacion;
import ec.edu.monster.mashup.model.TipoMovimiento;
import ec.edu.monster.mashup.repository.CuentaRepository;
import ec.edu.monster.mashup.repository.MovimientoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

public class CuentaService {

    static final String CUENTA_INEXISTENTE = "La cuenta no existe";
    static final String CUENTA_INACTIVA = "La cuenta no está activa";
    static final String SALDO_INSUFICIENTE = "Saldo insuficiente";
    static final String VALOR_NO_POSITIVO = "El valor debe ser mayor que cero";
    static final String VALOR_INVALIDO =
            "Ingrese un valor numérico con máximo 2 decimales, usando punto decimal";
    static final String SALDO_EXCEDIDO = "La operación supera el saldo máximo permitido";

    /** Mayor valor que admite DECIMAL(15,2). */
    private static final BigDecimal MAXIMO = new BigDecimal("9999999999999.99");
    private static final Pattern NUMERO = Pattern.compile("-?\\d{1,13}(\\.\\d{1,2})?");

    private final CuentaRepository cuentas;
    private final MovimientoRepository movimientos;
    private final Transaccional transaccional;

    public CuentaService(CuentaRepository cuentas, MovimientoRepository movimientos,
            Transaccional transaccional) {
        this.cuentas = cuentas;
        this.movimientos = movimientos;
        this.transaccional = transaccional;
    }

    public List<CuentaResumen> listar(Long idCliente) {
        return cuentas.listarPorCliente(idCliente).stream()
                .map(c -> new CuentaResumen(c.getIdCuenta(), c.getNumeroCuenta(), c.getTipo(),
                        c.getSaldo(), c.getMoneda(), c.getEstado()))
                .toList();
    }

    /** @throws ExcepcionNegocio si la cuenta no es del cliente */
    public List<MovimientoDetalle> historial(Long idCliente, Long idCuenta) {
        boolean propia = listar(idCliente).stream().anyMatch(c -> c.getId().equals(idCuenta));
        if (!propia) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO, CUENTA_INEXISTENTE);
        }
        return movimientos.listarPorCuenta(idCuenta).stream()
                .map(m -> new MovimientoDetalle(m.getFecha(), TipoMovimiento.valueOf(m.getTipo()),
                        m.getValor(), m.getDescripcion(), m.getSaldoResultante()))
                .toList();
    }

    public ResultadoOperacion depositar(Long idCliente, Long idCuenta, BigDecimal valor) {
        return operar(idCliente, idCuenta, valor, TipoMovimiento.DEPOSITO, "Depósito bancario");
    }

    public ResultadoOperacion retirar(Long idCliente, Long idCuenta, BigDecimal valor) {
        return operar(idCliente, idCuenta, valor, TipoMovimiento.RETIRO, "Retiro bancario");
    }

    /** Convierte el texto del formulario; la regla de signo la aplica la operación. */
    public static BigDecimal leerValor(String texto) {
        if (texto == null || !NUMERO.matcher(texto.trim()).matches()) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, VALOR_INVALIDO);
        }
        return new BigDecimal(texto.trim());
    }

    private ResultadoOperacion operar(Long idCliente, Long idCuenta, BigDecimal valor,
            TipoMovimiento tipo, String descripcion) {
        validarValor(valor);
        if (idCuenta == null) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO, CUENTA_INEXISTENTE);
        }
        return transaccional.ejecutar(em -> {
            // La cuenta ajena se responde igual que la inexistente, para no revelarla
            Cuenta cuenta = cuentas.buscarParaActualizar(em, idCuenta)
                    .filter(c -> c.getCliente().getIdCliente().equals(idCliente))
                    .orElseThrow(() -> new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO, CUENTA_INEXISTENTE));
            if (!"ACTIVA".equals(cuenta.getEstado())) {
                throw new ExcepcionNegocio(CUENTA_INACTIVA);
            }
            BigDecimal anterior = cuenta.getSaldo();
            BigDecimal nuevo = calcularSaldo(anterior, valor, tipo);
            cuenta.setSaldo(nuevo);

            Movimiento movimiento = new Movimiento();
            movimiento.setCuenta(cuenta);
            movimiento.setTipo(tipo.name());
            movimiento.setValor(valor);
            movimiento.setDescripcion(descripcion);
            movimiento.setSaldoResultante(nuevo);
            movimientos.guardar(em, movimiento);

            return new ResultadoOperacion(tipo, valor, anterior, nuevo,
                    cuenta.getNumeroCuenta(), cuenta.getMoneda());
        });
    }

    static void validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, VALOR_NO_POSITIVO);
        }
        if (valor.stripTrailingZeros().scale() > 2 || valor.compareTo(MAXIMO) > 0) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, VALOR_INVALIDO);
        }
    }

    static BigDecimal calcularSaldo(BigDecimal saldo, BigDecimal valor, TipoMovimiento tipo) {
        BigDecimal nuevo = tipo.isSalida() ? saldo.subtract(valor) : saldo.add(valor);
        if (nuevo.signum() < 0) {
            throw new ExcepcionNegocio(SALDO_INSUFICIENTE);
        }
        if (nuevo.compareTo(MAXIMO) > 0) {
            throw new ExcepcionNegocio(SALDO_EXCEDIDO);
        }
        return nuevo;
    }
}
