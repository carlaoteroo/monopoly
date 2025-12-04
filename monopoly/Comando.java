package monopoly;

import partida.Jugador;

public interface Comando {
    //Comandos de jugador
    void crearJugador(String[] palabras);
    void lanzarDados(String comando);
    void acabarTurno();
    void salirCarcel(String[] palabras);

    //Comandos de propiedades
    void comprar(String[] palabras);
    void edificar(String tipoEdificio);
    void hipotecar(String propiedad);
    void deshipotecar(String propiedad);
    void vender(String edificio, String propiedad, int cantidad);

    //Comandos de información
    void listar(String[] palabras);
    void listarJugadores();
    void listarVenta();
    void listarEdificios(String[] palabras);
    void listarAvatares();

    //Comandos de descripción
    void describirJugador(String nombre);
    void describirCasilla(String nombre);
    void describirAvatar(String id);

    //Comandos de estadísticas
    void estadisticas();
    void estadisticasJugador(String[] partes);

    //Comandos del tablero
    void verTablero();
    void imprimirJugadorActual();

    //Comando de ayuda
    void ayuda();

    //Comando de archivo
    void leerComandosArchivo();
}
