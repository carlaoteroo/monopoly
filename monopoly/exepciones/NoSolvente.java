package monopoly.exepciones;

import partida.Jugador;

import java.util.ArrayList;

public class NoSolvente extends ErrorJugador {
    private ArrayList<Jugador.PagoPendiente> pagosPendientes;

    public NoSolvente(String message) {
        super(message);
        pagosPendientes = new ArrayList<>();

    }

    public void anhadirPago(Jugador.PagoPendiente P){
        pagosPendientes.add(P);
    }

    public ArrayList<Jugador.PagoPendiente> getPagosPendientes() {return pagosPendientes;}

    public void solucionar(Jugador j){
        for(Jugador.PagoPendiente p : pagosPendientes){
            j.anhadirPagoPendiente(p);
        }
    }

}
