package ec.edu.monster.pruebas;

/**
 * Ejecuta todas las pruebas manuales del proyecto, numeradas de corrido (servicios y ws), y termina con código 0 si todas
 * pasan. Cada clase también se puede ejecutar por separado con <i>Run File</i> desde Android Studio.
 * No hay pruebas manuales de los controladores: usan {@code LiveData} y no corren sin el entorno de Android (sus pruebas
 * están en {@code src/test}).
 */
public class PruebasTodas {

    public static void main(String[] args) {
        Verificador servicio = PruebasServicio.ejecutar(1);
        Verificador ws = PruebasWs.ejecutar(servicio.total() + 1);
        int total = servicio.total() + ws.total();
        int codigo = Math.max(servicio.resumen(), ws.resumen());
        System.out.println("=== Total: " + total + " pruebas manuales ===");
        System.exit(codigo);
    }
}
