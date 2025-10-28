package monopoly;

import java.sql.SQLOutput;
import java.util.*;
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

        //CREAR BANCA
        banca = new Jugador();
        banca.setFortuna(Valor.FORTUNA_BANCA); //Dinero maximo para la banca
        banca.setNombre("Banca");
        this.tablero = new Tablero(banca); //Crear tablero y pasarle la banca

        //Crear scanner que leerá la consola
        sc = new Scanner(System.in);

        System.out.println("Partida inicia, usa el comando 'ayuda' para ver los comandos disponibles.");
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
        String[] palabras = comando.split(" "); //Dividir por palabras

        for(String pab : palabras){
            pab = pab.toLowerCase();  //Convertir todo a MINUSCULA
        }

        switch (palabras[0]) {
            case "comandos":
                leerComandosArchivo();
                break;
            case "ayuda":
                listarAcciones();
                break;
            case "crear": //Crear jugador
                    crearJugador(palabras);
                break;
            case "jugador":  //Imprimir que jugador tiene el turno
                System.out.println("El jugador actual es: " + JugadorActual().getNombre());
                break;
            case "lanzar":  //Lanzar dados
                if (jugadores.toArray().length < 2){
                    System.out.println("Tienen que haber mínimo dos jugadores para empezar a jugar");
                    return;
                }
                partidaEmpezada = true;
                lanzarDados(comando);
                System.out.println(tablero.toString());

                break;
            case "listar":
                if(palabras.length < 2){
                    System.out.println("Opcion incorrecta en comando listar, usar 'jugadores' o 'enventa'");
                    break;
                }
                switch (palabras[1]) {
                    case "jugadores":
                        listarJugadores();
                        break;
                    case "enventa":
                        listarVenta();
                        break;
                    case "edificios":
                            if(palabras.length == 3){
                                String color = palabras[2];
                                // listar edificios por color
                            }
                            else{
                                //listar edificios
                            }
                        break;
                    default:
                        System.out.println("Opcion incorrecta en comando listar, usar 'jugadores' o 'enventa'");
                        break;
                }
                break;
            case "salir":
                if(palabras.length < 2) {
                    System.out.println("Opcion incorrecta en comando salir, usar 'salir carcel'");
                    break;
                }
                if (palabras[1].equals("carcel") || palabras[1].equals("cárcel")) {
                    salirCarcel();
                } else{
                    System.out.println("Opcion incorrecta en comando salir, usar 'salir carcel'");
                }
                break;
            case "describir":
                if (palabras.length < 2){
                    System.out.println("Opcion incorrecta en comando describir, usar 'jugador <nombre>' o '<casilla>'");
                    break;
                }

                if (palabras[1].equals("jugador")) {    //Describir jugador
                    if(palabras.length > 2)
                        descJugador(palabras);
                } else                                  //Describir casilla
                    descCasilla(palabras[1]);
                break;
            case "acabar": //Acabar turno
                acabarTurno();
                break;
            case "comprar": //Comprar una propiedad
                if(palabras.length < 2) {
                    System.out.println("Opcion incorrecta en comando comprar, usar 'comprar <casilla>'");
                    break;
                }
                comprar(palabras[1]);
                break;
            case "edificar": //Construir un edificio
                if (palabras.length < 2) {
                    System.out.println("Opcion incorrecta en comando edificar, usar 'edificar <edificio>'");
                    break;
                }
                String edificio = palabras[1].toLowerCase();
                if(!(edificio.equals("casa") || edificio.equals("hotel") || edificio.equals("pisicina") || edificio.equals("pista_deporte"))){
                    System.out.println("Edificio introducido incorrecto, opciones: casa, hotel, piscina o pista_deporte");
                    break;
                }
                edificar(edificio);
                break;
            case "hipotecar":
                if(palabras.length < 2) {
                    System.out.println("Opcion incorrecta en comando hipotecar, usar 'hipotecar <propiedad>'");
                    break;
                }
                hipotecar(palabras[1]);
                break;
            case "vender":
                if(palabras.length < 3) {
                    System.out.println("Opcion incorrecta en comando vender, usar 'vender <edificio><propiedad>'");
                    break;
                }
            case "ver": //Ver tablero
                System.out.println(tablero.toString());
                break;
            default:
                System.out.println("Comando invalido");
                break;
        }
    }

    private void leerComandosArchivo(){
        File archivo = new File("./" + nombre_archivo); //Definimos el archivo
        Scanner leerarchivo = null;
        try {
            leerarchivo = new Scanner(archivo); //Abre el archivo
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e); //Si no funciona da error
        }
        while(leerarchivo.hasNextLine()) {
            String texto = leerarchivo.nextLine(); //lee archivo
            analizarComando(texto); //Se realizan los comandos dados
        }
    }

    private boolean esAvatarValido(String avatar) {
        return Arrays.asList(Avatar.tipos_validos).contains(avatar);
    }

    private void listarAcciones(){
        String sb = "Comandos posibles: \n" +
                "comandos: lee comandos del archivo: " + nombre_archivo + "\n" +
                "crear jugador <nombre> <avatar>\n" +
                "lanzar dados: lanza dos dados aleatoriamente \n" +
                "lanzar dados X+Y: fuerza el valor de los dados a X e Y \n" +
                "jugador: imprime el jugador que tiene el turno \n" +
                "listar jugadores: lista los jugadores \n" +
                "listar enventa: lista las propiedades en venta\n" +
                "salir carcel: paga la fianza para salir de la carcel \n" +
                "describir jugador <nombre_jugador>: describe al jugador \n" +
                "describir <casilla>: describe la casilla\n" +
                "acabar turno: el jugador acaba su turno \n" +
                "comprar <casilla>: el jugador que tiene el turno compra la casilla \n" +
                "ver: imprime el tablero \n";
        System.out.println(sb);
    }

    // crea un jugador con el formato: crear jugador <nombre> <avatar>
    private void crearJugador(String[] palabras){
        if(partidaEmpezada){
            System.out.println("La partida ya está empezada, no se pueden añadir nuevos jugadores.");
            return;
        }
        if (palabras.length < 4){
            System.out.println("Comando crear incompleto. Uso: crear jugador <nombre> <avatar>");
            return;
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
            System.out.println(jugador.informacionBasica());
        }
    }

    /*Método que realiza las acciones asociadas al comando 'describir jugador'.
     * Parámetro: comando introducido
     */
    private void descJugador(String[] partes) {
        String nombreBuscado = partes[2];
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
        for(Avatar av: avatares){
            if(av.getId().equals(ID)){
                System.out.println(av.toString());
                return;
            }
        }
        System.out.println("No existe el avatar con el id: " + ID);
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
        Jugador jugadorActual = JugadorActual();
        if(tirado){
            System.out.println("El jugador actual ya ha consumido sus tiradas este turno.");
            return;
        }
        int n1, n2;
        //Separa el comando en palabras
        String[] partes = comando.split(" ");

        if (partes.length == 3){ //Lanzar dados forzado
            String[] valores = partes[2].split("\\+"); //separa la cadena por el signo + y devuelve un array con ambos números
            if(valores.length!=2){
                System.out.println("Error analizando el comando lanzar dados forzado");
                return;
            }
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


        boolean doubles = dado1.getValor() == dado2.getValor();
        if(doubles)
            System.out.println("Se han sacado dobles !!");
        tirado = !doubles;
        lanzamientos++;

        Avatar avatarActual = jugadorActual.getAvatar();
        int totalTirada = n1 + n2;

        if (!jugadorActual.getEnCarcel()) {
            avatarActual.moverAvatar(tablero.getPosiciones(), totalTirada);
        }

        //Evaluamos la casilla donde cae el jugador
        Casilla casillaActual = jugadorActual.getCasilla();
        boolean continuar = casillaActual.evaluarCasilla(jugadorActual, banca, totalTirada);


        if(!continuar){
            System.out.println("Has caido en bancarrota, se te va a eliminar de la partida.");
            jugadorActual.bancarrota(jugadorActual.getCasilla().getDuenho());
            avatares.remove(jugadorActual.getAvatar());
            jugadores.remove(jugadorActual);
        }

        analizarCasilla();

        if(doubles){
            if(jugadorActual.getEnCarcel()){
                {
                    System.out.println("Se han sacado dobles, el jugador actual sale de la carcel.");
                    System.out.println("En la siguiente ronda podrá tirar con normalidad");
                    jugadorActual.setEnCarcel(false);
                    jugadorActual.setTiradasCarcel(0);
                    jugadorActual.getCasilla().eliminarAvatar(jugadorActual.getAvatar());
                    tirado = true;
                }
            }
            if(lanzamientos >= 3){
                System.out.println("Se han lanzado dobles 3 veces seguidas, el jugador entra en la carcel.");
                jugadorActual.encarcelar(tablero.getPosiciones());
                tirado = true;
            }
        } else if (jugadorActual.getEnCarcel()) { // si no se han sacado dobles.
            tirado = true; // marcamos que el jugador actual ya ha tirado para que no tire mas veces de las que deberia
            jugadorActual.setTiradasCarcel(jugadorActual.getTiradasCarcel() + 1);
            if (jugadorActual.getTiradasCarcel() >= 3) {
                System.out.println("Tercer turno en cárcel sin dobles. Debe pagar fianza.");
            } else {
                jugadorActual.setTiradasCarcel(jugadorActual.getTiradasCarcel() + 1);
            }
        }
    }

    private void analizarCasilla(){
        Jugador j = JugadorActual();
        Casilla c = j.getCasilla();

        switch(c.getTipo().toLowerCase()) {
            case "especial":
                switch(c.getNombre().toLowerCase())
                {
                    case "ircarcel":
                        j.encarcelar(tablero.getPosiciones());
                        break;
                    case "parking":
                        j.sumarFortuna(c.getValor());
                        System.out.println(j.getNombre() + " cobra " + c.getValor() + "$ del bote del parking.");
                        c.anhadirValor(-c.getValor());
                        break;
                    case "carcel":
                        System.out.println(j.getNombre() + "está de visita en la carcel");
                        break;
                    case "suerte":
                    case "comunidad":
                        //no para esta entrega
                        break;
                }
                break;
            case "impuesto":
                Casilla parking = tablero.encontrar_casilla("Parking");
                if (parking != null) {
                    float impuestoActual = c.getImpuesto();
                    parking.anhadirValor(impuestoActual);
                    float boteActual = parking.getValor();
                    System.out.println("Se añaden " + impuestoActual + "€ al bote del Parking. Bote actual: " + boteActual + "€");
                }
                break;
        }
    }

    private Jugador JugadorActual(){
        return jugadores.get(turno % jugadores.toArray().length);
    }

    /*Método que ejecuta todas las acciones realizadas con el comando 'comprar nombre_casilla'.
     * Parámetro: cadena de caracteres con el nombre de la casilla.
     */
    private void comprar(String nombre) {
        Jugador jugadorActual = JugadorActual();
        Casilla casillaActual = jugadorActual.getCasilla();
        if(casillaActual.getDuenho() != banca){
            System.out.println("No puedes compra esta propiedad pues ya tiene dueño.");
            return;
        }
        if(!casillaActual.equals(tablero.encontrar_casilla(nombre))){
            System.out.println("El jugador actual no puede comprar esa casilla pues no está en esa.");
            return;
        }
        casillaActual.comprarCasilla(jugadorActual, banca);
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'salir carcel'. 
    private void salirCarcel() {
        Jugador jugadorActual = JugadorActual();
        if(tirado){
            System.out.println("Ya has tirado, no puedes pagar la fianza de la carcel hasta tu proximo turno");
            return;
            }

        if (!jugadorActual.getEnCarcel()) {
            System.out.println("El jugador " + jugadorActual.getNombre() + " no está en la cárcel. Seleccione otra opción.");
            return;
        }

        if (jugadorActual.getFortuna() >= Valor.FIANZA_CARCEL) {
            jugadorActual.setFortuna(jugadorActual.getFortuna() - Valor.FIANZA_CARCEL);
            jugadorActual.setEnCarcel(false);
            jugadorActual.setTiradasCarcel(0);
            System.out.println(jugadorActual.getNombre() + " paga " + Valor.FIANZA_CARCEL + "€ y sale de la cárcel. Puede lanzar los dados en el siguiente turno.");
            this.tirado = true;

        } else {
            System.out.println("No tienes suficiente dinero para pagar la fianza.");
            if(jugadorActual.getTiradasCarcel() >= 3){
                System.out.println("El jugador " + jugadorActual.getNombre() + " no tiene dinero suficiente, ha caido en bancarrota.");
                jugadorActual.bancarrota(banca);
                avatares.remove(jugadorActual.getAvatar());
                jugadores.remove(jugadorActual);
            }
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
    private void listarJugadores() {
        System.out.println("Jugadores: \n");
        for (int i = 0; i < jugadores.size(); i++) {
            System.out.println("Jugador " + i + ": " + jugadores.get(i).toString());
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar avatares'.
    private void listarAvatares() {
        System.out.println("Avatares: ");
        for(Avatar av : this.avatares){
            System.out.println(av.toString());
        }
    }

    // Método que realiza las acciones asociadas al comando 'acabar turno'.
    private void acabarTurno() {
        if(!this.tirado){
            System.out.println("No se puede acabar el turno sin tirar");
            return;
        }
        this.turno++;
        this.tirado = false;
        this.lanzamientos = 0;
        System.out.println("El jugador actual es " + JugadorActual().getNombre());
    }

    private void hipotecar(String nombre){
            Jugador jugadorActual = JugadorActual();
            Casilla casillaActual = tablero.encontrar_casilla(nombre);

            if (casillaActual == null) {
                System.out.println("La casilla " + nombre + " no existe.");
                return;
            }

            if (!jugadorActual.equals(casillaActual.getDuenho())){
                System.out.println(jugadorActual.getNombre() + "no puede hipotecar" + nombre + ". No es una propiedad que le pertenece"));
            }

            if (casillaActual.getHipotecada()) {
                System.out.println(jugadorActual.getNombre() + " no puede hipotecar " + nombre + ". Ya está hipotecada.");
                return;
            }
            jugadorActual.getCasilla().hipotecarCasilla();
    }

    private void edificar (String nombre){
        Jugador j = JugadorActual();
        Casilla casillaActual = j.getCasilla();

        if(casillaActual.getDuenho() != j){
            System.out.println("El jugador actual no es dueño de la casilla.");
            return;
        }

        Grupo grupoActual = casillaActual.getGrupo();
        if(!grupoActual.esDuenhoGrupo(j)){
            System.out.println("Tienes que tener todo el grupo de color para edificar.");
            return;
        }

        switch (nombre){
            case "casa":
                if(casillaActual.getNumCasas()>=4){
                    System.out.println("No puedes construir más casas que 4, el siguiente nivel es construir hotel.");
                    return;
                }

                casillaActual.anhadirCasa();
                if(j.getFortuna()<casillaActual.obtenerPrecioCompra(0)){
                    System.out.println("La fortuna de " + j.getNombre() + "no es suficiente para edificar una casa en la casilla " + casillaActual.getNombre());
                    return;
                }

                j.sumarFortuna(-casillaActual.obtenerPrecioCompra(0));

                System.out.println("Se ha edificado un casa en: " + casillaActual.getNombre() + ".");
                System.out.println("La fortuna de " + j.getNombre() + " se reduce en " + casillaActual.obtenerPrecioCompra(0));
                casillaActual.setNivel(0);
                break;
            case "hotel":
                if(!(casillaActual.getNumCasas()>=4)){
                    System.out.println("No puedes construir un hotel sin haber construido primero 4 casas.");
                    return;
                }

                if(casillaActual.getNivel()==1){
                    System.out.println("No puedes construir más hoteles que 1, el siguiente nivel es construir piscina.");
                }

                if(j.getFortuna()<casillaActual.obtenerPrecioCompra(1)){
                    System.out.println("La fortuna de " + j.getNombre() + "no es suficiente para edificar un hotel en la casilla " + casillaActual.getNombre());
                    return;
                }

                j.sumarFortuna(-casillaActual.obtenerPrecioCompra(1));
                System.out.println("Se ha edificado un hotel en: " + casillaActual.getNombre() + ".");
                System.out.println("La fortuna de " + j.getNombre() + " se reduce en " + casillaActual.obtenerPrecioCompra(1));
                casillaActual.setNumCasas(0);
                casillaActual.setNivel(1);
                break;
            case "piscina":
                if(casillaActual.getNivel()==2){
                    System.out.println("No puedes construir más piscinas que 1, el siguiente nivel es construir pista_deporte.");
                    return;
                }

                if(casillaActual.getNivel()<1){
                    System.out.println("Tienes que construir cuatro casas y un hotel antes de construir la piscina");
                }

                if(j.getFortuna()<casillaActual.obtenerPrecioCompra(2)){
                    System.out.println("La fortuna de " + j.getNombre() + "no es suficiente para edificar una piscina en la casilla " + casillaActual.getNombre());
                    return;
                }

                j.sumarFortuna(-casillaActual.obtenerPrecioCompra(2));
                System.out.println("Se ha edificado una piscina en: " + casillaActual.getNombre() + ".");
                System.out.println("La fortuna de " + j.getNombre() + " se reduce en " + casillaActual.obtenerPrecioCompra(2));
                casillaActual.setNivel(2);
                break;
            case "pista_deporte":
                if(casillaActual.getNivel() == 3){
                    System.out.println("No puedes construir más pistas de deporte que 1.");
                    return;
                }

                if(casillaActual.getNivel()<2){
                    System.out.println("Tienes que construir cuatro casas, un hotel y una piscina antes de construir la piscina");
                }

                if(j.getFortuna()<casillaActual.obtenerPrecioCompra(3)){
                    System.out.println("La fortuna de " + j.getNombre() + "no es suficiente para edificar una pista de deporte en la casilla " + casillaActual.getNombre());
                    return;
                }

                j.sumarFortuna(-casillaActual.obtenerPrecioCompra(3));
                System.out.println("Se ha edificado una pista de deporte en: " + casillaActual.getNombre() + ".");
                System.out.println("La fortuna de " + j.getNombre() + " se reduce en " + casillaActual.obtenerPrecioCompra(3));
                casillaActual.setNivel(3);
                break;
        }
    }

}
