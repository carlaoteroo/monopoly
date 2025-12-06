package monopoly;

import monopoly.casillas.Casilla;
import partida.Jugador;

public class Trato {
    private Jugador jugadorPropone;
    private Jugador jugadorRecibe;
    private Casilla propiedadOfrecida;
    private Casilla propiedadRecibida;
    private Float dineroRecibe;

    public Trato (Jugador jugadorPropone, Jugador jugadorRecibe, Casilla propiedadOfrecida, Casilla propiedadRecibida, Float dineroRecibe) {
        this.jugadorPropone = jugadorPropone;
        this.jugadorRecibe = jugadorRecibe;
        this.propiedadOfrecida = propiedadOfrecida;
        this.propiedadRecibida = propiedadRecibida;
        this.dineroRecibe = dineroRecibe;
    }

    public Jugador getJugadorPropone() {return  jugadorPropone;}
    public Jugador getJugadorRecibe() {return  jugadorRecibe;}
    public Casilla getPropiedadOfrecida() { return propiedadOfrecida;}
    public Casilla getPropiedadRecibida() { return propiedadRecibida;}
    public float getDineroRecibe() { return dineroRecibe;}

    public String mostrarTrato() {
        StringBuilder sb = new StringBuilder();
        sb.append(jugadorRecibe.getNombre()).append(", ¿te doy ").append(propiedadOfrecida.getNombre()).append(" y ");

        if (propiedadRecibida != null && dineroRecibe != null) {
            sb.append("tú me das ").append(propiedadRecibida.getNombre()).append(" y ").append(dineroRecibe).append("€?");
        } else if (propiedadRecibida != null) {
            sb.append("tú me das ").append(propiedadRecibida.getNombre()).append("?");
        } else if (dineroRecibe != null) {
            sb.append("me das ").append(dineroRecibe).append("€?");
        }

        return sb.toString();
    }
}
