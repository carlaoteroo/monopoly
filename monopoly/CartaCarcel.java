package monopoly;

import partida.Jugador;

public class CartaCarcel extends Carta{
    private float cantidad;

    public CartaCarcel(String nombre, String descripcion, String tipo, float cantidad) {
        super(nombre, descripcion, tipo);
    }

    public void ejecutar(Jugador jugador, Tablero tablero) {
        System.out.println("Accion: " + getDescripcion());
        jugador.encarcelar(tablero.getPosiciones());
    }
}