package monopoly.cartas;

import monopoly.CasillaAntiguaBORRAR;
import monopoly.Tablero;
import partida.Jugador;

import java.util.ArrayList;

public abstract class Carta { //Es una clase abstracta porque es una clase base para todas las cartas del juego (no se puede instanciar(crear objetos) directamente)
    private int ID;
    private String nombre;
    private String descripcion;
    private String tipo; //CAJA O SUERTE


    private CasillaAntiguaBORRAR a_ir; //Si la carta implica moverse
    private boolean pasar_por_inicio; //Para saber si es un TP A CIERTA CASILLA o un ANDAR A CIERTA CASILLA

    public Carta (int ID, String nombre, String descripcion, String tipo) { //Constructor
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

    public abstract void ejecutar (Jugador jugador, ArrayList<Jugador> jugadores, Tablero tablero); //Método abstracto que deben implementar las subclases

}

