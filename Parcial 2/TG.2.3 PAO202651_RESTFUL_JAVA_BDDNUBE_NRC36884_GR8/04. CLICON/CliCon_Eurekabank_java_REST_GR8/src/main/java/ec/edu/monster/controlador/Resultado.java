package ec.edu.monster.controlador;

/** Lo que un controlador informa a quien lo invoca; el controlador no decide cuál es la pantalla siguiente. */
public enum Resultado {
    SESION_INICIADA,
    SESION_NO_INICIADA,
    SESION_CERRADA,
    SESION_INVALIDA,
    OPERACION_TERMINADA,
    SALIR
}
