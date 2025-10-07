package monopoly;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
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

    // Método para inciar una partida: crea los jugadores y avatares.
    private void iniciarPartida() {
        System.out.println("Iniciando partida");

        //CREAR DADO
        dado1 = new Dado();
        dado2 = new Dado();
        // CREAR BANCA
        banca = new Jugador();
        banca.setFortuna(Float.MAX_VALUE);//dinero maximo para la banca
        Tablero tablero = new Tablero(banca);

        // LEER COMANDOS DE ARCHIVO
/*        File archivo = new File(nombre_archivo);
        Scanner leerarchivo = new Scanner(archivo);
        while(leerarchivo.hasNextLine()) {
            String texto = leerarchivo.nextLine();
            analizarComando(texto);
        }*/


        //LEER COMANDOS DE CONSOLA
        sc = new Scanner(System.in);
        String comando;
        while (true) {
            comando = sc.nextLine();
            analizarComando(comando);
        }

    }

    /*Método que interpreta el comando introducido y toma la accion correspondiente.
     * Parámetro: cadena de caracteres (el comando).
     */
    private void analizarComando(String comando) {
        String[] palabras = comando.split(" ");
        for (int i = 0; i < palabras.length; i++) {
            switch (palabras[i]) {
                case "crear":
                    if (palabras[i + 1].equalsIgnoreCase("jugador")) {
                        String nombre = palabras[i + 2];
                        Jugador jugador = new Jugador();

                        String avatar = palabras[i + 3];
                        if (esAvatarValido(avatar)) {
                            System.out.println("El avatar seleccionado no existe. Elija uno entre: coche, sombrero, pelota y esfinge");
                        }

                        //Jugador player = new Jugador(nombre, avatar, );
                    }
                    break;
                case "jugador":
                    break;
                case "lanzar":
                    break;
                default:
                    System.out.println("Comando invalido");
                    break;
            }
        }
        // crear jugador <NOMBRE> <AVATAR>
        // jugador (muestra el que tiene turno)
        //lanzar dados
        // lanzar dados <N1>+<N2>


    }


    private boolean esAvatarValido(String avatar) {
        String[] posibles = new String[]{"Sombrero", "Esfinge", "Pelota", "Coche"};
        return Arrays.asList(posibles).contains(avatar);
    }

    private void listarAcciones(){

    }


    /*Método que realiza las acciones asociadas al comando 'describir jugador'.
     * Parámetro: comando introducido
     */
    private void descJugador(String[] partes) {
        String nombreBuscado = partes[0];
        for (int i = 0; i < jugadores.size(); i++) {
            Jugador j = jugadores.get(i);
            String nombre = j.getNombre();
            if (nombre.equalsIgnoreCase(nombreBuscado)) {
                System.out.println(jugadores.get(i).toString());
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
        Casilla casilla = tablero.encontrar_casilla(nombre); // FALTA CHEKEAR SI LA CASILLA QUE RETORNA ES VALIDA (existe)
        System.out.println(casilla.infoCasilla());
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'lanzar dados'.
    private void lanzarDados() {
        int n1 = dado1.hacerTirada();
        int n2 = dado2.hacerTirada();
    }

    /*Método que ejecuta todas las acciones realizadas con el comando 'comprar nombre_casilla'.
     * Parámetro: cadena de caracteres con el nombre de la casilla.
     */
    private void comprar(String nombre) {

    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'salir carcel'. 
    private void salirCarcel() {
        System.out.println("Quieres pagar (1), tirar dados (2) o utilizar carta (3)?");
        String opcion = sc.nextLine();
        switch (opcion) {
            case "1":
                // VER S
                break;
            case "2":
                lanzarDados();
                break;
            case "3":

                //CHEKEAR SI TIENE CARTA
                //SI TIENE->QUITAR CARTA, SALIR CARCER
                //SI NO TIENE-> VOLVER A PREGUNTAR
                //no hay cartas ¿?
                break;
            default:
                System.out.println("Opcion incorrecta");
                break;
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar enventa'.
    private void listarVenta() {
    }

    // Método que realiza las acciones asociadas al comando 'listar jugadores'.
    private void listarJugadores() {
        System.out.println("Jugadores: \n");
        for (int i = 0; i < jugadores.size(); i++) {
            System.out.println("Jugador " + i + ": " + jugadores.get(i).toString());
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar avatares'.
    private void listarAvatares() {
    }

    // Método que realiza las acciones asociadas al comando 'acabar turno'.
    private void acabarTurno() {
        turno = (1 + turno) % jugadores.toArray().length;  // asi turno está entre 0 e NºJUGADORES
        System.out.println("El jugador actual es " + jugadores.get(turno).getNombre());
    }

}