namespace ec.edu.monster.controlador;

/// <summary>Lo que un controlador informa a quien lo invoca; el controlador no decide cuál es la pantalla siguiente.</summary>
public enum Resultado
{
    SesionIniciada,
    SesionNoIniciada,
    SesionCerrada,
    SesionInvalida,
    OperacionTerminada,
    Salir
}
