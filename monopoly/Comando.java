package monopoly;

public interface Comando {
    //Comandos de jugador
    void crearJugador(String[] palabras);
    void lanzarDados(String comando);
    void acabarTurno();
    void salirCarcel(String[] palabras);

    //Comandos de propiedades
    void comprar(String[] palabras);
    void edificar(String[] palabras);
    void hipotecar(String[] palabras);
    void deshipotecar(String[] palabras);
    void vender(String[] palabras);

    //Comandos de información
    void listar(String[] palabras);
    void listarJugadores();
    void listarVenta();
    void listarEdificios(String[] palabras);
    void listarAvatares();

    //Comandos de descripción
    void describir(String[] partes);
    void descJugador(String[] partes);
    void descCasilla(String nombre);
    void descAvatar(String id);

    //Comandos de estadísticas
    void estadisticas(String[] palabras);
    void estadisticasPartida();
    void estadisticasJugador(String[] partes);

    //Comandos del tablero
    void verTablero();
    void imprimirJugadorActual();

    //Comando de ayuda
    void ayuda();

    //Comando de archivo
    void leerComandosArchivo();
}
