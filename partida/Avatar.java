package partida;

import monopoly.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;


public class Avatar {
    //Atributos
    private String id; //Identificador: una letra generada aleatoriamente.
    private String tipo; //Sombrero, Esfinge, Pelota, Coche
    private Jugador jugador; //Un jugador al que pertenece ese avatar.
    private Casilla lugar; //Los avatares se sitúan en casillas del tablero.
    public static final String[] tipos_validos = {"sombrero", "esfinge", "pelota", "coche"};

    //Constructor vacío
    public Avatar() {


    }


    /*Constructor principal. Requiere éstos parámetros:
    * Tipo del avatar, jugador al que pertenece, lugar en el que estará ubicado, y un arraylist con los
    * avatares creados (usado para crear un ID distinto del de los demás avatares).
     */
    public Avatar(String tipo, Jugador jugador, Casilla lugar, ArrayList<Avatar> avCreados) {

        this.id = obtenerCaracterAleatorio(avCreados);
        this.tipo = tipo;
        this.jugador = jugador;
        this.lugar = lugar;

    }

    // se obtiene un caracter aleatorio distinto de todas las IDs de los avatares ya creados
    private String obtenerCaracterAleatorio(ArrayList<Avatar> avatares_creados){
        String letras = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Random r = new Random();
        String valor = "a";
        boolean valido = false;
        while (!valido){
            valor = String.valueOf(letras.charAt(r.nextInt(letras.length())));
            valido = true;
            for(Avatar av: avatares_creados){
                if (av.id.equals(valor)){
                    valido = false;
                }
            }
        }
        return valor;

    }

    public String getId() {
        return id;
    }


    @Override
    public String toString() {
        return "Id: " + this.id + ", Tipo: " + this.tipo;
    }

    public Jugador obtenerJugador(){
        return this.jugador;
    }

    //A continuación, tenemos otros métodos útiles para el desarrollo del juego.
    /*Método que permite mover a un avatar a una casilla concreta. Parámetros:
    * - Un array con las casillas del tablero. Se trata de un arrayList de arrayList de casillas (uno por lado).
    * - Un entero que indica el numero de casillas a moverse (será el valor sacado en la tirada de los dados).
    * EN ESTA VERSIÓN SUPONEMOS QUE valorTirada siemrpe es positivo.
     */
    public void moverAvatar(ArrayList<ArrayList<Casilla>> casillas, int valorTirada) {
    }

    /*Método que permite generar un ID para un avatar. Sólo lo usamos en esta clase (por ello es privado).
    * El ID generado será una letra mayúscula. Parámetros:
    * - Un arraylist de los avatares ya creados, con el objetivo de evitar que se generen dos ID iguales.
     */
    private void generarId(ArrayList<Avatar> avCreados) {
    }
}
