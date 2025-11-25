package monopoly;

import partida.*;

public class CasillaEspecial extends CasillaAntiguaBORRAR {

    public CasillaEspecial(String nombre, String tipo, int posicion, Jugador duenho) {
        super(nombre, tipo, posicion, duenho);
    }

    private String imprimirJugadoresEnCarcel() {
        if (this.avatares == null || this.avatares.isEmpty()) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder();
        String separador = "";

        for (Avatar avatar : this.avatares) {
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
}
