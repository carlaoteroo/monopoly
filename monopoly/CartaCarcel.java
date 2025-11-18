package monopoly;

import partida.Jugador;

import java.util.ArrayList;

public class CartaCarcel extends Carta{ //Extends para que herede de la clase Carta
    private float cantidad;

    public CartaCarcel(int ID, String nombre, String descripcion, String tipo) {
        super(ID, nombre, descripcion, tipo);
    }

    public void ejecutar(Jugador jugador, ArrayList<Jugador> jugadores, Tablero tablero) {
        System.out.println("Acción: " + getDescripcion()); //Muestra la descripción de la carta
        jugador.encarcelar(tablero.getPosiciones()); //Manda al jugador a la cárcel
        jugador.setpuede_volver_tirar(false);
        jugador.setTiradasCarcel(0);
    }
}