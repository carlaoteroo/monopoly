package monopoly;

import partida.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;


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
    private boolean hipotecada;  // para saber si la casilla ha sido hipotecada
    private ArrayList<Edificio> edificios;
    private ArrayList<Avatar> avatares; //Avatares que están situados en la casilla.
    private int contadorVisitas = 0; //Número de veces que han caído en esa casilla.
    private float rentabilidadAcumulada = 0; //Dinero recibido por esa casilla.

    public static final String[] niveles = {"Propiedad", "Casa", "Hotel", "Piscina", "Pista de deporte"};
    private float[] precios_compra;         //longitud 4 para los precios de casa, hotel, piscina, pista de deporte
    private float[] precios_alquiler;       //longitud 5 para los precios de compra, casa, hotel, piscina, pista de deporte
    private int nivel;                      // para saber si es casa, hotel....
    private int numCasas;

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
        this.edificios = new  ArrayList<>();
        this.nombre = nombre;
        this.tipo = tipo;
        this.posicion = posicion;
        this.valor = valor;
        this.duenho = duenho;
        this.hipoteca = valor / 2;  //Esto es cierto para TODOS menos solar11 (por algún motivo)
        this.precios_compra = Valor.PRECIOS_COMPRA[(posicion) / 10];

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

    public void setNivel(int valor){
        this.nivel = valor;
    }

    public int getNivel(){
        return this.nivel;
    }

    public float getValor() {
        return valor;
    }

    public String getTipo() {
        return tipo;
    }

    //Nivel: 0-Casa, 1-Hotel, 2-Piscina, 3-Deporte
    public float obtenerPrecioCompra(int nivel){

        return this.precios_compra[nivel];
    }

    //Nivel: 0-Normal, 1-Casa, 2-Hotel, 3-Piscina, 4-Deporte
    public float obtenerPrecioAlquiler(int nivel){

        return this.precios_alquiler[nivel];
    }

    public int getNumCasas(){
        return this.numCasas;
    }

    public int getPosicion() {
        return posicion;
    }

    public float getImpuesto(){return this.impuesto;}

    public Grupo getGrupo() {return grupo;}

    public boolean getHipotecada(){
        return this.hipotecada;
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

    public void setDuenho(Jugador duenho) { this.duenho = duenho; }

    public ArrayList<Avatar> getAvatares() {
        return avatares;
    }

    public ArrayList<Edificio> getEdificios() {return edificios;}

    public void incrementarVisitas(){
        this.contadorVisitas++;
    }

    public int getContadorVisitas() {
        return this.contadorVisitas;
    }

    public void sumarRentabilidad(float cantidad) {
        this.rentabilidadAcumulada += cantidad;
    }

    public float getRentabilidadAcumulada() {
        return this.rentabilidadAcumulada;
    }

    public void anhadirPreciosAlquiler(float alquiler, float casa, float hotel, float piscina, float pista){
        if(!this.tipo.equals("solar")) {
            System.out.println("❗❗Funcion anhadirPreciosAlquiler usada en una casilla que no es un solar, " + this.nombre);
            return;
        }
        this.precios_alquiler = new float[]{alquiler, casa, hotel, piscina, pista};
    }

    //Para imprimir los precios de alquiler y compra
    public String obtenerPreciosComoString(){
        return "Valor: " + this.valor + ",\nAlquiler: " + this.precios_alquiler[0] + ",\n" +
        "Precio casa: " +  this.precios_compra[0] + ",\nPrecio hotel: " +  this.precios_alquiler[1] + ",\nPrecio piscina: " + this.precios_compra[2] + ",\nPrecio pista de deportes: " + this.precios_compra[3] + ",\n" +
        "Alquiler casa: " +  this.precios_alquiler[1] + ",\nAlquiler hotel: " +  this.precios_alquiler[2] + ",\nAlquiler piscina: " + this.precios_alquiler[3] + ",\nAlquiler pista de deportes: " + this.precios_alquiler[4] + "\n";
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

    public void venderEdificios(String edificio, Jugador j, int cantidad){
        int restantes = cantidad; //Edificios que faltan por vender
        int vendidos = 0; //Edificios vendidos

        if(cantidad > 1 && !edificio.equalsIgnoreCase("casas")){
            System.out.println("Solo puedes vender 1 " + edificio);
            restantes = 1;
        }

        switch (edificio){
            case "casas":
                if(nivel == 0 && numCasas > 0){
                    Iterator<Edificio> iterator = edificios.iterator(); //Iterator para recorrer la lista edificios de forma segura (porque vamos a borrar al iterar)
                    while (iterator.hasNext()) { //Mientras el iterator tenga siguiente (haya más edificios en la lista)
                        Edificio e = iterator.next();
                        if(e.getTipo().equals("casa")){
                            j.sumarFortuna(e.getPrecio_compra());
                            iterator.remove(); //Se borra ese edificio de la lista edificios
                            numCasas--;
                            restantes--;
                            vendidos++;

                            if(restantes == 0){
                                break;
                            }
                            if(numCasas == 0){
                                break;
                            }
                        }
                    }
                    System.out.println("El jugador vende " + vendidos + " casas y obtiene " + vendidos * precios_compra[0] + "$");
                    this.numCasas = 0;
                    return;
                }

                System.out.println("El jugador no tiene casas que vender en " + this.nombre);
                break;
            case "hotel":
                Iterator<Edificio> iterator = edificios.iterator();
                if(nivel == 1) {
                    while (iterator.hasNext()) { //Mientras el iterator tenga siguiente (haya más edificios en la lista)
                        Edificio e = iterator.next();
                        if (e.getTipo().equals("hotel")) {
                            j.sumarFortuna(e.getPrecio_compra());
                            iterator.remove(); //Se borra ese edificio de la lista edificios
                            break;
                        }

                        System.out.println("El jugador vende 1 hotel y obtiene " + precios_compra[1] + "$");
                        this.nivel = 0;
                        this.numCasas = 0;
                        return;
                    }
                }

                System.out.println("El jugador no tiene hoteles que vender en " + this.nombre);
                break;
            case "piscina":
                if(nivel == 2){
                    Iterator<Edificio> iteratorPiscina = edificios.iterator();
                    while (iteratorPiscina.hasNext()) { //Mientras el iterator tenga siguiente (haya más edificios en la lista)
                        Edificio e = iteratorPiscina.next();
                        if(e.getTipo().equals("piscina")){
                            j.sumarFortuna(e.getPrecio_compra());
                            iteratorPiscina.remove(); //Se borra ese edificio de la lista edificios
                            break;
                        }
                    }

                    System.out.println("El jugador vende 1 piscina y obtiene " + precios_compra[2] + "$");
                    this.nivel = 0;
                    this.numCasas = 0;
                    return;
                }

                System.out.println("El jugador no tiene piscinas que vender en " + this.nombre);
            case "pista_deporte":
                if(nivel == 3){
                    Iterator<Edificio> iteratorPista = edificios.iterator();
                    while (iteratorPista.hasNext()) { //Mientras el iterator tenga siguiente (haya más edificios en la lista)
                        Edificio e = iteratorPista.next();
                        if(e.getTipo().equals("pista_deporte")){
                            j.sumarFortuna(e.getPrecio_compra());
                            iteratorPista.remove(); //Se borra ese edificio de la lista edificios
                            break;
                        }
                    }

                    System.out.println("El jugador vende 1 pista de deporte y obtiene " + precios_compra[3] + "$");
                    this.nivel = 0;
                    this.numCasas = 0;
                    return;
                }

                System.out.println("El jugador no tiene pistas de deporte que vender en " + this.nombre);
            default:
                System.out.println("Edificio incorrecto, usa: 'casas', 'hotel', 'piscina' o 'pista_deporte'");
        }
    }

    public void edificarEdificios(String edificio, Jugador j){
        if(this.grupo == null){
            System.out.println("Esta casilla no tiene grupo por lo que no se puede edificar en ella");
            return;
        }

        if(!this.grupo.esDuenhoGrupo(j)){
            System.out.println("El jugador no puede edificar aquí pues no posee el grupo.");
            return;
        }

        switch (edificio){
            case "casa":
                if(this.nivel == 0 && this.numCasas < 4){
                    if(j.getFortuna() < precios_compra[0]){
                        System.out.println("El jugador no tiene suficiente dinero para adquirir una casa");
                        return;
                    }

                    j.sumarFortuna(precios_compra[0] * -1);
                    j.sumarGastos(precios_compra[0]);
                    this.edificios.add(new Edificio("casa", this, precios_compra[0], precios_alquiler[1]));
                    numCasas++;
                    System.out.println("Se ha construido una casa en " + this.nombre + " ahora hay: " + numCasas);
                    j.modificarEstadistica(Valor.dineroInvertido, precios_compra[0]);
                    return;
                }
                System.out.println("No se pueden construir mas casas en " + this.nombre + " porque ya hay 4.");
                break;
            case "hotel":
                if(this.nivel == 0 && this.numCasas == 4){
                    if(j.getFortuna() < precios_compra[1]){
                        System.out.println("El jugador no tiene suficiente dinero para adquirir un hotel");
                        return;
                    }
                    j.sumarFortuna(precios_compra[1] * -1);
                    j.sumarGastos(precios_compra[1]);
                    this.edificios.add(new Edificio("hotel", this, precios_compra[1], precios_alquiler[2]));

                    //Al crear hotel borramos las casas
                    edificios.removeIf(e -> e.getTipo().equals("casa"));

                    /*
                    Iterator<Edificio> iterator = edificios.iterator();
                    while (iterator.hasNext()) {
                        Edificio e = iterator.next();
                        if(e.getTipo().equals("casa")) {
                            iterator.remove();
                        }
                    }*/

                    nivel = 1;
                    numCasas = 0;
                    System.out.println("Se ha construido un hotel en " + this.nombre);

                    j.modificarEstadistica(Valor.dineroInvertido, precios_compra[1]);
                    return;
                }
                System.out.println("No se pueden construir un hotel en " + this.nombre + " porque no hay 4 casas.");
                break;
            case "piscina":
                if(this.nivel == 1){
                    if(j.getFortuna() < precios_compra[2]){
                        System.out.println("El jugador no tiene suficiente dinero para adquirir una piscina");
                        return;
                    }
                    j.sumarFortuna(precios_compra[2] * -1);
                    j.sumarGastos(precios_compra[2]);
                    this.edificios.add(new Edificio("piscina", this, precios_compra[2], precios_alquiler[3]));

                    nivel = 2;
                    System.out.println("Se ha construido una piscina en " + this.nombre);
                    j.modificarEstadistica(Valor.dineroInvertido, precios_compra[2]);
                    break;
                }
                System.out.println("No se pueden construir una piscina en " + this.nombre + " porque no hay un hotel.");
                break;
            case "pista_deporte":
                if(nivel == 2) {
                    if (j.getFortuna() < precios_compra[1]) {
                        System.out.println("El jugador no tiene suficiente dinero para adquirir a pista de deporte");
                        return;
                    }
                    j.sumarFortuna(precios_compra[3] * -1);
                    j.sumarGastos(precios_compra[3]);
                    this.edificios.add(new Edificio("pista_deporte", this, precios_compra[3], precios_alquiler[4]));

                    nivel = 3;
                    System.out.println("Se ha construido una pista de deporte en " + this.nombre);
                    j.modificarEstadistica(Valor.dineroInvertido, precios_compra[3]);
                }
                System.out.println("No se pueden construir pista de deporte en " + this.nombre + " porque no hay una piscina.");
                    break;
                default:
                    System.out.println("Edificio incorrecto, usa: 'casa', 'hotel', 'piscina' o 'pista_deporte'");
        }
    }

    /*Método para evaluar qué hacer en una casilla concreta. Parámetros:
    * - Jugador cuyo avatar está en esa casilla.
    * - La banca (para ciertas comprobaciones).
    * - El valor de la tirada: para determinar impuesto a pagar en casillas de servicios.
    * Valor devuelto: true en caso de ser solvente (es decir, de cumplir las deudas), y false
    * en caso de no cumplirlas.*/
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        switch(this.tipo.toLowerCase()){
            //AQUI CREO QUE SOLAR,TRANSPORTE E SERVICIO TEÑEN EXACTAMENTE O MISMO CODIGO DENTRO ENTONCES PODRIAMOS UNIFICALO PERO SON AS 00:39🙏
            case "solar":
                if (this.duenho != null && !this.duenho.equals(actual) && !this.duenho.equals(banca)) { //La casilla pertenece a otro jugador: pagar alquiler
                    float alquiler = 0;

                    if (this.precios_alquiler != null){
                        alquiler = this.precios_alquiler[0];
                        for(Edificio ed : this.edificios){
                            alquiler += ed.getPrecio_alquiler();
                        }

                    }else{
                        alquiler = 0;
                    }

                    if(hipotecada){ //LA CASILLA ESTA HIPOTECADA, ENTONCES SI OTRO JUGADOR CAE AQUÍ NO PAGA
                        return true;
                    }

                    if(actual.getMultiplicador_proximo_pago() != 1) {  //esto es para la carta
                        alquiler *= actual.getMultiplicador_proximo_pago();
                        actual.resetMultiplicador_proximo_pago();
                    }

                    if (actual.getFortuna() >= alquiler){
                        actual.sumarFortuna(-alquiler); //Restamos el alquiler a la fortuna del jugador
                        this.duenho.sumarFortuna(alquiler); //Sumamos el alquiler al dueño
                        this.sumarRentabilidad(alquiler);
                        System.out.println(actual.getNombre() + " paga " + alquiler + " a " + this.duenho.getNombre());

                        actual.modificarEstadistica(Valor.pagoDeAlquileres, alquiler);
                        duenho.modificarEstadistica(Valor.cobroDeAlquileres, alquiler);
                    }else{
                        System.out.println(actual.getNombre() + " no puede pagar el alquiler de " + this.nombre);
                        System.out.println("Prueba a hipotecar o vender edificios. Recuerda que puedes usar el comando 'bancarrota' para declararte en bancarrota y abandonar la partida.");
                        actual.anhadirPagoPendiente(new Jugador.PagoPendiente(this.duenho, alquiler, Valor.cobroDeAlquileres, Valor.pagoDeAlquileres));
                        return false;
                    }
                }
                break;
            case "transporte":
                if (this.duenho != null && !this.duenho.equals(actual) && !this.duenho.equals(banca)) { //La casilla pertenece a otro jugador: pagar alquiler
                    float alquiler = this.getValor();

                    if(hipotecada){ //LA CASILLA ESTA HIPOTECADA, ENTONCES SI OTRO JUGADOR CAE AQUÍ NO PAGA
                        return true;
                    }

                    if (actual.getFortuna() >= alquiler){
                        actual.sumarFortuna(-alquiler);
                        this.duenho.sumarFortuna(alquiler);
                        this.sumarRentabilidad(alquiler);
                        System.out.println(actual.getNombre() + " paga " + alquiler + " a " + this.duenho.getNombre());

                        actual.modificarEstadistica(Valor.pagoDeAlquileres, alquiler);
                        duenho.modificarEstadistica(Valor.cobroDeAlquileres, alquiler);
                    }else{
                        System.out.println(actual.getNombre() + " no puede pagar el alquiler de " + this.nombre);
                        System.out.println("Prueba a hipotecar o vender edificios. Recuerda que puedes usar el comando 'bancarrota' para declararte en bancarrota y abandonar la partida.");
                        actual.anhadirPagoPendiente(new Jugador.PagoPendiente(this.duenho, alquiler, Valor.cobroDeAlquileres, Valor.pagoDeAlquileres));
                        return false;
                    }
                }
                break;
            case "servicio":
                if (this.duenho != null && !this.duenho.equals(actual) && !this.duenho.equals(banca)) { //La casilla pertenece a otro jugador: pagar alquiler
                    float alquiler = 4 * tirada * Valor.FACTOR_SERVICIO;

                    if(hipotecada){ //LA CASILLA ESTA HIPOTECADA, ENTONCES SI OTRO JUGADOR CAE AQUÍ NO PAGA
                        return true;
                    }

                    if (actual.getFortuna() >= alquiler){
                        actual.sumarFortuna(-alquiler);
                        this.duenho.sumarFortuna(alquiler);
                        this.sumarRentabilidad(alquiler);
                        System.out.println(actual.getNombre() + " paga " + alquiler + " a " + this.duenho.getNombre());

                        actual.modificarEstadistica(Valor.pagoDeAlquileres, alquiler);
                        duenho.modificarEstadistica(Valor.cobroDeAlquileres, alquiler);
                    }else{
                        System.out.println(actual.getNombre() + " no puede pagar el alquiler de " + this.nombre);
                        System.out.println("Prueba a hipotecar o vender edificios. Recuerda que puedes usar el comando 'bancarrota' para declararte en bancarrota y abandonar la partida.");
                        actual.anhadirPagoPendiente(new Jugador.PagoPendiente(this.duenho, alquiler, Valor.cobroDeAlquileres, Valor.pagoDeAlquileres));
                        return false;
                    }
                }
                break;
            case "impuesto":
                if (actual.getFortuna() >= impuesto){
                    actual.sumarFortuna(-this.impuesto);
                    System.out.println(actual.getNombre() + " paga impuesto de " + this.impuesto);
                    actual.modificarEstadistica(Valor.pagoTasasEImpuestos, this.impuesto);
                }else{
                    System.out.println(actual.getNombre() + "no puede pagar el impuesto de " + this.impuesto);
                    System.out.println("Prueba a hipotecar o vender edificios. Recuerda que puedes usar el comando 'bancarrota' para declararte en bancarrota y abandonar la partida.");
                    actual.anhadirPagoPendiente(new Jugador.PagoPendiente(this.duenho, this.impuesto, Valor.cobroDeAlquileres, Valor.pagoTasasEImpuestos));
                    return false;
                }
                break;
        }
        return true;
    }

    /*Método usado para comprar una casilla determinada. Parámetros:
    * - Jugador que solicita la compra de la casilla.
    * - Banca del monopoly (es el dueño de las casillas no compradas aún).*/
    public void comprarCasilla(Jugador solicitante, Jugador banca) {
        if(!(this.tipo.equals("solar") || this.tipo.equals("transporte") || this.tipo.equals("servicio"))) {
            System.out.println("Solo se pueden comprar solares, servicio o transporte");
            return;
        }

        if(solicitante.getFortuna() >= this.valor){
            banca.eliminarPropiedad(this);
            solicitante.anhadirPropiedad(this);
            this.duenho = solicitante;
            solicitante.sumarFortuna(-this.valor);
            solicitante.sumarGastos(this.valor);

            System.out.println(solicitante.getNombre() + " ha comprado " + this.nombre + ". Fortuna actualizada: " + solicitante.getFortuna());

            //Cuando el jugador compra una casilla hace una inversión
            solicitante.modificarEstadistica(Valor.dineroInvertido, this.valor);
        }
        else{
            System.out.println(solicitante.getNombre() + " no tiene suficiente dinero para comprar " + this.nombre);
        }
    }

    /*Método para añadir valor a una casilla. Utilidad:
    * - Sumar valor a la casilla de parking.
    * - Sumar valor a las casillas de solar al no comprarlas tras cuatro vueltas de todos los jugadores.
    * Este método toma como argumento la cantidad a añadir del valor de la casilla.*/
    public void sumarValor(float suma) {
        this.valor += suma;
    }

    /*Método para mostrar información sobre una casilla.
    * Devuelve una cadena con información específica de cada tipo de casilla.*/
    public String infoCasilla() {
        //Casillas suerte, irCarcel, caja comunidad no se describen
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");

        switch (this.tipo){
            case "solar":
                sb.append("tipo: solar,\n");
                sb.append("grupo: ").append(this.grupo.getColorGrupo()).append(",\n");
                sb.append("propietario: ").append(this.duenho.getNombre()).append(",\n");
                sb.append(this.obtenerPreciosComoString());
                break;
            case "impuesto":
                sb.append("tipo: impuesto,\n");
                sb.append("a pagar: ").append(this.impuesto).append("\n");
                break;
            case "especial": //Carcel, parking, salida, irCarcel
                switch (this.nombre) {
                    case "parking":
                        sb.append("bote: ").append(this.valor).append(",\n");
                        sb.append("jugadores: ").append(imprimirJugadoresEnCasilla()).append("\n");
                        break;
                    case "carcel":
                        sb.append("salir: 500000,\n");
                        sb.append("jugadores: ").append(imprimirJugadoresEnCarcel()).append("\n");
                        break;
                    case "salida": //NO SE DESCRIBEN
                    case "ircarcel":
                        break;
                    default:
                        break;
                }
            case "transporte":
            case "servicio":
                sb.append("tipo: ").append(this.tipo).append(",\n");
                sb.append("valor: ").append(this.valor).append(",\n");
                sb.append("propietario: ").append(this.duenho.getNombre()).append("\n");
                break;

            case "caja": //NO SE DESCRIBEN
            case "suerte":
                break;
        }
        sb.append("}");
        return sb.toString();
    }

    private String imprimirJugadoresEnCasilla() {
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

    private String imprimirJugadoresEnCarcel() {
        if (this.avatares == null || this.avatares.isEmpty()) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder();
        String separador = "";

        for (Avatar avatar : this.avatares) {
            Jugador jugador = avatar.obtenerJugador();
            if (jugador.getEnCarcel()) {
                sb.append(separador)
                        .append("[")
                        .append(jugador.getNombre())
                        .append(",")
                        .append(jugador.getTiradasCarcel())
                        .append("]");
                separador = " ";
            }
        }
        return sb.toString();
    }

    public String obtenerEdificiosString(){
        StringBuilder sb = new StringBuilder();
        StringBuilder sbCasas = new StringBuilder();
        StringBuilder sbHoteles = new StringBuilder();
        StringBuilder sbPiscinas = new StringBuilder();
        StringBuilder sbPistas = new StringBuilder();

        sbCasas.append("[");
        sbHoteles.append("[");
        sbPiscinas.append("[");
        sbPistas.append("[");

        boolean primeraCasa = true;
        for(Edificio e : edificios){
            switch (e.getTipo()){
                case "casa":
                    if (!primeraCasa) sbCasas.append(", ");
                    sbCasas.append(e.toString());
                    primeraCasa = false;
                    break;
                case "hotel":
                    sbHoteles.append(e.toString());
                    break;
                case "piscina":
                    sbPiscinas.append(e.toString());
                    break;
                case "pista_deporte":
                    sbPistas.append(e.toString());
                    break;
            }
        }

        sbCasas.append("]");
        sbHoteles.append("]");
        sbPiscinas.append("]");
        sbPistas.append("]");

        //Si no hay edificios de un tipo, se imprime "-"
        String hotelesStr = sbHoteles.toString().equals("[]") ? "-" : sbHoteles.toString();
        String casasStr = sbCasas.toString().equals("[]") ? "-" : sbCasas.toString();
        String piscinasStr = sbPiscinas.toString().equals("[]") ? "-" : sbPiscinas.toString();
        String pistasStr = sbPistas.toString().equals("[]") ? "-" : sbPistas.toString();

        sb.append("{\nPropiedad: ").append(nombre).append(",\n")
                .append("casas: ").append(casasStr).append(",\n")
                .append("hoteles: ").append(hotelesStr).append(",\n")
                .append("piscinas: ").append(piscinasStr).append(",\n")
                .append("pistasDeDeporte: ").append(pistasStr).append(",\n")
                .append("alquiler: ").append(getValor()).append("\n}");

        return sb.toString();
    }

    /* Método para mostrar información de una casilla en venta.
     * Valor devuelto: texto con esa información.
     */
    public String casEnVenta() {
            StringBuilder sb = new StringBuilder();
            sb.append("{\n").append("nombre: ").append(this.getNombre()).append("tipo: ").append(this.tipo).append(", ");
            if (tipo.equalsIgnoreCase("solar") && grupo != null) {
                sb.append("\ngrupo: ").append(grupo.getColorGrupo()).append(",");
            }
            //Mostramos el valor
            sb.append("\nvalor: ").append(this.getValor()).append("\n}");
            return sb.toString();
    }

    //Función para hipotecar una casilla determinada
    public void hipotecarCasilla(){
        if(!(this.tipo.equals("solar"))) {
            System.out.println("Solo se pueden hipotecar solares");
            return;
        }

        if(hipotecada){
            System.out.println("Esta casilla ya está hipotecada.");
            return;
        }

        if (this.nivel > 0 || this.numCasas > 0 || !edificios.isEmpty()) {
            System.out.println("No puedes hipotecar esta propiedad porque tiene edificios. Véndelos si quieres hipotecarla.");
            return;
        }

        duenho.sumarFortuna(this.hipoteca);
        this.hipotecada = true;
        System.out.println(duenho.getNombre() + " recibe " + this.hipoteca + "€ por la hipoteca de " + this.nombre + ". No puede recibir alquileres ni edificar en el grupo " + this.grupo.getColorGrupo() + ".");
    }

    public void deshipotecarCasilla(){
        if(!hipotecada){
            System.out.println("Esta casilla no está hipotecada.");
            return;
        }

        if(!(this.tipo.equals("solar") || this.tipo.equals("transporte") || this.tipo.equals("servicio"))) {
            System.out.println("Solo se pueden deshipotecar solares, servicio o transporte");
            return;
        }


        if (duenho.getFortuna() < hipoteca){
            System.out.println("No tienes suficiente dinero para deshipotecar esta propiedad, necesitas: " + hipoteca);
            return;
        }

        duenho.sumarFortuna(-hipoteca);
        this.hipotecada = false;
        System.out.println(duenho.getNombre() + " paga " + this.hipoteca + "€ y adquiere de vuelta " + this.nombre + ". Ahora puede recibir alquileres");
    }
}
