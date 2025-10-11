package partida;

import java.util.ArrayList;

import monopoly.*;


public class Jugador {

    //Atributos:
    private String nombre; //Nombre del jugador
    private Avatar avatar; //Avatar que tiene en la partida.
    private float fortuna; //Dinero que posee.
    private float gastos; //Gastos realizados a lo largo del juego.
    private boolean enCarcel; //Será true si el jugador está en la carcel
    private int tiradasCarcel; //Cuando está en la carcel, contará las tiradas sin éxito que ha hecho allí para intentar salir (se usa para limitar el numero de intentos).
    private int vueltas; //Cuenta las vueltas dadas al tablero.
    private ArrayList<Casilla> propiedades; //Propiedades que posee el jugador.
    private Casilla casilla;

    //Constructor vacío. Se usará para crear la banca.
    public Jugador() {

    }

    /*Constructor principal. Requiere parámetros:
    * Nombre del jugador, tipo del avatar que tendrá, casilla en la que empezará y ArrayList de
    * avatares creados (usado para dos propósitos: evitar que dos jugadores tengan el mismo nombre y
    * que dos avatares tengan mismo ID). Desde este constructor también se crea el avatar.
     */
    public Jugador(String nombre, String tipoAvatar, Casilla inicio, ArrayList<Avatar> avCreados) {

        for(Avatar av: avCreados ){
            if(av.obtenerJugador().nombre.equalsIgnoreCase(nombre)) {
                // nombre no valido, no continuando con el constructor
                this.nombre = "INVALIDO";
                return;
            }
        }

        this.nombre = nombre;
        this.avatar = new Avatar(tipoAvatar, this, inicio, avCreados);
        this.fortuna = Valor.FORTUNA_INICIAL;
        this.enCarcel = false;
        this.casilla = inicio;
        this.propiedades = new ArrayList<>();
    }

    public String getNombre(){
    return this.nombre;
    }

    public  Casilla getCasilla(){
        return this.casilla;
    }

    public float getFortuna(){
        return this.fortuna;
    }

    public float getGastos(){
        return this.gastos;
    }

    public Avatar getAvatar(){
        return this.avatar;
    }

    public boolean getEnCarcel(){
        return this.enCarcel;
    }

    public int getTiradasCarcel(){
        return this.tiradasCarcel;
    }

    public int getVueltas(){
        return this.vueltas;
    }

    public ArrayList<Casilla> getPropiedades(){
        return this.propiedades;
    }

    public void setTiradasCarcel(int tiradasCarcel) {
        this.tiradasCarcel = tiradasCarcel;
    }

    public void setEnCarcel(boolean enCarcel) {
        this.enCarcel = enCarcel;
    }

    public void setAvatar(Avatar avatar) {
        this.avatar = avatar;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setGastos(float gastos) {
        this.gastos = gastos;
    }

    public void setVueltas(int vueltas) {
        this.vueltas = vueltas;
    }

    public void setPropiedades(ArrayList<Casilla> propiedades) {
        this.propiedades = propiedades;
    }

    public void setCasilla(Casilla casilla) {
        this.casilla = casilla;
    }

    //Otros métodos:
    //Método para añadir una propiedad al jugador. Como parámetro, la casilla a añadir.
    public void anhadirPropiedad(Casilla casilla) {
    }

    //Método para eliminar una propiedad del arraylist de propiedades de jugador.
    public void eliminarPropiedad(Casilla casilla) {
    }

    //Método para añadir fortuna a un jugador
    //Como parámetro se pide el valor a añadir. Si hay que restar fortuna, se pasaría un valor negativo.
    public void sumarFortuna(float valor) {
    }

    //Método para sumar gastos a un jugador.
    //Parámetro: valor a añadir a los gastos del jugador (será el precio de un solar, impuestos pagados...).
    public void sumarGastos(float valor) {
    }

    /*Método para establecer al jugador en la cárcel. 
    * Se requiere disponer de las casillas del tablero para ello (por eso se pasan como parámetro).*/
    public void encarcelar(ArrayList<ArrayList<Casilla>> pos) {
    }

    public void setFortuna(float f){
        this.fortuna = f;
    }

    @Override
    public String toString() {

        return "nombre: " + this.nombre +
        "\navatar: " + this.avatar.toString()+
        "\nfortuna: " + this.fortuna+
        "\npropiedades: " + this.propiedades.toString() +
        "\n hipotecas: " +
        "\nedificios: " + "\n";
    }
}
/*    private String nombre; //Nombre del jugador
    private Avatar avatar; //Avatar que tiene en la partida.
    private float fortuna; //Dinero que posee.
    private float gastos; //Gastos realizados a lo largo del juego.
    private boolean enCarcel; //Será true si el jugador está en la carcel
    private int tiradasCarcel; //Cuando está en la carcel, contará las tiradas sin éxito que ha hecho allí para intentar salir (se usa para limitar el numero de intentos).
    private int vueltas; //Cuenta las vueltas dadas al tablero.
    private ArrayList<Casilla> propiedades; //Propiedades que posee el jugador.
*/
