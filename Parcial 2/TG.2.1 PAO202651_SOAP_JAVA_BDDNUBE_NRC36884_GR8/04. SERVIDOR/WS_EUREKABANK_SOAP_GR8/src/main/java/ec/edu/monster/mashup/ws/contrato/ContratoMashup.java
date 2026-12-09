package ec.edu.monster.mashup.ws.contrato;

import ec.edu.monster.ws.contrato.RespuestaBase;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;

/**
 * Tipos del contrato SOAP del Mashup (ServicioMashup). Todo valor viaja como texto (R7); los campos sin valor
 * se omiten y las listas llegan vacías, nunca ausentes. Ningún campo propio de una respuesta se llama
 * {@code estado}, {@code codigo} ni {@code mensaje} (chocarían con la envoltura): por eso el estado de una
 * cuenta, comercio o pago se publica como {@code estadoCuenta}, {@code estadoComercio} y {@code estadoPago},
 * y el código de una agencia como {@code codigoAgencia}.
 */
public final class ContratoMashup {

    private ContratoMashup() {
    }

    /** Elemento de lista: cuenta. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "MashupCuenta", propOrder = {"id", "numero", "tipo", "saldo", "moneda", "estadoCuenta"})
    public static class Cuenta {

        private String id;
        private String numero;
        private String tipo;
        private String saldo;
        private String moneda;
        private String estadoCuenta;

        public Cuenta() {
        }

        public Cuenta(String id, String numero, String tipo, String saldo, String moneda, String estadoCuenta) {
            this.id = id;
            this.numero = numero;
            this.tipo = tipo;
            this.saldo = saldo;
            this.moneda = moneda;
            this.estadoCuenta = estadoCuenta;
        }

        public String getId() {
            return id;
        }

        public String getNumero() {
            return numero;
        }

        public String getTipo() {
            return tipo;
        }

        public String getSaldo() {
            return saldo;
        }

        public String getMoneda() {
            return moneda;
        }

        public String getEstadoCuenta() {
            return estadoCuenta;
        }
    }

    /** Elemento de lista: movimiento. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "MashupMovimiento", propOrder = {"fecha", "tipo", "valor", "descripcion", "saldoResultante"})
    public static class Movimiento {

        private String fecha;
        private String tipo;
        private String valor;
        private String descripcion;
        private String saldoResultante;

        public Movimiento() {
        }

        public Movimiento(String fecha, String tipo, String valor, String descripcion, String saldoResultante) {
            this.fecha = fecha;
            this.tipo = tipo;
            this.valor = valor;
            this.descripcion = descripcion;
            this.saldoResultante = saldoResultante;
        }

        public String getFecha() {
            return fecha;
        }

        public String getTipo() {
            return tipo;
        }

        public String getValor() {
            return valor;
        }

        public String getDescripcion() {
            return descripcion;
        }

        public String getSaldoResultante() {
            return saldoResultante;
        }
    }

    /** Elemento de lista: comercio. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "MashupComercio", propOrder = {"id", "nombre", "ruc", "numeroCuenta", "estadoComercio", "idQR", "token"})
    public static class Comercio {

        private String id;
        private String nombre;
        private String ruc;
        private String numeroCuenta;
        private String estadoComercio;
        private String idQR;
        private String token;

        public Comercio() {
        }

        public Comercio(String id, String nombre, String ruc, String numeroCuenta, String estadoComercio, String idQR, String token) {
            this.id = id;
            this.nombre = nombre;
            this.ruc = ruc;
            this.numeroCuenta = numeroCuenta;
            this.estadoComercio = estadoComercio;
            this.idQR = idQR;
            this.token = token;
        }

        public String getId() {
            return id;
        }

        public String getNombre() {
            return nombre;
        }

        public String getRuc() {
            return ruc;
        }

        public String getNumeroCuenta() {
            return numeroCuenta;
        }

        public String getEstadoComercio() {
            return estadoComercio;
        }

        public String getIdQR() {
            return idQR;
        }

        public String getToken() {
            return token;
        }
    }

    /** Elemento de lista: pago. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "MashupPago", propOrder = {"referencia", "cliente", "comercio", "importe", "moneda", "cuentaOrigen", "estadoPago", "fecha"})
    public static class Pago {

        private String referencia;
        private String cliente;
        private String comercio;
        private String importe;
        private String moneda;
        private String cuentaOrigen;
        private String estadoPago;
        private String fecha;

        public Pago() {
        }

        public Pago(String referencia, String cliente, String comercio, String importe, String moneda, String cuentaOrigen, String estadoPago, String fecha) {
            this.referencia = referencia;
            this.cliente = cliente;
            this.comercio = comercio;
            this.importe = importe;
            this.moneda = moneda;
            this.cuentaOrigen = cuentaOrigen;
            this.estadoPago = estadoPago;
            this.fecha = fecha;
        }

        public String getReferencia() {
            return referencia;
        }

        public String getCliente() {
            return cliente;
        }

        public String getComercio() {
            return comercio;
        }

        public String getImporte() {
            return importe;
        }

        public String getMoneda() {
            return moneda;
        }

        public String getCuentaOrigen() {
            return cuentaOrigen;
        }

        public String getEstadoPago() {
            return estadoPago;
        }

        public String getFecha() {
            return fecha;
        }
    }

    /** Elemento de lista: agencia. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "MashupAgencia", propOrder = {"id", "codigoAgencia", "nombre", "direccion", "ciudad", "provincia", "telefono", "horario", "servicios", "latitud", "longitud"})
    public static class Agencia {

        private String id;
        private String codigoAgencia;
        private String nombre;
        private String direccion;
        private String ciudad;
        private String provincia;
        private String telefono;
        private String horario;
        private String servicios;
        private String latitud;
        private String longitud;

        public Agencia() {
        }

        public Agencia(String id, String codigoAgencia, String nombre, String direccion, String ciudad, String provincia, String telefono, String horario, String servicios, String latitud, String longitud) {
            this.id = id;
            this.codigoAgencia = codigoAgencia;
            this.nombre = nombre;
            this.direccion = direccion;
            this.ciudad = ciudad;
            this.provincia = provincia;
            this.telefono = telefono;
            this.horario = horario;
            this.servicios = servicios;
            this.latitud = latitud;
            this.longitud = longitud;
        }

        public String getId() {
            return id;
        }

        public String getCodigoAgencia() {
            return codigoAgencia;
        }

        public String getNombre() {
            return nombre;
        }

        public String getDireccion() {
            return direccion;
        }

        public String getCiudad() {
            return ciudad;
        }

        public String getProvincia() {
            return provincia;
        }

        public String getTelefono() {
            return telefono;
        }

        public String getHorario() {
            return horario;
        }

        public String getServicios() {
            return servicios;
        }

        public String getLatitud() {
            return latitud;
        }

        public String getLongitud() {
            return longitud;
        }
    }

    /** Respuesta de sesion: los campos solo existen si hubo éxito. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupSesion", propOrder = {"clienteId", "nombre", "rol"})
    public static class RespuestaSesion extends RespuestaBase {

        private String clienteId;
        private String nombre;
        private String rol;

        public RespuestaSesion() {
        }

        public void cargarDatos(String clienteId, String nombre, String rol) {
            this.clienteId = clienteId;
            this.nombre = nombre;
            this.rol = rol;
        }

        public String getClienteId() {
            return clienteId;
        }

        public String getNombre() {
            return nombre;
        }

        public String getRol() {
            return rol;
        }
    }

    /** Respuesta de perfil: los campos solo existen si hubo éxito. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupPerfil", propOrder = {"nombreCompleto", "identificacion", "correo", "telefono"})
    public static class RespuestaPerfil extends RespuestaBase {

        private String nombreCompleto;
        private String identificacion;
        private String correo;
        private String telefono;

        public RespuestaPerfil() {
        }

        public void cargarDatos(String nombreCompleto, String identificacion, String correo, String telefono) {
            this.nombreCompleto = nombreCompleto;
            this.identificacion = identificacion;
            this.correo = correo;
            this.telefono = telefono;
        }

        public String getNombreCompleto() {
            return nombreCompleto;
        }

        public String getIdentificacion() {
            return identificacion;
        }

        public String getCorreo() {
            return correo;
        }

        public String getTelefono() {
            return telefono;
        }
    }

    /** Respuesta con lista de cuentas (vacía si hubo error). */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupCuentas", propOrder = {"cuentas"})
    public static class RespuestaCuentas extends RespuestaBase {

        @XmlElementWrapper(name = "cuentas")
        @XmlElement(name = "cuenta")
        private List<Cuenta> cuentas = new ArrayList<>();

        public RespuestaCuentas() {
        }

        public List<Cuenta> getCuentas() {
            return cuentas;
        }
    }

    /** Respuesta con lista de movimientos (vacía si hubo error). */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupMovimientos", propOrder = {"movimientos"})
    public static class RespuestaMovimientos extends RespuestaBase {

        @XmlElementWrapper(name = "movimientos")
        @XmlElement(name = "movimiento")
        private List<Movimiento> movimientos = new ArrayList<>();

        public RespuestaMovimientos() {
        }

        public List<Movimiento> getMovimientos() {
            return movimientos;
        }
    }

    /** Respuesta de operacion: los campos solo existen si hubo éxito. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupOperacion", propOrder = {"tipo", "valor", "saldoAnterior", "saldoNuevo", "numeroCuenta", "moneda"})
    public static class RespuestaOperacion extends RespuestaBase {

        private String tipo;
        private String valor;
        private String saldoAnterior;
        private String saldoNuevo;
        private String numeroCuenta;
        private String moneda;

        public RespuestaOperacion() {
        }

        public void cargarDatos(String tipo, String valor, String saldoAnterior, String saldoNuevo, String numeroCuenta, String moneda) {
            this.tipo = tipo;
            this.valor = valor;
            this.saldoAnterior = saldoAnterior;
            this.saldoNuevo = saldoNuevo;
            this.numeroCuenta = numeroCuenta;
            this.moneda = moneda;
        }

        public String getTipo() {
            return tipo;
        }

        public String getValor() {
            return valor;
        }

        public String getSaldoAnterior() {
            return saldoAnterior;
        }

        public String getSaldoNuevo() {
            return saldoNuevo;
        }

        public String getNumeroCuenta() {
            return numeroCuenta;
        }

        public String getMoneda() {
            return moneda;
        }
    }

    /** Respuesta de conversion: los campos solo existen si hubo éxito. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupConversion", propOrder = {"importe", "origen", "destino", "tasa", "fecha", "resultado"})
    public static class RespuestaConversion extends RespuestaBase {

        private String importe;
        private String origen;
        private String destino;
        private String tasa;
        private String fecha;
        private String resultado;

        public RespuestaConversion() {
        }

        public void cargarDatos(String importe, String origen, String destino, String tasa, String fecha, String resultado) {
            this.importe = importe;
            this.origen = origen;
            this.destino = destino;
            this.tasa = tasa;
            this.fecha = fecha;
            this.resultado = resultado;
        }

        public String getImporte() {
            return importe;
        }

        public String getOrigen() {
            return origen;
        }

        public String getDestino() {
            return destino;
        }

        public String getTasa() {
            return tasa;
        }

        public String getFecha() {
            return fecha;
        }

        public String getResultado() {
            return resultado;
        }
    }

    /** Respuesta con lista de agencias (vacía si hubo error). */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupAgencias", propOrder = {"agencias"})
    public static class RespuestaAgencias extends RespuestaBase {

        @XmlElementWrapper(name = "agencias")
        @XmlElement(name = "agencia")
        private List<Agencia> agencias = new ArrayList<>();

        public RespuestaAgencias() {
        }

        public List<Agencia> getAgencias() {
            return agencias;
        }
    }

    /** Respuesta con lista de comercios (vacía si hubo error). */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupComercios", propOrder = {"comercios"})
    public static class RespuestaComercios extends RespuestaBase {

        @XmlElementWrapper(name = "comercios")
        @XmlElement(name = "comercio")
        private List<Comercio> comercios = new ArrayList<>();

        public RespuestaComercios() {
        }

        public List<Comercio> getComercios() {
            return comercios;
        }
    }

    /** Respuesta de qr: los campos solo existen si hubo éxito. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupQr", propOrder = {"idQR", "contenido", "imagenBase64"})
    public static class RespuestaQr extends RespuestaBase {

        private String idQR;
        private String contenido;
        private String imagenBase64;

        public RespuestaQr() {
        }

        public void cargarDatos(String idQR, String contenido, String imagenBase64) {
            this.idQR = idQR;
            this.contenido = contenido;
            this.imagenBase64 = imagenBase64;
        }

        public String getIdQR() {
            return idQR;
        }

        public String getContenido() {
            return contenido;
        }

        public String getImagenBase64() {
            return imagenBase64;
        }
    }

    /** Respuesta de datoscomercio: los campos solo existen si hubo éxito. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupDatosComercio", propOrder = {"nombre", "ruc", "direccion"})
    public static class RespuestaDatosComercio extends RespuestaBase {

        private String nombre;
        private String ruc;
        private String direccion;

        public RespuestaDatosComercio() {
        }

        public void cargarDatos(String nombre, String ruc, String direccion) {
            this.nombre = nombre;
            this.ruc = ruc;
            this.direccion = direccion;
        }

        public String getNombre() {
            return nombre;
        }

        public String getRuc() {
            return ruc;
        }

        public String getDireccion() {
            return direccion;
        }
    }

    /** Respuesta de referencia: los campos solo existen si hubo éxito. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupReferencia", propOrder = {"referencia"})
    public static class RespuestaReferencia extends RespuestaBase {

        private String referencia;

        public RespuestaReferencia() {
        }

        public void cargarDatos(String referencia) {
            this.referencia = referencia;
        }

        public String getReferencia() {
            return referencia;
        }
    }

    /** Respuesta de pago: los campos solo existen si hubo éxito. */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupPago", propOrder = {"referencia", "cliente", "comercio", "importe", "moneda", "cuentaOrigen", "estadoPago", "fecha"})
    public static class RespuestaPago extends RespuestaBase {

        private String referencia;
        private String cliente;
        private String comercio;
        private String importe;
        private String moneda;
        private String cuentaOrigen;
        private String estadoPago;
        private String fecha;

        public RespuestaPago() {
        }

        public void cargarDatos(String referencia, String cliente, String comercio, String importe, String moneda, String cuentaOrigen, String estadoPago, String fecha) {
            this.referencia = referencia;
            this.cliente = cliente;
            this.comercio = comercio;
            this.importe = importe;
            this.moneda = moneda;
            this.cuentaOrigen = cuentaOrigen;
            this.estadoPago = estadoPago;
            this.fecha = fecha;
        }

        public String getReferencia() {
            return referencia;
        }

        public String getCliente() {
            return cliente;
        }

        public String getComercio() {
            return comercio;
        }

        public String getImporte() {
            return importe;
        }

        public String getMoneda() {
            return moneda;
        }

        public String getCuentaOrigen() {
            return cuentaOrigen;
        }

        public String getEstadoPago() {
            return estadoPago;
        }

        public String getFecha() {
            return fecha;
        }
    }

    /** Respuesta con lista de pagos (vacía si hubo error). */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "RespuestaMashupPagos", propOrder = {"pagos"})
    public static class RespuestaPagos extends RespuestaBase {

        @XmlElementWrapper(name = "pagos")
        @XmlElement(name = "pago")
        private List<Pago> pagos = new ArrayList<>();

        public RespuestaPagos() {
        }

        public List<Pago> getPagos() {
            return pagos;
        }
    }
}
