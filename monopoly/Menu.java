package monopoly;

import java.lang.reflect.Array;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import java.io.FileReader;
import java.util.Random;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;


import partida.*;

public class Menu {

    //Atributos
    private ArrayList<Jugador> jugadores; //Jugadores de la partida.
    private ArrayList<Avatar> avatares; //Avatares en la partida.
    private int turno = 0; //Índice correspondiente a la posición en el arrayList del jugador (y el avatar) que tienen el turno
    private int lanzamientos; //Variable para contar el número de lanzamientos de un jugador en un turno.
    private Tablero tablero; //Tablero en el que se juega.
    private Dado dado1; //Dos dados para lanzar y avanzar casillas.
    private Dado dado2;
    private Jugador banca; //El jugador banca.
    private boolean tirado; //Booleano para comprobar si el jugador que tiene el turno ha tirado o no.
    private boolean solvente; //Booleano para comprobar si el jugador que tiene el turno es solvente, es decir, si ha pagado sus deudas.
    private static String nombre_archivo = "comandos.txt";
    private Scanner sc;
    private boolean partidaEmpezada = false;

    public Menu(){
        iniciarPartida();
    }

    // Método para inciar una partida: crea los jugadores y avatares.
    private void iniciarPartida(){
        System.out.println("Iniciando partida");
        avatares = new ArrayList<>();
        jugadores = new ArrayList<>();

        //CREAR DADO
        dado1 = new Dado();
        dado2 = new Dado();

        // CREAR BANCA
        banca = new Jugador(); //crear banca
        banca.setFortuna(Float.MAX_VALUE); //dinero maximo para la banca
        this.tablero = new Tablero(banca); //crear tablero y pasarle la banca

        // crear scanner que leerá la consola
        sc = new Scanner(System.in);

        // LEER COMANDOS DE ARCHIVO
        System.out.println("Indica el nombre del archivo donde leer comandos (-) para no usar archivo): ");
        nombre_archivo = sc.nextLine(); //escaneamos el nombre del archivo
        if(!nombre_archivo.equals("-")) {
            File archivo = new File("./" + nombre_archivo); //definimos el archivo
            Scanner leerarchivo = null;
            try {
                leerarchivo = new Scanner(archivo); //abre el archivo
            } catch (FileNotFoundException e) {
                throw new RuntimeException(e); //si no funciona da error
            } //esto habria que quitarlo porque aun no hemos dado errores ❗❗❗❗❗❗❗❗❗
            while(leerarchivo.hasNextLine()) {
                String texto = leerarchivo.nextLine(); //lee archivo
                analizarComando(texto); //se realizan los comandos dados
            }
        }


        //LEER COMANDOS DE CONSOLA
        String comando;
        while (true) {
            System.out.println("Introduce un comando: ");
            comando = sc.nextLine();
            analizarComando(comando);
        }
    }

    /*Método que interpreta el comando introducido y toma la accion correspondiente.
     * Parámetro: cadena de caracteres (el comando).
     */
    private void analizarComando(String comando) {
        String[] palabras = comando.split(" "); //dividir por palabras

        for(String pab : palabras){
            pab = pab.toLowerCase();  // convertir todo a MINUSCULA
        }

        switch (palabras[0]) {
            case "crear": //crear jugador
                if(partidaEmpezada){
                    System.out.println("La partida ya está empezada, no se pueden añadir nuevos jugadores.");
                    return;
                }
                if (palabras.length < 4){
                    System.out.println("Comando crear incompleto. Uso: crear jugador <nombre> <avatar>");
                    break;
                }
                if (palabras[1].equals("jugador")) {
                    String nombre = palabras[2];
                    String avatarTipo = palabras[3];

                    //Comprobamos que el avatar es válido
                    if(!esAvatarValido(avatarTipo)){
                        System.out.println("El avatar seleccionado no existe. Elija uno entre: coche, sombrero, pelota y esfinge");
                        return; // return para no crear un personaje invalido
                    }
                    //Crear jugador
                    Jugador jugador = new Jugador(nombre, avatarTipo, tablero.obtenerCasillaSalida(), avatares);

                    //Comprobamos que el jugador se creo correctamente
                    if(jugador.getNombre().equals("INVALIDO")) {
                        System.out.println("No se ha podido crear el jugador: nombre duplicado o inválido");
                        return;
                    }

                    jugadores.add(jugador); //Añadir jugador a la lista de jugadores

                    //Obtener el avatar del jugador y añadirlo a la lista de avatares
                    Avatar av = jugador.getAvatar();
                    avatares.add(av);

                    //Colocamos avatar en la casilla de salida
                    Casilla inicio = tablero.obtenerCasillaSalida();
                    if (inicio != null){ //Comprobamos que este en la casilla de salida
                        inicio.anhadirAvatar(av);
                    }

                    //Mostramos resultado por consola
                    System.out.println("{");
                    System.out.println("nombre: " + jugador.getNombre() + ",");
                    System.out.println("avatar: " + av.getId());
                    System.out.println("}");
                }
                break;
            case "jugador":  // Imprimir que jugador tiene el turno
                System.out.println("El jugador actual es: " + jugadores.get(turno).getNombre());
                break;
            case "lanzar":  // Lanzar dados
                if (jugadores.toArray().length < 2){
                    System.out.println("Tienen que haber mínimo dos jugadores para empezar a jugar");
                    return;
                }
                partidaEmpezada = true;
                lanzarDados(comando);

                if (!jugadores.get(turno).getEnCarcel()){
                    Jugador j = jugadores.get(turno);
                    Casilla casilla_antigua = j.getCasilla();
                    int casilla_n = (casilla_antigua.getPosicion() + dado1.getValor() + dado2.getValor() - 1) % 41;
                    casilla_antigua.eliminarAvatar(j.getAvatar()); //eliminamos el avatar de la casilla

                    Casilla nueva_casilla = tablero.obtenerCasillaPorNumero(casilla_n);
                    j.setCasilla(nueva_casilla);
                    nueva_casilla.anhadirAvatar(j.getAvatar());
                    if(nueva_casilla.getNombre().equalsIgnoreCase("IrCarcel")){
                        jugadores.get(turno).setEnCarcel(true);
                    }
                }
                //POR HACER ❗❗❗❗❗❗❗❗❗🛩️🏢🏢
                break;
            case "listar":
                switch (palabras[1]) {
                    case "jugadores":
                        for(Jugador jugador : jugadores){
                            System.out.println(jugador.toString());
                        }
                        break;
                    case "enventa":
                        listarVenta();
                        break;
                    default:
                        System.out.println("Opcion incorrecta en comando listar.");
                }
                break;
            case "salir":
                if (palabras[1].equals("carcel")) {
                    salirCarcel();
                } else{
                    System.out.println("Opcion incorrecta en comando salir.");
                }
                break;
            case "describir":
                if (palabras[1].equals("jugador")) {//describir jugador
                    if(palabras.length > 2)
                        descJugador(new String[]{palabras[2]});
                } else {//describir casilla
                    Casilla casilla = tablero.encontrar_casilla(palabras[2]);
                    if (casilla == null) {
                        System.out.println("No se encontro el objeto a describir");
                        return;
                    }
                    System.out.println(casilla.infoCasilla());
                }
                break;

            case "acabar": //acabar turno
                acabarTurno();
                break;
            case "comprar": //comprar una propiedad
                if(palabras.length < 2)
                    break;
                String casilla = palabras[1];
                if(!casilla.equalsIgnoreCase(jugadores.get(turno).getCasilla().getNombre())){
                    System.out.println("El jugador no está en esa casilla");
                    break;
            }
                comprar(casilla);
                break;
            case "ver": //ver tablero
                System.out.println(tablero.toString());
                break;
            default:
                System.out.println("Comando invalido");
                break;
        }
    }

    private boolean esAvatarValido(String avatar) {
        return Arrays.asList(Avatar.tipos_validos).contains(avatar);
    }

    private void listarAcciones(){

    }


    /*Método que realiza las acciones asociadas al comando 'describir jugador'.
     * Parámetro: comando introducido
     */
    private void descJugador(String[] partes) {
        String nombreBuscado = partes[0];
        for (Jugador j : jugadores) { //Recorremos la lista de jugadores de la partida
            String nombre = j.getNombre(); //Obtenenmos el nombre del jugador actual
            if (nombre.equalsIgnoreCase(nombreBuscado)) { //Comprobamos ignorando mayusculas o minusculas
                System.out.println(j.toString()); //Mostramos la informacion del jugador
                break;
            }
        }
    }

    /*Método que realiza las acciones asociadas al comando 'describir avatar'.
     * Parámetro: id del avatar a describir.
     */
    private void descAvatar(String ID) {

    }

    /* Método que realiza las acciones asociadas al comando 'describir nombre_casilla'.
     * Parámetros: nombre de la casilla a describir.
     */
    private void descCasilla(String nombre) {
        Casilla casilla = tablero.encontrar_casilla(nombre); //Buscamos la casilla con el nombre indicado
        if(casilla == null){ //Comprobamos si existe
            System.out.println("Casilla no encontrada");
            return;
        }
        System.out.println(casilla.infoCasilla()); //Mostramos su informacion
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'lanzar dados'.
    private void lanzarDados(String comando) {
        Jugador jugadorActual = jugadores.get(turno);
        int n1, n2;

        //Separa el comando en palabras
        String[] partes = comando.split(" ");

        if (jugadorActual.getEnCarcel()) {
            if(jugadorActual.getTiradasCarcel() >= 3){
                System.out.println("El jugador sale de la carcel por llevar 3 turnos en ella.");
                jugadorActual.setTiradasCarcel(0);
                jugadorActual.setEnCarcel(false);
            }
            n1 = dado1.hacerTirada();
            n2 = dado2.hacerTirada();
            System.out.println("Se han lanzado los dados: dado 1: " + n1 + ", dado 2: " + n2);
            if (n1 == n2) {
                jugadorActual.setEnCarcel(false);
                System.out.println("Dobles, el jugador sale de la cárcel.");
            } else{
                //
                System.out.println("No son dobles, el jugador espera para salir");
            }
        } else {

            if (partes.length == 3){ //Lanzar dados forzado
                String[] valores = partes[2].split("\\+"); //separa la cadena por el signo + y devuelve un array con ambos números
                n1 = Integer.parseInt(valores[0]); //convierte el texto en un número entero
                n2 = Integer.parseInt(valores[1]);

                //Forzar los valores de los dados
                dado1.forzarValor(n1);
                dado2.forzarValor(n2);

                System.out.println("Se ha forzado el lanzamiento:" + dado1.getValor() + "," + dado2.getValor());
            }else if (partes.length == 2){ //Lanzar dados aleatoriamente
                n1 = dado1.hacerTirada();
                n2 = dado2.hacerTirada();

                System.out.println("Se han lanzado los dados: dado 1: " + n1 + ", dado 2: " + n2);
            }else{
                System.out.println("Comando inválido");
                return;
            }
        }

        //acabarTurno();
    }

    /*Método que ejecuta todas las acciones realizadas con el comando 'comprar nombre_casilla'.
     * Parámetro: cadena de caracteres con el nombre de la casilla.
     */
    private void comprar(String nombre) {
        Jugador jugadorActual = new Jugador();
        jugadorActual = jugadores.get(turno);
        Casilla casillaActual = new Casilla();
        casillaActual = jugadorActual.getCasilla();

        //Comprobamos que tenga dinero suficiente para comprarlo
        if  (jugadorActual.getFortuna()<casillaActual.getValor()){
            System.out.println("El jugador " + jugadorActual.getNombre() + "no tiene dinero suficiente para comprar la casilla.");
            System.out.println("Se pasa el turno al siguiente jugador");
            acabarTurno();
            return;
        }

        float nuevaFortuna = jugadorActual.getFortuna() - casillaActual.getValor();
        jugadorActual.setFortuna(nuevaFortuna);

        jugadorActual.anhadirPropiedad(casillaActual);

        System.out.printf("El jugador " + jugadorActual.getNombre() + " compra la casilla " + casillaActual.getNombre() + " por " + String.format("%.12f", casillaActual.getValor()));
        System.out.println("Su fortuna actual es: " + jugadorActual.getFortuna());
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'salir carcel'. 
    private void salirCarcel() {
        Jugador jugadorActual = jugadores.get(turno);

        if (!jugadorActual.getEnCarcel()) {
            System.out.println("El jugador " + jugadorActual.getNombre() + " no está en la cárcel. Seleccione otra opción.");
            return;
        }

        System.out.println("Quieres pagar (1), tirar dados (2) o utilizar carta (3)?");
        String opcion = sc.nextLine();
        switch (opcion) {
            case "1": // Pagar 500000 y salir
                if (jugadorActual.getFortuna() >= 500000) {
                    jugadorActual.setFortuna(jugadorActual.getFortuna() - 500000);
                    jugadorActual.setEnCarcel(false);
                    jugadorActual.setTiradasCarcel(0);
                    System.out.println(jugadorActual.getNombre() + " paga 500000€ y sale de la cárcel. Puede lanzar los dados.");
                } else {
                    System.out.println("No tienes suficiente dinero para pagar la fianza.");
                }
                break;
            case "2": // Lanzar los dados
                lanzarDados("lanzar dados"); // para que lanze los dados aleatoriamente
                if (jugadorActual.getEnCarcel()){
                    jugadorActual.setTiradasCarcel(jugadorActual.getTiradasCarcel()+1);
                }
                break;
            case "3":
                System.out.println("De momento no existen las cartas, se lanzan los dados por defecto");
                lanzarDados("lanzar dados");
                //CHEKEAR SI TIENE CARTA
                //SI TIENE->QUITAR CARTA, SALIR CARCER
                //SI NO TIENE-> VOLVER A PREGUNTAR
                //no hay cartas ¿?
                break;
            default:
                System.out.println("Opcion incorrecta");
                break;
        }
        if (jugadorActual.getTiradasCarcel() == (3)) {
            jugadorActual.setEnCarcel(false);
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar enventa'.
    private void listarVenta() {
        System.out.println("Propiedades en venta:");
        boolean hayPropiedades = false;

        // Recorremos todos los lados del tablero
        for (ArrayList<Casilla> lado : tablero.getPosiciones()) {
            // Recorremos las casillas de cada lado
            for (Casilla casilla : lado) {
                if (casilla == null) continue;
                String tipo = casilla.getTipo();
                Jugador duenho = casilla.getDuenho();

                // Solo solares, servicios y transportes
                if (tipo.equalsIgnoreCase("solar") || tipo.equalsIgnoreCase("servicio") || tipo.equalsIgnoreCase("transporte")) {
                    // Si pertenece a la banca, está en venta
                    if (duenho == tablero.getBanca()) {
                        hayPropiedades = true;

                        System.out.println(casilla.casEnVenta());
                    }
                }
            }
        }
        if (!hayPropiedades) {
            System.out.println("(No hay propiedades en venta)");
        }
    }


    // Método que realiza las acciones asociadas al comando 'listar jugadores'.
//    private void listarJugadores() {
//        System.out.println("Jugadores: \n");
//        for (int i = 0; i < jugadores.size(); i++) {
//            System.out.println("Jugador " + i + ": " + jugadores.get(i).toString());
//        }
//    }

    // Método que realiza las acciones asociadas al comando 'listar avatares'.
    private void listarAvatares() {
    }

    // Método que realiza las acciones asociadas al comando 'acabar turno'.
    private void acabarTurno() {
        turno = (1 + turno) % jugadores.toArray().length;  // asi turno está entre 0 e NºJUGADORES
        System.out.println("El jugador actual es " + jugadores.get(turno).getNombre());
    }

}