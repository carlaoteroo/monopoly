package partida;

import monopoly.*;

import java.util.ArrayList;
import java.util.Random;


public class Avatar {
    //Atributos
    private String id; //Identificador: una letra generada aleatoriamente.
    private String tipo; //Sombrero, Esfinge, Pelota, Coche
    private Jugador jugador; //Un jugador al que pertenece ese avatar.
    private CasillaAntiguaBORRAR lugar; //Los avatares se sitúan en casillas del tablero.
    public static final String[] tipos_validos = {"sombrero", "esfinge", "pelota", "coche"};

    //Constructor vacío
    public Avatar() {
    }

    /*Constructor principal. Requiere éstos parámetros:
    * Tipo del avatar, jugador al que pertenece, lugar en el que estará ubicado, y un arraylist con los
    * avatares creados (usado para crear un ID distinto del de los demás avatares).
     */
    public Avatar(String tipo, Jugador jugador, CasillaAntiguaBORRAR lugar, ArrayList<Avatar> avCreados) {

        generarId(avCreados);
        this.tipo = tipo;
        this.jugador = jugador;
        this.lugar = lugar;
    }

    public String getId() {
        return id;
    }

    public void setLugar(CasillaAntiguaBORRAR l){
        this.lugar = l;
    }

    @Override
    public String toString() {
        return "Id: " + this.id + ", Tipo: " + this.tipo + ", Jugador: " + this.jugador.getNombre();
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
    public void moverAvatar(ArrayList<ArrayList<CasillaAntiguaBORRAR>> casillas, int valorTirada) {
        if (this.jugador.getEnCarcel()) {
            System.out.println(this.jugador.getNombre() + " está en la cárcel y no se mueve.");
            return;
        }

        int posicion_actual = this.lugar.getPosicion();
        int nueva_posicion = Valor.MOD(this.lugar.getPosicion() + valorTirada, 40);

        if (nueva_posicion < posicion_actual && !jugador.getNo_cobrar_proxima_salida()) {
            this.jugador.sumarFortuna(Valor.SUMA_VUELTA);
            this.jugador.modificarEstadistica(Valor.pasarPorCasillaDeSalida, Valor.SUMA_VUELTA); //esto ten q ser diñeiro non veces
            System.out.println(this.jugador.getNombre() + " ha pasado por la salida. Cobra " + Valor.SUMA_VUELTA + "€");
        }
        jugador.setNo_cobrar_proxima_salida(false); //para solo NO-COBRE 1 vez

        int lado = nueva_posicion / 10;
        int posicion_en_lado = nueva_posicion % 10;

        this.lugar.eliminarAvatar(this);
        this.lugar = casillas.get(lado).get(posicion_en_lado);
        this.lugar.anhadirAvatar(this);
        this.lugar.incrementarVisitas();
        this.jugador.setCasilla(this.lugar);

        System.out.println("Se ha movido al avatar " + this.id + " del jugador " + this.jugador.getNombre() + " a " + this.lugar.getNombre());
    }

    /*Método que permite generar un ID para un avatar. Sólo lo usamos en esta clase (por ello es privado).
    * El ID generado será una letra mayúscula. Parámetros:
    * - Un arraylist de los avatares ya creados, con el objetivo de evitar que se generen dos ID iguales.
     */
    private void generarId(ArrayList<Avatar> avCreados) {
        String letras = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Random r = new Random();
        String valor = "a";
        boolean valido = false;
        while (!valido){
            valor = String.valueOf(letras.charAt(r.nextInt(letras.length())));
            valido = true;
            for(Avatar av: avCreados){
                if (av.id.equals(valor)) {
                    valido = false;
                    break;
                }
            }
        }
        this.id = valor;
    }
}
