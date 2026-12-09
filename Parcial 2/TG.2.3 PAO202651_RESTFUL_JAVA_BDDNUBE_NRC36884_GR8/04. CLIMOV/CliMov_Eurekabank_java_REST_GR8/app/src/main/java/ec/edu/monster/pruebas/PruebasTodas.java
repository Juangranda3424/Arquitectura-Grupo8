package ec.edu.monster.pruebas;

/**
 * Ejecuta todas las pruebas manuales del proyecto, numeradas de corrido (servicios y api), y termina con código 0 si todas
 * pasan. Cada clase también se puede ejecutar por separado con <i>Run File</i> desde Android Studio.
 * No hay pruebas manuales de los controladores: usan {@code LiveData} y no corren sin el entorno de Android (sus pruebas
 * están en {@code src/test}). Tampoco de {@code TransporteHttp}, que abre conexiones reales.
 */
public class PruebasTodas {

    public static void main(String[] args) {
        Verificador servicio = PruebasServicio.ejecutar(1);
        Verificador api = PruebasApi.ejecutar(servicio.total() + 1);
        int total = servicio.total() + api.total();
        int codigo = Math.max(servicio.resumen(), api.resumen());
        System.out.println("=== Total: " + total + " pruebas manuales ===");
        System.exit(codigo);
    }
}
