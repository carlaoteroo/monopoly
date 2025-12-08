package monopoly;

import monopoly.casillas.Casilla;
import partida.Jugador;

public class Trato {
    private String id;
    private Jugador jugadorPropone;
    private Jugador jugadorRecibe;
    private Casilla propiedadOfrecida;
    private Casilla propiedadRecibida;
    private Float dineroRecibe;
    private Float dineroOfrece;

    private static int contador = 0;

    public Trato (Jugador jugadorPropone, Jugador jugadorRecibe, Casilla propiedadOfrecida, Casilla propiedadRecibida, Float dineroOfrece, Float dineroRecibe) {
        this.id = "trato" + (++contador);
        this.jugadorPropone = jugadorPropone;
        this.jugadorRecibe = jugadorRecibe;
        this.propiedadOfrecida = propiedadOfrecida;
        this.propiedadRecibida = propiedadRecibida;
        this.dineroOfrece = dineroOfrece;
        this.dineroRecibe = dineroRecibe;
    }

    // Constructor para compatibilidad (sin dineroOfrece)
    public Trato(Jugador jugadorPropone, Jugador jugadorRecibe, Casilla propiedadOfrecida, Casilla propiedadRecibida, Float dineroRecibe) {
        this(jugadorPropone, jugadorRecibe, propiedadOfrecida, propiedadRecibida, null, dineroRecibe);
    }

    public Jugador getJugadorPropone() {return  jugadorPropone;}
    public Jugador getJugadorRecibe() {return  jugadorRecibe;}
    public Casilla getPropiedadOfrecida() { return propiedadOfrecida;}
    public Casilla getPropiedadRecibida() { return propiedadRecibida;}
    public Float getDineroRecibe() { return dineroRecibe;}
    public Float getDineroOfrece() { return dineroOfrece; }
    public String getId() { return id; }

    public String mostrarTrato() {
        StringBuilder sb = new StringBuilder();
        sb.append("Trato: ").append(id).append(": ");
        sb.append(jugadorRecibe.getNombre()).append(", ¿te doy ");

        //Lo que ofrece el que propone
        boolean ofrecePropiedad = propiedadOfrecida != null;
        boolean ofreceDinero = dineroOfrece != null; // ¡NUEVO ATRIBUTO NECESARIO!

        if (ofrecePropiedad && ofreceDinero) {
            //Caso: propiedad y dinero por...
            sb.append(propiedadOfrecida.getNombre()).append(" y ").append(dineroOfrece).append("€");
        } else if (ofrecePropiedad) {
            //Caso: solo propiedad
            sb.append(propiedadOfrecida.getNombre());
        } else if (ofreceDinero) {
            //Caso: solo dinero
            sb.append(dineroOfrece).append("€");
        }

        sb.append(" y tú me das ");

        //Lo que recibe el que propone
        boolean recibePropiedad = propiedadRecibida != null;
        boolean recibeDinero = dineroRecibe != null;

        if (recibePropiedad && recibeDinero) {
            // Caso: ...por propiedad y dinero
            sb.append(propiedadRecibida.getNombre()).append(" y ").append(dineroRecibe).append("€");
        } else if (recibePropiedad) {
            // Caso: ...por solo propiedad
            sb.append(propiedadRecibida.getNombre());
        } else if (recibeDinero) {
            // Caso: ...por solo dinero
            sb.append(dineroRecibe).append("€");
        }

        sb.append("?");
        return sb.toString();
    }

    public String imprimirTratos() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n")
                .append("id: ").append(id).append(",\n")
                .append("jugadorPropone: ").append(jugadorPropone.getNombre()).append(",\n")
                .append("trato: cambiar (");

        //Parte izquierda del cambio (lo que se ofrece)
        if (propiedadOfrecida != null && dineroOfrece != null) {
            sb.append(propiedadOfrecida.getNombre()).append(" y ").append(dineroOfrece);
        } else if (propiedadOfrecida != null) {
            sb.append(propiedadOfrecida.getNombre());
        } else if (dineroOfrece != null) {
            sb.append(dineroOfrece);
        }

        sb.append(", ");

        //Parte derecha del cambio (lo que se recibe)
        if (propiedadRecibida != null && dineroRecibe != null) {
            sb.append(propiedadRecibida.getNombre()).append(" y ").append(dineroRecibe);
        } else if (propiedadRecibida != null) {
            sb.append(propiedadRecibida.getNombre());
        } else if (dineroRecibe != null) {
            sb.append(dineroRecibe);
        }

        sb.append(")\n");
        sb.append("}");
        return sb.toString();
    }
}
