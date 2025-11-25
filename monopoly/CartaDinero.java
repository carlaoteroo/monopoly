package monopoly;

import partida.Jugador;

import java.util.ArrayList;

public class CartaDinero extends Carta{ //Extends para que herede de la clase Carta
    private float cantidad;

    public CartaDinero(int ID, String nombre, String descripcion, String tipo, float cantidad) {
        super(ID, nombre, descripcion, tipo);
        this.cantidad = cantidad;
    }

    public void ejecutar(Jugador jugador, ArrayList<Jugador> jugadores, Tablero tablero) {
        System.out.println("Acción: " + getDescripcion()); //Muestra la descripción de la carta
        jugador.sumarFortuna(cantidad);
        if(cantidad > 0)
            jugador.modificarEstadistica(Valor.premiosInversionesOBote, cantidad);
        else
            jugador.modificarEstadistica(Valor.pagoTasasEImpuestos, -cantidad);
    }
}
