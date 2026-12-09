package ec.edu.monster.vista;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

/**
 * Tema de la interfaz de consola de EurekaBank: qué colores usa cada papel y cómo se recuerda entre ejecuciones
 * (identidad compartida S8, modo claro/oscuro).
 *
 * <p>El tema se elige en este orden: la variable de entorno {@code EUREKA_TEMA} ({@code claro}/{@code oscuro}),
 * después el tema guardado en {@code ~/.eurekabank/tema-clicon-rest.txt} (cada cliente de consola recuerda el suyo) y,
 * si no hay ninguno, el fondo que anuncia {@code COLORFGBG} (oscuro por omisión). Los códigos son de 256 colores, los
 * que entienden las terminales actuales; {@link Consola} los ignora cuando la terminal no admite ANSI.</p>
 */
public enum Tema {

    CLARO(Map.of(
            Rol.PRIMARIO, "38;5;62",
            Rol.ACENTO, "38;5;98",
            Rol.TEXTO, "38;5;236",
            Rol.APAGADO, "38;5;240",
            Rol.BORDE, "38;5;244",
            Rol.EXITO, "38;5;28",
            Rol.ERROR, "38;5;160",
            Rol.AVISO, "38;5;172")),

    OSCURO(Map.of(
            Rol.PRIMARIO, "38;5;105",
            Rol.ACENTO, "38;5;141",
            Rol.TEXTO, "38;5;253",
            Rol.APAGADO, "38;5;245",
            Rol.BORDE, "38;5;60",
            Rol.EXITO, "38;5;42",
            Rol.ERROR, "38;5;203",
            Rol.AVISO, "38;5;214"));

    /** Papeles de color que la interfaz le pide al tema (indigo, violeta, textos y semánticos). */
    public enum Rol {
        PRIMARIO,
        ACENTO,
        TEXTO,
        APAGADO,
        BORDE,
        EXITO,
        ERROR,
        AVISO
    }

    /** Variable de entorno con la que se fija el tema sin tocar los archivos del usuario. */
    public static final String VARIABLE = "EUREKA_TEMA";

    private static final String CARPETA = ".eurekabank";
    private static final String ARCHIVO = "tema-clicon-rest.txt";

    private final Map<Rol, String> codigos;

    Tema(Map<Rol, String> codigos) {
        this.codigos = codigos;
    }

    /** Código ANSI (parámetros de {@code ESC[...m}) del papel pedido. */
    public String codigo(Rol rol) {
        return codigos.getOrDefault(rol, "");
    }

    /** Nombre del tema tal como lo ve el usuario: {@code claro} u {@code oscuro}. */
    public String nombre() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Tema opuesto() {
        return this == CLARO ? OSCURO : CLARO;
    }

    /** Tema que corresponde al nombre escrito; {@code null} si no se reconoce. */
    public static Tema porNombre(String valor) {
        if (valor == null) {
            return null;
        }
        return switch (valor.strip().toLowerCase(Locale.ROOT)) {
            case "claro", "light", "dia", "día" -> CLARO;
            case "oscuro", "dark", "noche" -> OSCURO;
            default -> null;
        };
    }

    /** Tema con el que arranca la aplicación. */
    public static Tema inicial() {
        Tema configurado = porNombre(System.getenv(VARIABLE));
        if (configurado != null) {
            return configurado;
        }
        Tema guardado = leer();
        if (guardado != null) {
            return guardado;
        }
        return porFondo();
    }

    /** Guarda este tema para la próxima ejecución; si no se puede escribir, vale solo para esta sesión. */
    public void guardar() {
        try {
            Path archivo = archivo();
            Files.createDirectories(archivo.getParent());
            Files.writeString(archivo, nombre() + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException ignorada) {
            // sin permiso de escritura: el tema se queda solo en memoria
        }
    }

    /** Fondo claro u oscuro según {@code COLORFGBG}; oscuro si la terminal no lo dice. */
    private static Tema porFondo() {
        String colorFgbg = System.getenv("COLORFGBG");
        if (colorFgbg != null) {
            String[] partes = colorFgbg.split(";");
            try {
                int fondo = Integer.parseInt(partes[partes.length - 1].strip());
                return fondo >= 7 ? CLARO : OSCURO;
            } catch (NumberFormatException ignorada) {
                // se usa el tema por omisión
            }
        }
        return OSCURO;
    }

    private static Tema leer() {
        try {
            Path archivo = archivo();
            if (!Files.isRegularFile(archivo)) {
                return null;
            }
            return porNombre(Files.readString(archivo, StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException ignorada) {
            return null;
        }
    }

    private static Path archivo() {
        return Path.of(System.getProperty("user.home", "."), CARPETA, ARCHIVO);
    }
}
