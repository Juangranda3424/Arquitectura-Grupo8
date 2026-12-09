package ec.edu.monster;

import ec.edu.monster.controlador.AutenticacionControlador;
import ec.edu.monster.controlador.CuentaControlador;
import ec.edu.monster.controlador.MenuControlador;
import ec.edu.monster.controlador.MovimientoControlador;
import ec.edu.monster.controlador.TransferenciaControlador;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.vista.CuentaVista;
import ec.edu.monster.vista.LoginVista;
import ec.edu.monster.vista.MenuVista;
import ec.edu.monster.vista.MovimientoVista;
import ec.edu.monster.vista.Pantalla;
import ec.edu.monster.vista.Textos;
import ec.edu.monster.vista.TransferenciaVista;
import ec.edu.monster.vista.VentanaPrincipal;
import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.Tema;
import ec.edu.monster.ws.AutenticacionClienteWS;
import ec.edu.monster.ws.ReporteClienteWS;
import ec.edu.monster.ws.TransaccionClienteWS;

/**
 * Composición de la aplicación de escritorio: una sola sesión, los clientes de los tres servicios y las pantallas con
 * sus controladores. Aquí se decide la navegación y se atiende el cambio de modo claro/oscuro.
 *
 * <p>Los servicios se crean una vez y viven toda la ejecución: al cambiar de modo solo se reconstruyen las pantallas,
 * así que la sesión del empleado no se pierde.</p>
 */
public final class Aplicacion {

    private final Sesion sesion = new Sesion();
    private final AutenticacionServicio autenticacion =
            new AutenticacionServicio(AutenticacionClienteWS.crear(), sesion);
    private final CuentaServicio cuentas = new CuentaServicio(TransaccionClienteWS.crear(), sesion);
    private final MovimientoServicio movimientos = new MovimientoServicio(ReporteClienteWS.crear(), sesion);

    private final VentanaPrincipal ventana = new VentanaPrincipal(this::cambiarTema);

    private Pantalla pantalla = Pantalla.LOGIN;
    private LoginVista loginVista;
    private MenuControlador menuControlador;

    public Aplicacion() {
        ventana.alNavegar(this::ir);
    }

    /** Arranca la interfaz con la pantalla de acceso. */
    public void iniciar() {
        construirPantallas();
        ventana.mostrar(pantalla);
        ventana.setVisible(true);
    }

    /** Cambia entre modo claro y oscuro: guarda la preferencia y reconstruye las pantallas con la paleta nueva. */
    private void cambiarTema() {
        Tema.alternar();
        EstilosUi.instalarLookAndFeel();
        boolean conSesion = sesion.estaActiva();
        ventana.reiniciar();
        construirPantallas();
        if (conSesion) {
            menuControlador.mostrarSaludo();
            ventana.setUsuario(Textos.empleado(sesion.getNombre(), sesion.getPaterno(), sesion.getCodigoEmpleado()));
        }
        ventana.mostrar(pantalla);
    }

    /** Crea las vistas y las conecta con sus controladores (se repite al cambiar de modo). */
    private void construirPantallas() {
        loginVista = new LoginVista();
        MenuVista menuVista = new MenuVista();
        CuentaVista depositoVista = new CuentaVista(CuentaVista.Tipo.DEPOSITO);
        CuentaVista retiroVista = new CuentaVista(CuentaVista.Tipo.RETIRO);
        TransferenciaVista transferenciaVista = new TransferenciaVista();
        MovimientoVista movimientoVista = new MovimientoVista();

        ventana.agregar(Pantalla.LOGIN, loginVista);
        ventana.agregar(Pantalla.MENU, menuVista);
        ventana.agregar(Pantalla.DEPOSITO, depositoVista);
        ventana.agregar(Pantalla.RETIRO, retiroVista);
        ventana.agregar(Pantalla.TRANSFERENCIA, transferenciaVista);
        ventana.agregar(Pantalla.MOVIMIENTOS, movimientoVista);

        Runnable alSesionNoValida = () -> {
            autenticacion.cerrarSesion();
            ventana.setUsuario(null);
            ir(Pantalla.LOGIN);
            loginVista.mostrarError(Textos.SESION_NO_VALIDA);
        };

        menuControlador = new MenuControlador(menuVista, sesion, autenticacion,
                opcion -> ir(aPantalla(opcion)),
                () -> {
                    ventana.setUsuario(null);
                    ir(Pantalla.LOGIN);
                    loginVista.mostrarExito(Textos.SESION_CERRADA);
                });
        new AutenticacionControlador(loginVista, autenticacion, () -> {
            menuControlador.mostrarSaludo();
            ventana.setUsuario(Textos.empleado(sesion.getNombre(), sesion.getPaterno(), sesion.getCodigoEmpleado()));
            ir(Pantalla.MENU);
        });
        new CuentaControlador(depositoVista, cuentas, () -> ir(Pantalla.MENU), alSesionNoValida);
        new CuentaControlador(retiroVista, cuentas, () -> ir(Pantalla.MENU), alSesionNoValida);
        new TransferenciaControlador(transferenciaVista, cuentas, () -> ir(Pantalla.MENU), alSesionNoValida);
        new MovimientoControlador(movimientoVista, movimientos, () -> ir(Pantalla.MENU), alSesionNoValida);
    }

    private void ir(Pantalla destino) {
        pantalla = destino;
        ventana.mostrar(destino);
    }

    private static Pantalla aPantalla(MenuVista.Opcion opcion) {
        return switch (opcion) {
            case DEPOSITO -> Pantalla.DEPOSITO;
            case RETIRO -> Pantalla.RETIRO;
            case TRANSFERENCIA -> Pantalla.TRANSFERENCIA;
            case MOVIMIENTOS -> Pantalla.MOVIMIENTOS;
        };
    }
}
