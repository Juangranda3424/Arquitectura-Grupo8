namespace ec.edu.monster.mashup.vista;

public enum PantallaMashup
{
    Login,
    Panel,
    Perfil,
    Cuentas,
    Movimientos,
    Conversion,
    PagoQr,
    ConfirmarPago,
    Comprobante,
    HistorialPagos,
    Comercios,
    QrComercio,
    Agencias
}

/// <summary>Textos de pantalla del Mashup: los mismos del Mashup web.</summary>
public static class TextosMashup
{
    public const string NombreAplicacion = "EurekaBank Mashup";
    public const string Usuario = "Usuario";
    public const string Clave = "Contraseña";
    public const string IniciarSesion = "Iniciar sesión";
    public const string IniciandoSesion = "Iniciando sesión…";
    public const string CamposVacios = "Ingrese el usuario y la contraseña";
    public const string BotonSoa = "SOA";
    public const string BotonMashup = "Mashup";
    public const string CerrarSesion = "Cerrar sesión";
    public const string SesionCerrada = "Sesión cerrada correctamente";
    public const string SesionNoValida = "La sesión ya no es válida. Inicie sesión nuevamente";
    public const string Volver = "Volver";
    public const string Consultando = "Consultando…";
    public const string TituloPanel = "Panel principal";
    public const string OpcionPerfil = "Mi perfil";
    public const string DescripcionPerfil = "Consultar información personal";
    public const string Nombre = "Nombre";
    public const string Identificacion = "Identificación";
    public const string Correo = "Correo";
    public const string Telefono = "Teléfono";
    public const string NoRegistrado = "No registrado";
    public const string TituloCuentas = "Mis cuentas";
    public const string DescripcionCuentas = "Consultar cuentas y saldos";
    public const string SinCuentas = "No tiene cuentas registradas.";
    public const string SaldoDisponible = "Saldo disponible";
    public const string TituloMovimientos = "Movimientos";
    public const string DescripcionMovimientos = "Historial, depósitos y retiros";
    public const string Cuenta = "Cuenta";
    public const string Consultar = "Consultar";
    public const string RegistrarOperacion = "Registrar operación";
    public const string Operacion = "Operación";
    public const string Deposito = "Depósito";
    public const string Retiro = "Retiro";
    public const string Valor = "Valor";
    public const string Registrar = "Registrar";
    public const string Historial = "Historial";
    public const string SinMovimientos = "La cuenta no tiene movimientos.";
    public const string CuentaInactiva = "Esta cuenta está inactiva y no admite operaciones";
    public const string CuentaNoExiste = "La cuenta no existe";
    public const string Procesando = "Procesando…";
    public const string TituloConversion = "Conversión monetaria";
    public const string DescripcionConversion = "Consultar tasas externas";
    public const string ConvertirSaldoTitulo = "Convertir el saldo de una cuenta";
    public const string MonedaDestino = "Moneda de destino";
    public const string ConvertirSaldo = "Convertir saldo";
    public const string ConvertirImporteTitulo = "Convertir un importe";
    public const string Importe = "Importe";
    public const string MonedaOrigen = "Moneda de origen";
    public const string ConvertirImporte = "Convertir importe";
    public const string MismaMoneda = "Misma moneda: no se consultó la tasa";

    public const string TituloPagoQr = "Pagar con QR";
    public const string DescripcionPagoQr = "Pagar a establecimientos";
    public const string InstruccionQr = "Enfoque el código QR del establecimiento con la cámara o cargue una imagen del código.";
    public const string Escanear = "Escanear con la cámara";
    public const string CargarImagen = "Cargar imagen";
    public const string ManualTitulo = "O introduzca el código manualmente";
    public const string CodigoEstablecimiento = "Código del establecimiento";
    public const string BuscarEstablecimiento = "Buscar establecimiento";
    public const string ImagenSinQr = "No se encontró un código QR en la imagen";
    public const string ImagenIlegible = "No se pudo leer la imagen";
    public const string SinCamara = "No hay permiso o cámara disponible. Cargue una imagen o escriba el código";
    public const string TituloConfirmar = "Confirmar pago";
    public const string Establecimiento = "Establecimiento";
    public const string Ruc = "RUC";
    public const string Direccion = "Dirección";
    public const string DatosPago = "Datos del pago";
    public const string CuentaOrigen = "Cuenta de origen";
    public const string ImportePagar = "Importe a pagar (USD)";
    public const string Revise = "Revise el establecimiento y el importe antes de confirmar.";
    public const string ConfirmarPago = "Confirmar pago";
    public const string Cancelar = "Cancelar";
    public const string SinCuentasActivas = "No tiene cuentas activas para pagar";
    public const string TituloComprobante = "Comprobante de pago";
    public const string Institucion = "Institución";
    public const string NombreBanco = "EurekaBank";
    public const string Referencia = "Referencia";
    public const string Cliente = "Cliente";
    public const string TipoOperacion = "Tipo de operación";
    public const string PagoQr = "Pago QR";
    public const string Estado = "Estado";
    public const string Fecha = "Fecha";
    public const string NotaComprobante = "Comprobante de un pago simulado, sin valor financiero.";
    public const string TituloHistorialPagos = "Historial de pagos";
    public const string DescripcionHistorialPagos = "Consultar comprobantes";
    public const string SinPagos = "Todavía no ha realizado pagos con QR.";
    public const string VerComprobante = "Ver";

    public const string TituloComercios = "Comercios";
    public const string DescripcionComercios = "Registrar comercios y generar QR";
    public const string SinComercios = "No hay comercios registrados.";
    public const string VerQr = "Ver QR";
    public const string GenerarQr = "Generar QR";
    public const string QrNoDisponible = "QR no disponible";
    public const string RegistrarComercio = "Registrar comercio";
    public const string NombreComercio = "Nombre del comercio";
    public const string Ruc13 = "RUC (13 dígitos)";
    public const string TelefonoOpcional = "Teléfono (opcional)";
    public const string ComercioRegistrado = "Comercio registrado correctamente";
    public const string TituloQr = "Código QR";
    public const string QrAlt = "Código QR de pago del comercio";
    public const string DescargarImagen = "Descargar imagen";
    public const string Compartir = "Compartir";
    public const string ImagenGuardada = "Imagen guardada";
    public const string ImagenNoGuardada = "No se pudo guardar la imagen";
    public const string ImagenNoCompartida = "No se pudo compartir la imagen";
    public const string CompartirQr = "Compartir código QR";

    public const string TituloAgencias = "Agencias y rutas";
    public const string DescripcionAgencias = "Ubicar agencias en el mapa";

    public static string Bienvenida(string? nombre, bool esAdmin) =>
        "Bienvenido, " + nombre + (esAdmin ? " (administrador)." : ".");
}
