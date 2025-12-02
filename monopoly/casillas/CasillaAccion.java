package monopoly.casillas;

import partida.Jugador;

public abstract class CasillaAccion extends Casilla {

    public CasillaAccion(String nombre, int posicion) {
        super(nombre, posicion, null); // Las casillas de acción no tienen dueño
    }

    //Método abstracto es para ejecutar la acción específica
    public abstract void ejecutarAccion(Jugador jugador, Jugador banca);


    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        return false;
    }

    @Override
    public String infoCasilla() {
        return "";
    }
}
