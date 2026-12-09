using System.Runtime.Serialization;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.mashup.ws.contrato;

// Tipos del contrato SOAP de ServicioMashup. Todo valor viaja como texto; los campos sin valor se omiten y las
// listas llegan vacías, nunca ausentes. Ningún campo propio se llama estado, codigo ni mensaje (son de la envoltura).

[DataContract(Name = "MashupCuenta", Namespace = ConvencionSoap.Tns)]
public class MashupCuenta
{
    [DataMember(Name = "id", Order = 0, EmitDefaultValue = false)] public string? Id { get; private set; }
    [DataMember(Name = "numero", Order = 1, EmitDefaultValue = false)] public string? Numero { get; private set; }
    [DataMember(Name = "tipo", Order = 2, EmitDefaultValue = false)] public string? Tipo { get; private set; }
    [DataMember(Name = "saldo", Order = 3, EmitDefaultValue = false)] public string? Saldo { get; private set; }
    [DataMember(Name = "moneda", Order = 4, EmitDefaultValue = false)] public string? Moneda { get; private set; }
    [DataMember(Name = "estadoCuenta", Order = 5, EmitDefaultValue = false)] public string? EstadoCuenta { get; private set; }

    public MashupCuenta(string? id, string? numero, string? tipo, string? saldo, string? moneda, string? estadoCuenta)
    {
        Id = id;
        Numero = numero;
        Tipo = tipo;
        Saldo = saldo;
        Moneda = moneda;
        EstadoCuenta = estadoCuenta;
    }
}

[DataContract(Name = "MashupMovimiento", Namespace = ConvencionSoap.Tns)]
public class MashupMovimiento
{
    [DataMember(Name = "fecha", Order = 0, EmitDefaultValue = false)] public string? Fecha { get; private set; }
    [DataMember(Name = "tipo", Order = 1, EmitDefaultValue = false)] public string? Tipo { get; private set; }
    [DataMember(Name = "valor", Order = 2, EmitDefaultValue = false)] public string? Valor { get; private set; }
    [DataMember(Name = "descripcion", Order = 3, EmitDefaultValue = false)] public string? Descripcion { get; private set; }
    [DataMember(Name = "saldoResultante", Order = 4, EmitDefaultValue = false)] public string? SaldoResultante { get; private set; }

    public MashupMovimiento(string? fecha, string? tipo, string? valor, string? descripcion, string? saldoResultante)
    {
        Fecha = fecha;
        Tipo = tipo;
        Valor = valor;
        Descripcion = descripcion;
        SaldoResultante = saldoResultante;
    }
}

[DataContract(Name = "MashupComercio", Namespace = ConvencionSoap.Tns)]
public class MashupComercio
{
    [DataMember(Name = "id", Order = 0, EmitDefaultValue = false)] public string? Id { get; private set; }
    [DataMember(Name = "nombre", Order = 1, EmitDefaultValue = false)] public string? Nombre { get; private set; }
    [DataMember(Name = "ruc", Order = 2, EmitDefaultValue = false)] public string? Ruc { get; private set; }
    [DataMember(Name = "numeroCuenta", Order = 3, EmitDefaultValue = false)] public string? NumeroCuenta { get; private set; }
    [DataMember(Name = "estadoComercio", Order = 4, EmitDefaultValue = false)] public string? EstadoComercio { get; private set; }
    [DataMember(Name = "idQR", Order = 5, EmitDefaultValue = false)] public string? IdQR { get; private set; }
    [DataMember(Name = "token", Order = 6, EmitDefaultValue = false)] public string? Token { get; private set; }

    public MashupComercio(string? id, string? nombre, string? ruc, string? numeroCuenta, string? estadoComercio, string? idQR, string? token)
    {
        Id = id;
        Nombre = nombre;
        Ruc = ruc;
        NumeroCuenta = numeroCuenta;
        EstadoComercio = estadoComercio;
        IdQR = idQR;
        Token = token;
    }
}

[DataContract(Name = "MashupPago", Namespace = ConvencionSoap.Tns)]
public class MashupPago
{
    [DataMember(Name = "referencia", Order = 0, EmitDefaultValue = false)] public string? Referencia { get; private set; }
    [DataMember(Name = "cliente", Order = 1, EmitDefaultValue = false)] public string? Cliente { get; private set; }
    [DataMember(Name = "comercio", Order = 2, EmitDefaultValue = false)] public string? Comercio { get; private set; }
    [DataMember(Name = "importe", Order = 3, EmitDefaultValue = false)] public string? Importe { get; private set; }
    [DataMember(Name = "moneda", Order = 4, EmitDefaultValue = false)] public string? Moneda { get; private set; }
    [DataMember(Name = "cuentaOrigen", Order = 5, EmitDefaultValue = false)] public string? CuentaOrigen { get; private set; }
    [DataMember(Name = "estadoPago", Order = 6, EmitDefaultValue = false)] public string? EstadoPago { get; private set; }
    [DataMember(Name = "fecha", Order = 7, EmitDefaultValue = false)] public string? Fecha { get; private set; }

    public MashupPago(string? referencia, string? cliente, string? comercio, string? importe, string? moneda, string? cuentaOrigen, string? estadoPago, string? fecha)
    {
        Referencia = referencia;
        Cliente = cliente;
        Comercio = comercio;
        Importe = importe;
        Moneda = moneda;
        CuentaOrigen = cuentaOrigen;
        EstadoPago = estadoPago;
        Fecha = fecha;
    }
}

[DataContract(Name = "MashupAgencia", Namespace = ConvencionSoap.Tns)]
public class MashupAgencia
{
    [DataMember(Name = "id", Order = 0, EmitDefaultValue = false)] public string? Id { get; private set; }
    [DataMember(Name = "codigoAgencia", Order = 1, EmitDefaultValue = false)] public string? CodigoAgencia { get; private set; }
    [DataMember(Name = "nombre", Order = 2, EmitDefaultValue = false)] public string? Nombre { get; private set; }
    [DataMember(Name = "direccion", Order = 3, EmitDefaultValue = false)] public string? Direccion { get; private set; }
    [DataMember(Name = "ciudad", Order = 4, EmitDefaultValue = false)] public string? Ciudad { get; private set; }
    [DataMember(Name = "provincia", Order = 5, EmitDefaultValue = false)] public string? Provincia { get; private set; }
    [DataMember(Name = "telefono", Order = 6, EmitDefaultValue = false)] public string? Telefono { get; private set; }
    [DataMember(Name = "horario", Order = 7, EmitDefaultValue = false)] public string? Horario { get; private set; }
    [DataMember(Name = "servicios", Order = 8, EmitDefaultValue = false)] public string? Servicios { get; private set; }
    [DataMember(Name = "latitud", Order = 9, EmitDefaultValue = false)] public string? Latitud { get; private set; }
    [DataMember(Name = "longitud", Order = 10, EmitDefaultValue = false)] public string? Longitud { get; private set; }

    public MashupAgencia(string? id, string? codigoAgencia, string? nombre, string? direccion, string? ciudad, string? provincia, string? telefono, string? horario, string? servicios, string? latitud, string? longitud)
    {
        Id = id;
        CodigoAgencia = codigoAgencia;
        Nombre = nombre;
        Direccion = direccion;
        Ciudad = ciudad;
        Provincia = provincia;
        Telefono = telefono;
        Horario = horario;
        Servicios = servicios;
        Latitud = latitud;
        Longitud = longitud;
    }
}

[DataContract(Name = "RespuestaMashupSesion", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupSesion : RespuestaBase
{
    [DataMember(Name = "clienteId", Order = 0, EmitDefaultValue = false)] public string? ClienteId { get; private set; }
    [DataMember(Name = "nombre", Order = 1, EmitDefaultValue = false)] public string? Nombre { get; private set; }
    [DataMember(Name = "rol", Order = 2, EmitDefaultValue = false)] public string? Rol { get; private set; }

    public void CargarDatos(string? clienteId, string? nombre, string? rol)
    {
        ClienteId = clienteId;
        Nombre = nombre;
        Rol = rol;
    }
}

[DataContract(Name = "RespuestaMashupPerfil", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupPerfil : RespuestaBase
{
    [DataMember(Name = "nombreCompleto", Order = 0, EmitDefaultValue = false)] public string? NombreCompleto { get; private set; }
    [DataMember(Name = "identificacion", Order = 1, EmitDefaultValue = false)] public string? Identificacion { get; private set; }
    [DataMember(Name = "correo", Order = 2, EmitDefaultValue = false)] public string? Correo { get; private set; }
    [DataMember(Name = "telefono", Order = 3, EmitDefaultValue = false)] public string? Telefono { get; private set; }

    public void CargarDatos(string? nombreCompleto, string? identificacion, string? correo, string? telefono)
    {
        NombreCompleto = nombreCompleto;
        Identificacion = identificacion;
        Correo = correo;
        Telefono = telefono;
    }
}

[DataContract(Name = "RespuestaMashupOperacion", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupOperacion : RespuestaBase
{
    [DataMember(Name = "tipo", Order = 0, EmitDefaultValue = false)] public string? Tipo { get; private set; }
    [DataMember(Name = "valor", Order = 1, EmitDefaultValue = false)] public string? Valor { get; private set; }
    [DataMember(Name = "saldoAnterior", Order = 2, EmitDefaultValue = false)] public string? SaldoAnterior { get; private set; }
    [DataMember(Name = "saldoNuevo", Order = 3, EmitDefaultValue = false)] public string? SaldoNuevo { get; private set; }
    [DataMember(Name = "numeroCuenta", Order = 4, EmitDefaultValue = false)] public string? NumeroCuenta { get; private set; }
    [DataMember(Name = "moneda", Order = 5, EmitDefaultValue = false)] public string? Moneda { get; private set; }

    public void CargarDatos(string? tipo, string? valor, string? saldoAnterior, string? saldoNuevo, string? numeroCuenta, string? moneda)
    {
        Tipo = tipo;
        Valor = valor;
        SaldoAnterior = saldoAnterior;
        SaldoNuevo = saldoNuevo;
        NumeroCuenta = numeroCuenta;
        Moneda = moneda;
    }
}

[DataContract(Name = "RespuestaMashupConversion", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupConversion : RespuestaBase
{
    [DataMember(Name = "importe", Order = 0, EmitDefaultValue = false)] public string? Importe { get; private set; }
    [DataMember(Name = "origen", Order = 1, EmitDefaultValue = false)] public string? Origen { get; private set; }
    [DataMember(Name = "destino", Order = 2, EmitDefaultValue = false)] public string? Destino { get; private set; }
    [DataMember(Name = "tasa", Order = 3, EmitDefaultValue = false)] public string? Tasa { get; private set; }
    [DataMember(Name = "fecha", Order = 4, EmitDefaultValue = false)] public string? Fecha { get; private set; }
    [DataMember(Name = "resultado", Order = 5, EmitDefaultValue = false)] public string? Resultado { get; private set; }

    public void CargarDatos(string? importe, string? origen, string? destino, string? tasa, string? fecha, string? resultado)
    {
        Importe = importe;
        Origen = origen;
        Destino = destino;
        Tasa = tasa;
        Fecha = fecha;
        Resultado = resultado;
    }
}

[DataContract(Name = "RespuestaMashupQr", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupQr : RespuestaBase
{
    [DataMember(Name = "idQR", Order = 0, EmitDefaultValue = false)] public string? IdQR { get; private set; }
    [DataMember(Name = "contenido", Order = 1, EmitDefaultValue = false)] public string? Contenido { get; private set; }
    [DataMember(Name = "imagenBase64", Order = 2, EmitDefaultValue = false)] public string? ImagenBase64 { get; private set; }

    public void CargarDatos(string? idQR, string? contenido, string? imagenBase64)
    {
        IdQR = idQR;
        Contenido = contenido;
        ImagenBase64 = imagenBase64;
    }
}

[DataContract(Name = "RespuestaMashupDatosComercio", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupDatosComercio : RespuestaBase
{
    [DataMember(Name = "nombre", Order = 0, EmitDefaultValue = false)] public string? Nombre { get; private set; }
    [DataMember(Name = "ruc", Order = 1, EmitDefaultValue = false)] public string? Ruc { get; private set; }
    [DataMember(Name = "direccion", Order = 2, EmitDefaultValue = false)] public string? Direccion { get; private set; }

    public void CargarDatos(string? nombre, string? ruc, string? direccion)
    {
        Nombre = nombre;
        Ruc = ruc;
        Direccion = direccion;
    }
}

[DataContract(Name = "RespuestaMashupReferencia", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupReferencia : RespuestaBase
{
    [DataMember(Name = "referencia", Order = 0, EmitDefaultValue = false)] public string? Referencia { get; private set; }

    public void CargarDatos(string? referencia)
    {
        Referencia = referencia;
    }
}

[DataContract(Name = "RespuestaMashupPago", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupPago : RespuestaBase
{
    [DataMember(Name = "referencia", Order = 0, EmitDefaultValue = false)] public string? Referencia { get; private set; }
    [DataMember(Name = "cliente", Order = 1, EmitDefaultValue = false)] public string? Cliente { get; private set; }
    [DataMember(Name = "comercio", Order = 2, EmitDefaultValue = false)] public string? Comercio { get; private set; }
    [DataMember(Name = "importe", Order = 3, EmitDefaultValue = false)] public string? Importe { get; private set; }
    [DataMember(Name = "moneda", Order = 4, EmitDefaultValue = false)] public string? Moneda { get; private set; }
    [DataMember(Name = "cuentaOrigen", Order = 5, EmitDefaultValue = false)] public string? CuentaOrigen { get; private set; }
    [DataMember(Name = "estadoPago", Order = 6, EmitDefaultValue = false)] public string? EstadoPago { get; private set; }
    [DataMember(Name = "fecha", Order = 7, EmitDefaultValue = false)] public string? Fecha { get; private set; }

    public void CargarDatos(string? referencia, string? cliente, string? comercio, string? importe, string? moneda, string? cuentaOrigen, string? estadoPago, string? fecha)
    {
        Referencia = referencia;
        Cliente = cliente;
        Comercio = comercio;
        Importe = importe;
        Moneda = moneda;
        CuentaOrigen = cuentaOrigen;
        EstadoPago = estadoPago;
        Fecha = fecha;
    }
}

[CollectionDataContract(Name = "ListaMashupCuentas", ItemName = "cuenta", Namespace = ConvencionSoap.Tns)]
public class ListaMashupCuentas : List<MashupCuenta>;

[DataContract(Name = "RespuestaMashupCuentas", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupCuentas : RespuestaBase
{
    [DataMember(Name = "cuentas", Order = 0)]
    public ListaMashupCuentas Cuentas { get; private set; } = [];
}

[CollectionDataContract(Name = "ListaMashupMovimientos", ItemName = "movimiento", Namespace = ConvencionSoap.Tns)]
public class ListaMashupMovimientos : List<MashupMovimiento>;

[DataContract(Name = "RespuestaMashupMovimientos", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupMovimientos : RespuestaBase
{
    [DataMember(Name = "movimientos", Order = 0)]
    public ListaMashupMovimientos Movimientos { get; private set; } = [];
}

[CollectionDataContract(Name = "ListaMashupComercios", ItemName = "comercio", Namespace = ConvencionSoap.Tns)]
public class ListaMashupComercios : List<MashupComercio>;

[DataContract(Name = "RespuestaMashupComercios", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupComercios : RespuestaBase
{
    [DataMember(Name = "comercios", Order = 0)]
    public ListaMashupComercios Comercios { get; private set; } = [];
}

[CollectionDataContract(Name = "ListaMashupAgencias", ItemName = "agencia", Namespace = ConvencionSoap.Tns)]
public class ListaMashupAgencias : List<MashupAgencia>;

[DataContract(Name = "RespuestaMashupAgencias", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupAgencias : RespuestaBase
{
    [DataMember(Name = "agencias", Order = 0)]
    public ListaMashupAgencias Agencias { get; private set; } = [];
}

[CollectionDataContract(Name = "ListaMashupPagos", ItemName = "pago", Namespace = ConvencionSoap.Tns)]
public class ListaMashupPagos : List<MashupPago>;

[DataContract(Name = "RespuestaMashupPagos", Namespace = ConvencionSoap.Tns)]
public class RespuestaMashupPagos : RespuestaBase
{
    [DataMember(Name = "pagos", Order = 0)]
    public ListaMashupPagos Pagos { get; private set; } = [];
}
