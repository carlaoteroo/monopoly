package monopoly.cartas;

import monopoly.Tablero;
import partida.Jugador;
import java.util.ArrayList;

public class CartaCarcelComunidad extends CartaComunidad {
    public CartaCarcelComunidad(int ID, String nombre, String descripcion) {
        super(ID, nombre, descripcion);
    }

    @Override
    public void ejecutar(Jugador jugador, ArrayList<Jugador> jugadores, Tablero tablero) {
        System.out.println("Acción: " + getDescripcion());
        jugador.encarcelar(tablero.getPosiciones());
        jugador.setpuede_volver_tirar(false);
        jugador.setTiradasCarcel(0);
    }
}
