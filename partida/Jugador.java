package partida;

import java.util.ArrayList;
import java.util.Objects;

import monopoly.*;


public class Jugador {

    //Atributos:
    private String nombre; //Nombre del jugador
    private Avatar avatar; //Avatar que tiene en la partida.
    private float fortuna; //Dinero que posee.
    private float gastos; //Gastos realizados a lo largo del juego.
    private boolean enCarcel; //Será true si el jugador está en la carcel
    private int tiradasCarcel; //Cuando está en la carcel, contará las tiradas sin éxito que ha hecho allí para intentar salir (se usa para limitar el número de intentos).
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

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setVueltas(int vueltas) {
        this.vueltas = vueltas;
    }

    public void setCasilla(Casilla casilla) {
        this.casilla = casilla;
    }

    //Otros métodos:
    //Método para añadir una propiedad al jugador. Como parámetro, la casilla a añadir.
    public void anhadirPropiedad(Casilla casilla) {
        if(propiedades == null) {
            return;
        }
        if(!propiedades.contains(casilla))
            this.propiedades.add(casilla);
    }

    //Método para eliminar una propiedad del arraylist de propiedades de jugador.
    public void eliminarPropiedad(Casilla casilla) {
        if(propiedades == null) {
            return;
        }
        if(propiedades.contains(casilla))
            this.propiedades.remove(casilla);
    }

    //Método para añadir fortuna a un jugador
    //Como parámetro se pide el valor a añadir. Si hay que restar fortuna, se pasaría un valor negativo.
    public void sumarFortuna(float valor) {
        this.fortuna += valor;
    }

    //Método para sumar gastos a un jugador.
    //Parámetro: valor a añadir a los gastos del jugador (será el precio de un solar, impuestos pagados...).
    public void sumarGastos(float valor) {
        this.gastos += valor;
    }

    /*Método para establecer al jugador en la cárcel. 
    * Se requiere disponer de las casillas del tablero para ello (por eso se pasan como parámetro).*/
    public void encarcelar(ArrayList<ArrayList<Casilla>> pos) {
        this.casilla.eliminarAvatar(this.avatar);
        Casilla carcel = pos.get(1).get(0); // la carcel es el primer elemento del oeste
        carcel.anhadirAvatar(this.avatar);
        //this.avatar.setLugar() = carcel;
        this.casilla = carcel;
        this.casilla.anhadirAvatar(this.avatar);
        this.avatar.setLugar(carcel);
        this.enCarcel = true;
        this.tiradasCarcel = 0;
        System.out.println(this.nombre + " ha entrado en la carcel.");
    }

    public void setFortuna(float f){
        this.fortuna = f;
    }

    public String informacionBasica(){
        return "{\n" +
                "nombre: " + this.nombre + "\n" +
                "avatar: " + this.avatar.getId() +
                "\n}";
    }

    @Override
    public String toString() {
        return "{\n" +
                "nombre: " + this.nombre + ",\n" +
                "avatar: " + this.avatar.getId() + ",\n" +
                "fortuna: " + this.fortuna + ",\n" +
                "propiedades: " + imprimirPropiedades() + ",\n" +
                "hipotecas: " + imprimirHipotecas() + ",\n" +
                "edificios: " + imprimirEdificios() + "\n" +
                "}";
    }

    private String imprimirPropiedades() {
        if (this.propiedades == null || this.propiedades.isEmpty()) {
            return "[]"; //Si no tiene propiedades devuelve el array vacío
        }

        StringBuilder sb = new StringBuilder("[");
        boolean primero = true;

        for (Casilla casilla : this.propiedades) {
            if (!primero) {
                sb.append(", ");  //Añade coma antes de cada elemento excepto del primero
            }
            sb.append(casilla.getNombre());
            primero = false;  //Después del primer elemento, ya no es el primero
        }

        sb.append("]");
        return sb.toString(); //Se convierte el StringBuilder a String
    }

    private String imprimirHipotecas() {
        return "[]"; //Aún no hay hipotecas
    }

    private String imprimirEdificios() { //REVISARRRRRRRRRRRR
        if (this.propiedades.isEmpty()) {
            return "[]"; //Si no tiene propiedades devuelve el array vacío
        }

        StringBuilder sb = new StringBuilder("[");
        boolean primero = true;

        for (Casilla casilla : this.propiedades) {
            if (casilla.getEdificios() != null && !casilla.getEdificios().isEmpty()) {
                if (!primero) {
                    sb.append(", ");
                }

                if (casilla.getNivel() == 0 && casilla.getNumCasas() > 0) { //Para nivel 0 (casas), mostrar todas las casas con sus IDs
                    sb.append(casilla.getNombre()).append(": ");
                    StringBuilder casasBuilder = new StringBuilder("[");
                    String separador = "";
                    for (Edificio e : casilla.getEdificios()) {
                        if (e.getTipo().equals("casa")) {
                            casasBuilder.append(separador).append(e.toString());
                            separador = ", ";
                        }
                    }
                    casasBuilder.append("]");
                    sb.append(casasBuilder.toString());
                }

                else if (casilla.getNivel() >= 1) { //Para el resto de niveles se muestra el edificio que sea
                    sb.append(casilla.getNombre()).append(": ");
                    for (Edificio e : casilla.getEdificios()) {
                        if ((casilla.getNivel() == 1 && e.getTipo().equals("hotel")) ||
                                (casilla.getNivel() == 2 && e.getTipo().equals("piscina")) ||
                                (casilla.getNivel() == 3 && e.getTipo().equals("pista_deporte"))) {
                            sb.append("[").append(e.toString()).append("]");
                            break;
                        }
                    }
                }
                primero = false;
            }
        }
        sb.append("]");
        return sb.toString();
    }

    public void bancarrota(Jugador duenho){
        System.out.println(this.nombre + " se ha declarado en bancarrota.");

        //Le damos las propiedades al duenho
        for (Casilla propiedad : this.propiedades) {
            propiedad.setDuenho(duenho);
            duenho.anhadirPropiedad(propiedad);
        }
        this.propiedades.clear();

        //Le damos el dinero que le quedaba
        duenho.sumarFortuna(this.fortuna);
        this.fortuna = 0;

        //hay que eliminar al jugador
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Jugador jugador = (Jugador) o;
        return Objects.equals(nombre, jugador.nombre);
    }

}

