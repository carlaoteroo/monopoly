package monopoly.cartas;

import monopoly.Tablero;
import monopoly.Valor;
import partida.Jugador;

import java.util.ArrayList;

public class CartaDineroComunidad extends CartaComunidad{
    private final float cantidad;

    public CartaDineroComunidad(int ID, String nombre, String descripcion, float cantidad) {
        super(ID, nombre, descripcion);
        this.cantidad = cantidad;
    }

    public void ejecutar(Jugador jugador, ArrayList<Jugador> jugadores, Tablero tablero) {
        jugador.sumarFortuna(cantidad);
        if(cantidad > 0)
            jugador.modificarEstadistica(Valor.premiosInversionesOBote, cantidad);
        else
            jugador.modificarEstadistica(Valor.pagoTasasEImpuestos, -cantidad);
    }
}
