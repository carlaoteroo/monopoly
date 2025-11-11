package monopoly;

public class Carta {
    private int ID;
    private String nombre;
    private String descripcion;
    private String tipo; // CAJA O SUERTE


    private float a_cobrar;  //valores negativos para pagar
    private Casilla a_ir; //si la carta implica moverse
    private boolean pasar_por_inicio; //para saber si es un TP A CIERTA CASILLA o un ANDAR A CIERTA CASILLA

    public Carta (int ID, String nombre, String descripcion, String tipo) {
        this.ID = ID;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipo = tipo;
    }

    public String getNombre() {
        return nombre;
    }
    public String getDescripcion(){
        return descripcion;
    }
    public String getTipo(){
        return tipo;
    }
    public abstract void ejecutar (Jugador jugador, Tablero tablero);
}

