package monopoly;

public interface Comando {
    //Comandos de jugador
    void crearJugador(String nombre, String avatar);
    void lanzarDados(String comando);
    void acabarTurno();
    void salirCarcel();

    //Comandos de propiedades
    void comprar(String nombreCasilla);
    void edificar(String tipoEdificio);
    void hipotecar(String propiedad);
    void deshipotecar(String propiedad);
    void vender(String edificio, String propiedad, int cantidad);

    //Comandos de información
    void listarJugadores();
    void listarEnVenta();
    void listarEdificios();
    void listarEdificiosGrupo(String colorGrupo);
    void listarAvatares();

    //Comandos de descripción
    void describirJugador(String nombre);
    void describirCasilla(String nombre);
    void describirAvatar(String id);

    //Comandos de estadísticas
    void estadisticas();
    void estadisticasJugador(String nombre);

    //Comandos del tablero
    void verTablero();
    void jugadorActual();

    //Comando de ayuda
    void ayuda();

    //Comando de archivo
    void leerComandosArchivo();
}
