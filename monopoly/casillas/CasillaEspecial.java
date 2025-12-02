package monopoly.casillas;

import partida.*;

public class CasillaEspecial extends Casilla {

    public CasillaEspecial(String nombre, int posicion, Jugador duenho) {
        super(nombre, posicion, duenho);
    }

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

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        return false;
    }

    @Override
    public String infoCasilla() {
        return "";
    }
}
