package monopoly;

import partida.*;

import java.util.ArrayList;


public class Casilla {
    //Atributos:
    private String nombre; //Nombre de la casilla
    private String tipo; //Tipo de casilla (Solar, Especial, Transporte, Servicios, Comunidad, Suerte y Impuesto).
    private float valor; //Valor de esa casilla (en la mayoría será valor de compra, en la casilla parking se usará como el bote).
    private int posicion; //Posición que ocupa la casilla en el tablero (entero entre 1 y 40).
    private Jugador duenho; //Dueño de la casilla (por defecto sería la banca).
    private Grupo grupo; //Grupo al que pertenece la casilla (si es solar).
    private float impuesto; //Cantidad a pagar por caer en la casilla: el alquiler en solares/servicios/transportes o impuestos.
    private float hipoteca; //Valor otorgado por hipotecar una casilla


    private ArrayList<Avatar> avatares; //Avatares que están situados en la casilla.

    public static final String[] niveles = {"Propiedad", "Casa", "Hotel", "Piscina", "Pista de deporte"};
    private float[] precios_compra;         //longitud 5 para los precios de compra, casa, hotel, piscina, pista de deporte
    private float[] precios_alquiler;       //longitud 5 para los precios de compra, casa, hotel, piscina, pista de deporte
    private int nivel;                      // para saber si es casa, hotel....

    //Constructores:
    public Casilla() {
    }//Parámetros vacíos

    /*Constructor para casillas tipo Solar, Servicios o Transporte:
    * Parámetros: nombre casilla, tipo (debe ser solar, serv. o transporte), posición en el tablero, valor y dueño.
     */
    public Casilla(String nombre, String tipo, int posicion, float valor, Jugador duenho) {
        if(!(tipo.equals("solar") || tipo.equals("servicio") || tipo.equals("transporte"))) {
            System.out.println("❗❗Tipo incorrecto introducido en la casilla " + nombre);
            return;
        }
        this.avatares = new  ArrayList<>();
        this.nombre = nombre;
        this.tipo = tipo;
        this.posicion = posicion;
        this.valor = valor;
        this.duenho = duenho;
        this.hipoteca = valor / 2;  // esto es cierto para TODOS menos solar11 (por algun motivo)
        this.precios_compra = Valor.PRECIOS_COMPRA[(posicion - 1) / 10]; // el -1 es para que la casilla 40 no acceda a una posicion que no existe, en vez de esto se podria hacer que la posicion de las casillas empezase en 0 en vez de 1
        //this.grupo = posicion / 4;

    }

    /*Constructor utilizado para inicializar las casillas de tipo IMPUESTOS.
    * Parámetros: nombre, posición en el tablero, impuesto establecido y dueño.
     */
    public Casilla(String nombre, int posicion, float impuesto, Jugador duenho) {
        this.tipo = "impuesto";
        this.nombre = nombre;
        this.posicion = posicion;
        this.impuesto = impuesto;
        this.duenho = duenho;
    }

    /*Constructor utilizado para crear las otras casillas (Suerte, Caja de comunidad y Especiales):
    * Parámetros: nombre, tipo de la casilla (será uno de los que queda), posición en el tablero y dueño.
     */
    public Casilla(String nombre, String tipo, int posicion, Jugador duenho) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.posicion = posicion;
        this.duenho = duenho;
    }

    // borrei todos os setters e getters que non se usan para que non ocupen. cando se necesiten fagoos

    public float getValor() {
        return valor;
    }

    public String getTipo() {
        return tipo;
    }

    public Grupo getGrupo() {
        return grupo;
    }

    public int getPosicion() {
        return posicion;
    }

    public void setGrupo(Grupo grupo) {
        this.grupo = grupo;
    }

    public Jugador getDuenho() {
        return duenho;
    }

    public void setHipoteca(float hipoteca) {
        this.hipoteca = hipoteca;
    }

    public ArrayList<Avatar> getAvatares() {
        return avatares;
    }

    public void anhadirPreciosAlquiler(float alquiler, float casa, float hotel, float piscina, float pista){
        if(!this.tipo.equals("solar")) {
            System.out.println("❗❗Funcion anhadirPreciosAlquiler usada en una casilla que no es un solar, " + this.nombre);
            return;
        }
        this.precios_alquiler = new float[]{alquiler, casa, hotel, piscina, pista};
    }


    // para imprimir los precios de alquiler y compra
    public String obtenerPreciosComoString(){
        return "Valor: " + this.valor + ",\n Alquiler: " + this.precios_alquiler[0] + ",\n" +
        "Precio casa: " +  this.precios_compra[0] + ",\nPrecio hotel" +  this.precios_alquiler[1] + ",\nPrecio piscina: " + this.precios_compra[2] + ",\nPrecio pista de deportes: " + this.precios_compra[3] + ",\n" +
        "Alquiler casa: " +  this.precios_alquiler[1] + ",\nAlquiler hotel" +  this.precios_alquiler[2] + ",\nAlquiler piscina: " + this.precios_compra[3] + ",\nAlquiler pista de deportes: " + this.precios_compra[4] + "\n";
    }

    //para añadir los precios de compra, casa, hotel, ...
    public void anhadirValoresCompra(float compra, float casa, float hotel, float piscina, float pista_de_deporte){
        this.precios_compra[0] = compra;
        this.precios_compra[1] = casa;
        this.precios_compra[2] = hotel;
        this.precios_compra[3] = piscina;
        this.precios_compra[4] = pista_de_deporte;
    }

    public void anhadirValoresAlquiler(float compra, float casa, float hotel, float piscina, float pista_de_deporte){
        this.precios_alquiler[0] = compra;
        this.precios_alquiler[1] = casa;
        this.precios_alquiler[2] = hotel;
        this.precios_alquiler[3] = piscina;
        this.precios_alquiler[4] = pista_de_deporte;
    }

    public String getNombre() {
        return nombre;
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
        }else{
            //Si la lista existe, eliminamos el avatar
            this.avatares.remove(av);
        }
    }

    /*Método para evaluar qué hacer en una casilla concreta. Parámetros:
    * - Jugador cuyo avatar está en esa casilla.
    * - La banca (para ciertas comprobaciones).
    * - El valor de la tirada: para determinar impuesto a pagar en casillas de servicios.
    * Valor devuelto: true en caso de ser solvente (es decir, de cumplir las deudas), y false
    * en caso de no cumplirlas.*/
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        return false;//CAMBIAR !!!!!!!
    }

    /*Método usado para comprar una casilla determinada. Parámetros:
    * - Jugador que solicita la compra de la casilla.
    * - Banca del monopoly (es el dueño de las casillas no compradas aún).*/
    public void comprarCasilla(Jugador solicitante, Jugador banca) {
        return; //cambiar!!!!
    }

    /*Método para añadir valor a una casilla. Utilidad:
    * - Sumar valor a la casilla de parking.
    * - Sumar valor a las casillas de solar al no comprarlas tras cuatro vueltas de todos los jugadores.
    * Este método toma como argumento la cantidad a añadir del valor de la casilla.*/
    public void sumarValor(float suma) {
        return; //cambiar !!!!
    }


    /*Método para mostrar información sobre una casilla.
    * Devuelve una cadena con información específica de cada tipo de casilla.*/
    public String infoCasilla() {
        // casillas suerte, irCarcel, caja comunidad no se describen

        String infoCasilla = "{\nTipo: " + this.tipo + ",\n Posicion: " + this.posicion + ",\n";
        switch (this.tipo){
            case "solar":
                infoCasilla += ",\n Duenho: " + this.duenho + "\ngrupo: " + this.getGrupo().getColorGrupo() + this.obtenerPreciosComoString() ;
                break;
            case "especial":                //carcel, parking, salida, irCarcel
                switch (this.nombre){
                case "carcel":
                    break;
                case "parking":
                    break;
                case "salida":
                    break;
                    default:
                        break;
                }
                break;
            case "transporte":
                StringBuilder jugadores = new StringBuilder();
                for(Avatar av: this.avatares){
                    jugadores.append(av.obtenerJugador().getNombre()).append(", ");
                }
                infoCasilla += ",\nbote: " + this.valor + ",\njugadores: " + jugadores + "\n";
                break;
            case "servicio":
                // AUN NO ❗❗❗❗❗❗❗❗❗❗❗❗❗❗❗❗❗
                break;
            case "comunidad":
                // NO SE DESCRIBE NADA
                break;
            case "suerte":
                // NO SE DESCRIBE NADA
                break;
            case "impuesto":
                infoCasilla += "a pagar: " + this.impuesto + "\n";
                break;
        }
        infoCasilla += "}";
        //(Solar, Especial, Transporte, Servicios, Comunidad, Suerte y Impuesto)
        return infoCasilla;

    }

    /* Método para mostrar información de una casilla en venta.
     * Valor devuelto: texto con esa información.
     */
    public String casEnVenta() {

            StringBuilder sb = new StringBuilder();
            sb.append("{\n").append("nombre: ").append(this.getNombre()).append("tipo: ").append(this.tipo).append(", ");
            if (tipo.equalsIgnoreCase("solar") && this.getGrupo() != null) {
                sb.append("\ngrupo: ").append(this.getGrupo().getColorGrupo()).append(",");
            }
            // Mostramos el valor
            sb.append("\nvalor: ").append(this.getValor()).append("\n}");
            return sb.toString();
    }

}
