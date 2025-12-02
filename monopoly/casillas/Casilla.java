package monopoly.casillas;

import partida.Avatar;
import partida.Jugador;

import java.util.ArrayList;

public abstract class Casilla {
    private String nombre; //Nombre de la casilla
    private int posicion; //Posición que ocupa la casilla en el tablero (entero entre 1 y 40).
    private int contadorVisitas = 0; //Número de veces que han caído en esa casilla.
    private Jugador duenho;
    private ArrayList<Avatar> avatares; //Avatares que están situados en la casilla.

    public Casilla(){}

    public Casilla(String nombre, int posicion, Jugador duenho){
        this.nombre = nombre;
        this.posicion = posicion;
        this.duenho = duenho;
        this.avatares = new ArrayList<>();
    }
    public Casilla(String nombre, int posicion) {
        this.nombre = nombre;
        this.posicion = posicion;
        avatares = new ArrayList<>();
    }
    public int getPosicion() {
        return posicion;
    }
    public ArrayList<Avatar> getAvatares() {
        return avatares;
    }
    public String getNombre() {
        return nombre;
    }

    public int getContadorVisitas() {
        return this.contadorVisitas;
    }

    public Jugador getDuenho() {
        return duenho;
    }

    public void setDuenho(Jugador duenho) {
        this.duenho = duenho;
    }

    public void incrementarVisitas() {
        this.contadorVisitas++;
    }

    //Método utilizado para añadir un avatar al array de avatares en casilla.
    public void anhadirAvatar(Avatar av) {
        //Si la lista de avatares no ha sido inicializada, la creamos
        if (this.avatares == null) {
            this.avatares = new ArrayList<>();
            }
        //Añadimos el avatar a la lista si no está ya
        if (!this.avatares.contains(av)) {
            this.avatares.add(av);
        }
    }

    //Método utilizado para eliminar un avatar del array de avatares en casilla.
    public void eliminarAvatar(Avatar av) {
        //Si la lista no se inicializo no hacemos nada
        if (this.avatares == null) {
            return;
        } else {
            //Si la lista existe, eliminamos el avatar
            this.avatares.remove(av);
        }
    }

    private String obtenerJugadoresEnCasilla() {
        if (this.avatares == null || this.avatares.isEmpty()) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder("[");
        String separador = "";  //Se inicializa vacío

        for (Avatar avatar : this.avatares) {
            sb.append(separador).append(avatar.obtenerJugador().getNombre());
            separador = ", ";  //Después del primer nombre se pone coma
        }

        sb.append("]");
        return sb.toString();
    }

    public abstract boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada);

    public abstract String infoCasilla();

}
