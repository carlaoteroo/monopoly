package monopoly;

import partida.Jugador;

import java.util.ArrayList;

public class CartaDinero extends Carta{
    private float cantidad;

    public CartaDinero(int ID, String nombre, String descripcion, String tipo, float cantidad) {
        super(ID, nombre, descripcion, tipo);
        this.cantidad = cantidad;
    }

    public void ejecutar(Jugador jugador, ArrayList<Jugador> jugadores, Tablero tablero) {
        System.out.println("Accion: " + getDescripcion());
        jugador.sumarFortuna(cantidad, Valor.premiosInversionesOBote);
    }
}
