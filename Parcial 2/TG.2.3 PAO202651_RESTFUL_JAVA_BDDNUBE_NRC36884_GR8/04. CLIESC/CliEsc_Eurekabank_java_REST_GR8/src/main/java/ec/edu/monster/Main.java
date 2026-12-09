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
import ec.edu.monster.api.AutenticacionClienteApi;
import ec.edu.monster.api.ReporteClienteApi;
import ec.edu.monster.api.TransaccionClienteApi;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Punto de arranque y de composición: instala el tema (claro/oscuro recordado), crea la sesión (una sola), los clientes
 * de los tres servicios, los servicios, las vistas y los controladores, y decide la navegación entre pantallas (los
 * controladores avisan qué ocurrió; aquí se decide a dónde ir). La barra lateral y el cierre de sesión se conectan aquí
 * también.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        EstilosUi.instalarLookAndFeel();   // antes de crear cualquier componente
        try {
            componer().setVisible(true);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null, Textos.ERROR_INESPERADO, Textos.NOMBRE_APLICACION,
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private static VentanaPrincipal componer() {
        Sesion sesion = new Sesion();
        AutenticacionServicio autenticacion = new AutenticacionServicio(AutenticacionClienteApi.crear(), sesion);
        CuentaServicio cuentas = new CuentaServicio(TransaccionClienteApi.crear(), sesion);
        MovimientoServicio movimientos = new MovimientoServicio(ReporteClienteApi.crear(), sesion);

        VentanaPrincipal ventana = new VentanaPrincipal();
        LoginVista loginVista = new LoginVista();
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

        // Navegación (barra lateral incluida)
        ventana.alNavegar(ventana::mostrar);
        Runnable alMenu = () -> ventana.mostrar(Pantalla.MENU);
        Runnable alLogin = () -> ventana.mostrar(Pantalla.LOGIN);
        Runnable alSesionNoValida = () -> {
            autenticacion.cerrarSesion();
            ventana.setUsuario(null, null);
            alLogin.run();
            loginVista.mostrarError(Textos.SESION_NO_VALIDA);
        };
        ventana.alCerrarSesion(() -> {
            autenticacion.cerrarSesion();
            ventana.setUsuario(null, null);
            alLogin.run();
        });

        MenuControlador menu = new MenuControlador(menuVista, sesion, autenticacion,
                opcion -> ventana.mostrar(switch (opcion) {
                    case DEPOSITO -> Pantalla.DEPOSITO;
                    case RETIRO -> Pantalla.RETIRO;
                    case TRANSFERENCIA -> Pantalla.TRANSFERENCIA;
                    case MOVIMIENTOS -> Pantalla.MOVIMIENTOS;
                }),
                alLogin);
        new AutenticacionControlador(loginVista, autenticacion, () -> {
            menu.mostrarSaludo();
            ventana.setUsuario(sesion.getNombre(), sesion.getPaterno());
            alMenu.run();
        });
        new CuentaControlador(depositoVista, cuentas, alMenu, alSesionNoValida);
        new CuentaControlador(retiroVista, cuentas, alMenu, alSesionNoValida);
        new TransferenciaControlador(transferenciaVista, cuentas, alMenu, alSesionNoValida);
        new MovimientoControlador(movimientoVista, movimientos, alMenu, alSesionNoValida);

        alLogin.run();
        return ventana;
    }
}
