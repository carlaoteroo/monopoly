package monopoly;

import monopoly.casillas.CasillaAccion;
import partida.Jugador;

public class AccionSuerte extends CasillaAccion {
    //CONSTRUCTOR
    public AccionSuerte(String nombre, int posicion) {
        super(nombre, posicion);
    }

    @Override
    public void ejecutarAccion(Jugador jugador, Jugador banca) {
        //Implementar lógica de carta de suerte
        System.out.println(jugador.getNombre() + " cae en casilla de Suerte");
    }

    @Override
    public String infoCasilla() {
        return "{\n" +
                "tipo: suerte,\n" +
                "nombre: " + getNombre() + ",\n" +
                "posicion: " + getPosicion() + "\n" +
                "}";
    }
}
