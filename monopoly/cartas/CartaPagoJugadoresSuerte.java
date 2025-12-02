package monopoly.cartas;

import monopoly.Tablero;
import monopoly.Valor;
import partida.Jugador;

import java.util.ArrayList;

public class CartaPagoJugadoresSuerte extends CartaSuerte{
    private float cantidad; //Cantidad que el jugador paga a cada jugador

    public CartaPagoJugadoresSuerte(int ID, String nombre, String descripcion, float cantidad){
        super(ID, nombre, descripcion);
        this.cantidad = cantidad;
    }

    public void ejecutar(Jugador jugador, ArrayList<Jugador> jugadores, Tablero tablero){
        System.out.println("Acción: " + getDescripcion()); //Muestra la descripción de la carta
        float totalAPagar = cantidad * (jugadores.size() - 1);

        if (jugador.getFortuna() < totalAPagar){
            System.out.println(jugador.getNombre() + "no tiene suficiente dinero.");
            for(Jugador j: jugadores){ //Vamos a añadir pagos pendientes para todos los jugadores
                if(j.equals(jugador)) //No contamos al propio jugador
                    continue;
                jugador.anhadirPagoPendiente(new Jugador.PagoPendiente(j, cantidad, Valor.premiosInversionesOBote, Valor.pagoTasasEImpuestos));
            }
            return; //Salimos
        }

        jugador.sumarFortuna(-totalAPagar);
        jugador.modificarEstadistica(Valor.pagoTasasEImpuestos,  totalAPagar);
        for (Jugador j : jugadores){
            if (!j.equals(jugador)){
                j.sumarFortuna(cantidad);
                j.modificarEstadistica(Valor.premiosInversionesOBote, cantidad);
            }
        }
    }
}
