package monopoly;

import partida.Jugador;

import java.util.ArrayList;

public class CartaCarcel extends Carta{
    private float cantidad;

    public CartaCarcel(int ID, String nombre, String descripcion, String tipo) {
        super(ID, nombre, descripcion, tipo);
    }

    public void ejecutar(Jugador jugador, ArrayList<Jugador> jugadores, Tablero tablero) {
        System.out.println("Accion: " + getDescripcion());
        jugador.encarcelar(tablero.getPosiciones());
        jugador.setpuede_volver_tirar(false);
        jugador.setTiradasCarcel(0);
    }
}