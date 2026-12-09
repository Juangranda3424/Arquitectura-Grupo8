package ec.edu.monster;

import ec.edu.monster.controlador.AutenticacionControlador;
import ec.edu.monster.controlador.CuentaControlador;
import ec.edu.monster.controlador.MenuControlador;
import ec.edu.monster.controlador.MovimientoControlador;
import ec.edu.monster.controlador.OpcionMenu;
import ec.edu.monster.controlador.Resultado;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.vista.AutenticacionVista;
import ec.edu.monster.vista.CuentaVista;
import ec.edu.monster.vista.MenuVista;
import ec.edu.monster.vista.MovimientoVista;
import ec.edu.monster.vista.Textos;
import ec.edu.monster.api.AutenticacionClienteApi;
import ec.edu.monster.api.ReporteClienteApi;
import ec.edu.monster.api.TransaccionClienteApi;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;

/**
 * Punto de composición: crea los clientes de los servicios, los servicios, las vistas y los controladores, y ejecuta el
 * bucle de navegación (inicio → menú → operación → menú).
 *
 * @author: Frederick Tipán
 */
public class Main {

    private enum Pantalla { INICIO, MENU, FIN }

    public static void main(String[] args) {
        // Las tildes y la ñ salen bien si la terminal también está en UTF-8 (chcp 65001 en cmd)
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        try {
            ejecutar();
        } catch (NoSuchElementException e) {
            // entrada cerrada (Ctrl+Z / Ctrl+D): fin del programa
            System.out.println();
        } catch (RuntimeException e) {
            System.err.println("No fue posible iniciar el cliente: " + e.getMessage());
        }
    }

    private static void ejecutar() {
        Sesion sesion = new Sesion();
        AutenticacionControlador autenticacion = new AutenticacionControlador(new AutenticacionVista(),
                new AutenticacionServicio(AutenticacionClienteApi.crear(), sesion));
        MenuControlador menu = new MenuControlador(new MenuVista(), sesion);
        CuentaControlador cuenta = new CuentaControlador(new CuentaVista(),
                new CuentaServicio(TransaccionClienteApi.crear(), sesion));
        MovimientoControlador movimiento = new MovimientoControlador(new MovimientoVista(),
                new MovimientoServicio(ReporteClienteApi.crear(), sesion));

        autenticacion.mostrarPortada();
        Pantalla pantalla = Pantalla.INICIO;
        while (pantalla != Pantalla.FIN) {
            try {
                pantalla = switch (pantalla) {
                    case INICIO -> inicio(autenticacion.iniciar());
                    case MENU -> menu(menu.elegir(), autenticacion, cuenta, movimiento);
                    case FIN -> Pantalla.FIN;
                };
            } catch (NoSuchElementException e) {
                throw e;
            } catch (RuntimeException e) {
                System.err.println(Textos.ERROR_INESPERADO);
                sesion.limpiar();
                pantalla = Pantalla.INICIO;
            }
        }
    }

    private static Pantalla inicio(Resultado resultado) {
        return switch (resultado) {
            case SESION_INICIADA -> Pantalla.MENU;
            case SALIR -> Pantalla.FIN;
            default -> Pantalla.INICIO;
        };
    }

    private static Pantalla menu(OpcionMenu opcion, AutenticacionControlador autenticacion, CuentaControlador cuenta,
            MovimientoControlador movimiento) {
        Resultado resultado = switch (opcion) {
            case DEPOSITO -> cuenta.depositar();
            case RETIRO -> cuenta.retirar();
            case TRANSFERENCIA -> cuenta.transferir();
            case MOVIMIENTOS -> movimiento.consultar();
            case CERRAR_SESION -> autenticacion.cerrarSesion();
        };
        if (resultado == Resultado.SESION_INVALIDA) {
            resultado = autenticacion.sesionNoValida();
        }
        return resultado == Resultado.SESION_CERRADA ? Pantalla.INICIO : Pantalla.MENU;
    }
}
