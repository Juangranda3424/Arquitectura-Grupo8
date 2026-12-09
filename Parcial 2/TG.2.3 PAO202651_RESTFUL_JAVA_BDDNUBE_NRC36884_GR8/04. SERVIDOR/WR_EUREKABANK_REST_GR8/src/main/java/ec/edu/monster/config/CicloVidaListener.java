package ec.edu.monster.config;

import ec.edu.monster.mashup.config.JpaUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.nio.file.Path;
import java.util.logging.Logger;

/**
 * Valida la configuración de la base de datos al desplegar (falla ahora, con un mensaje claro, y no en la
 * primera consulta) y libera las conexiones del Mashup al replegar.
 */
@WebListener
public class CicloVidaListener implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(CicloVidaListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        try {
            String raiz = evento.getServletContext().getRealPath("/");
            Entorno entorno = raiz == null ? Entorno.cargar() : Entorno.cargar(Path.of(raiz));
            entorno.obligatorio(ConfiguracionBD.VARIABLE_URL);
            entorno.obligatorio(ConfiguracionBD.VARIABLE_USUARIO);
            entorno.obligatorio(ConfiguracionBD.VARIABLE_CLAVE);
            LOG.info(() -> entorno.describir(ConfiguracionBD.VARIABLE_URL, ConfiguracionBD.VARIABLE_USUARIO,
                    ConfiguracionBD.VARIABLE_CLAVE));
            ConfiguracionBD.usarEntorno(entorno);
        } catch (Entorno.ErrorEntorno e) {
            LOG.severe(() -> "No se puede iniciar EurekaBank. " + e.getMessage());
            throw e;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        JpaUtil.close();
        ConfiguracionBD.reiniciar();
    }
}
