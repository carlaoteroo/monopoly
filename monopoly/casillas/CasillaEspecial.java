package monopoly.casillas;

import monopoly.Juego;
import partida.*;

public class CasillaEspecial extends Casilla {

    public CasillaEspecial(String nombre, int posicion, Jugador duenho) {super(nombre, posicion, duenho);}

    private String imprimirJugadoresEnCarcel() {
        if (this.getAvatares() == null || this.getAvatares().isEmpty()) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder();
        String separador = "";

        for (Avatar avatar : this.getAvatares()) {
            Jugador jugador = avatar.obtenerJugador();
            if (jugador.getEnCarcel()) {
                sb.append(separador)
                        .append("[")
                        .append(jugador.getNombre())
                        .append(",")
                        .append(jugador.getTiradasCarcel())
                        .append("]");
                separador = " ";
            }
        }
        return sb.toString();
    }

    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        //Lógica para casillas especiales (cárcel, ir a la cárcel, salida)
        String nombreCasilla = this.getNombre().toLowerCase();

        switch(nombreCasilla) {
            case "cárcel":
            case "carcel":
                Juego.consola.imprimir(actual.getNombre() + " está de visita en la cárcel");
                break;
            case "ircarcel":
            case "ir a la cárcel":
                Juego.consola.imprimir(actual.getNombre() + " debe ir a la cárcel");
                break;
            case "salida":
                Juego.consola.imprimir(actual.getNombre() + " está en la salida");
                break;
        }
        return true; //Las casillas especiales no causan bancarrota
    }

    @Override
    public String infoCasilla() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n")
                .append("tipo: especial,\n")
                .append("nombre: ").append(getNombre()).append(",\n")
                .append("posicion: ").append(getPosicion()).append(",\n");

        if (getNombre().equalsIgnoreCase("carcel") || getNombre().equalsIgnoreCase("cárcel")) {
            sb.append("jugadores: ").append(imprimirJugadoresEnCarcel()).append("\n");
        }

        sb.append("}");
        return sb.toString();
    }
}
