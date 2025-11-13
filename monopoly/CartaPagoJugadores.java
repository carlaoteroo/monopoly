package monopoly;

import partida.Jugador;
import partida.Avatar;

import java.util.ArrayList;
import java.util.List;

public class CartaPagoJugadores extends Carta{
    private float cantidad; //cantidad que el jugador paga a cada jugador

    public CartaPagoJugadores(int ID, String nombre, String descripcion, String tipo, float cantidad){
        super(ID, nombre, descripcion, tipo);
        this.cantidad = cantidad;
    }

    public boolean ejecutar(Jugador jugador, ArrayList<Jugador> jugadores,Tablero tablero){
        System.out.println("Accion: " + getDescripcion());
        float totalAPagar = cantidad * (jugadores.size() - 1);

        if (jugador.getFortuna() < totalAPagar){
            System.out.println(jugador.getNombre() + "no tiene suficiente dinero.");
            ////////AÑADIR LO DE HIPOTECAAAAAAAAAAAARRRRR///////
        }

        jugador.sumarFortuna(-totalAPagar,);
        for (Jugador j : jugadores){
            if (!j.equals(jugador)){
                j.sumarFortuna(cantidad, Valor.premiosInversionesOBote);
            }
        }
    }
}