package monopoly;

import partida.Jugador;
import partida.Avatar;

public class CartaMover extends Carta {

    private Casilla destino;
    private boolean cobraSalida;

    public CartaMover(int ID, String nombre, String descripcion, String tipo, float a_cobrar, Casilla a_ir, boolean pasar_por_inicio) {
        super(ID, nombre, descripcion, tipo);
        this.destino = destino;
        this.cobraSalida = cobraSalida;
    }

    public void ejecutar(Jugador jugador, Tablero tablero) {
        System.out.println("Accion: " + getDescripcion());
        int tirada = (destino.getPosicion() - jugador.getCasilla().getPosicion()) % 41 + 1;
        jugador.getAvatar().moverAvatar(tablero.getPosiciones(), tirada);
    }
}