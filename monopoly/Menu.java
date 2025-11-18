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
    private static final String nombre_archivo = "comandos.txt";
    private Scanner sc;
    private boolean partidaEmpezada = false;
    private boolean partidaAcabada = false;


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
            if(partidaAcabada){
                System.out.println("La partida ha acabado porque solo queda 1 jugador.");
            }
            System.out.println("Introduce un comando: ");
            comando = sc.nextLine();
            System.out.println("Comando: " + comando);
            analizarComando(comando);
        }
    }

    /*Método que interpreta el comando introducido y toma la accion correspondiente.
     * Parámetro: cadena de caracteres (el comando).
     */
    private void analizarComando(String comando) {
        String[] palabras = comando.toLowerCase().split(" "); //Dividir por palabras
        Casilla propiedad;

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
                    case "avatares":
                        listarAvatares();
                        break;
                    case "edificios":
                            if(palabras.length == 3) // listar edificios por color
                                listarEdificiosGrupo(palabras[2]);
                            else //listar edificios
                                listarEdificios();
                        break;
                    default:
                        System.out.println("Opcion incorrecta en comando listar, usar 'jugadores', 'enventa', 'edifcios' o 'edificios <color>'");
                        break;
                }
                break;
            case "salir":
                if(palabras.length < 2) {
                    System.out.println("Opcion incorrecta en comando salir, usar 'salir carcel'");
                    break;
                }
                if (palabras[1].equals("carcel") || palabras[1].equals("cárcel"))
                    salirCarcel();
                else
                    System.out.println("Opcion incorrecta en comando salir, usar 'salir carcel'");
                break;
            case "describir":
                if (palabras.length < 2){
                    System.out.println("Opcion incorrecta en comando describir, usar 'jugador <nombre>' o '<casilla>'");
                    break;
                }

                if (palabras[1].equals("jugador")) {    //Describir jugador
                    if(palabras.length > 2)
                        descJugador(palabras);
                }
                else if(palabras[1].equals("avatar")) { //Describir avatar
                    if(palabras.length > 2)
                        descAvatar(palabras[2]);
                }
                else                                  //Describir casilla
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
                JugadorActual().getCasilla().edificarEdificios(palabras[1], JugadorActual());
                break;
            case "hipotecar":
                if(palabras.length < 2) {
                    System.out.println("Opcion incorrecta en comando hipotecar, usar 'hipotecar <propiedad>'");
                    break;
                }

                propiedad = tablero.encontrar_casilla(palabras[1]);
                if(propiedad == null){
                    System.out.println("La propiedad no existe");
                    return;
                }

                if(propiedad.getDuenho() != JugadorActual()){
                    System.out.println("No eres el dueño de esta propiedad por lo que no la puedes hipotecar");
                    return;
                }

                propiedad.hipotecarCasilla();
                break;
            case "deshipotecar":
                if(palabras.length < 2) {
                    System.out.println("Opcion incorrecta en comando deshipotecar, usar 'deshipotecar <propiedad>'");
                    break;
                }

                propiedad = tablero.encontrar_casilla(palabras[1]);
                if(propiedad == null){
                    System.out.println("La propiedad no existe");
                    return;
                }

                if(propiedad.getDuenho() != JugadorActual()){
                    System.out.println("No eres el dueño de esta propiedad por lo que no la puedes deshipotecar");
                }

                propiedad.deshipotecarCasilla();
                break;
            case "vender":
                if(palabras.length < 4) {
                    System.out.println("Opción incorrecta en comando vender, usar 'vender <edificio> <propiedad> <cantidad>'");
                    return;
                }

                propiedad = tablero.encontrar_casilla(palabras[2]);
                int cantidad = Integer.parseInt(palabras[3]);

                if(propiedad == null){
                    System.out.println("La propiedad no existe");
                    return;
                }

                propiedad.venderEdificios(palabras[1], JugadorActual(), cantidad);
                break;
            case "estadisticas":
            case "estadísticas":
                if(palabras.length==1){
                    estadJuego(); //Mostrar las estadísticas del juego
                } else{
                    estadJugador(palabras); //Mostrar las estadísticas del jugador
                }
                break;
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
        Scanner leerarchivo;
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
                "listar edificios: lista los edificios construidos\n" +
                "listar edificios <color_grupo>: lista los edificios de un grupo (colores: marron, azul, violeta, beis, rojo, amarillo, verde, morado)\n" +
                "listar avatares: lista los avatares \n" +
                "salir carcel: paga la fianza para salir de la carcel \n" +
                "describir jugador <nombre_jugador>: describe al jugador \n" +
                "describir <casilla>: describe la casilla\n" +
                "describir <avatar>: describe el avatar con ID <avatar>\n" +
                "acabar turno: el jugador acaba su turno \n" +
                "comprar <casilla>: el jugador que tiene el turno compra la casilla \n" +
                "edificar <tipo_edificio>: construye un edificio (edificios: casa, hotel, piscina y pista de deporte)\n" +
                "hipotecar <propiedad>: hipoteca una propiedad\n" +
                "deshipotecar <propiedad>: deshipoteca una propiedad\n" +
                "vender <edificio> <propiedad> <cantidad>: el jugador que tiene el turno vende el edificio de la propiedad \n" +
                "estadísticas: muestra las estadísticas del juego \n" +
                "estadísticas <nombre_jugador> \n" +
                "ver: imprime el tablero \n";
        System.out.println(sb);
    }

    private void listarEdificios() {

        StringBuilder sb = new StringBuilder();
        sb.append("{");

        for (ArrayList<Casilla> lado : tablero.getPosiciones()) {
            for (Casilla casilla : lado) {
                if(casilla.getTipo().equalsIgnoreCase("Solar") || casilla.getTipo().equalsIgnoreCase("Transporte") || casilla.getTipo().equalsIgnoreCase("Servicio")){
                    for(Edificio e: casilla.getEdificios()){
                        System.out.println(e.obtenerInformacion());
                    }
                }
            }
        }

        sb.append("}");
        System.out.println(sb);
    }

    private void listarEdificiosGrupo(String colorGrupo){
        Grupo g = tablero.obtenerGrupoPorColor(colorGrupo);
        if(g == null){
            System.out.println("Grupo " + colorGrupo+ " no encontrado");
            return;
        }
        int[] niveles = {0, 0, 0, 0};

        for(Casilla c : g.getMiembros()){
            System.out.println(c.obtenerEdificiosString());
            int nivel = c.getNivel();
            if(nivel > 0 && nivel < 3)
                niveles[nivel + 1] += 1;
            else if (nivel == 0)
                niveles[0] += 4 - c.getNumCasas();
                if(c.getNumCasas() == 4)
                    niveles[1]+= 1;
        }
/*        StringBuilder sb = new StringBuilder().append("Aún se pueden construir: ");
        if(niveles[0] > 0)
            sb.append(niveles[0]).append(" casas, ");
        if(niveles[1] > 0)
            sb.append(niveles[1]).append(" hoteles, ");
        if(niveles[2] > 0)
            sb.append(niveles[2]).append(" piscinas, ");
        if(niveles[3] > 0)
            sb.append(niveles[3]).append(" pistas de deporte.");*/

        System.out.println("Falta por construir: " + niveles[0] + " casas, " + niveles[1] + " hoteles, " + niveles[2] + " piscinas y " + niveles[3] + " pistas de deporte.");
    }

    //Crea un jugador con el formato: crear jugador <nombre> <avatar>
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
                System.out.println(j); //Mostramos la informacion del jugador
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
                System.out.println(av);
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
        if(tirado && !jugadorActual.getpuede_volver_tirar()){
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
        if(doubles){
            System.out.println("Se han sacado dobles !!");
            tirado = !doubles;
            lanzamientos++;
        }

        Avatar avatarActual = jugadorActual.getAvatar();

        int totalTirada = n1 + n2;

        if (!jugadorActual.getEnCarcel()) {
            avatarActual.moverAvatar(tablero.getPosiciones(), totalTirada);
            jugadorActual.setpuede_volver_tirar(false);
        }

        if (!doubles && !jugadorActual.getEnCarcel()) {
            tirado = true;
            jugadorActual.setpuede_volver_tirar(false);
            lanzamientos = 0;
        }

        //Evaluamos la casilla donde cae el jugador
        Casilla casillaActual = jugadorActual.getCasilla();
        solvente = casillaActual.evaluarCasilla(jugadorActual, banca, totalTirada);

/*        if(!solvente){
            bancarrotaJugador(JugadorActual());
        }*/

        if (doubles) {
            if (jugadorActual.getEnCarcel()) {
                {
                    System.out.println("Se han sacado dobles, el jugador actual sale de la carcel.");
                    jugadorActual.setEnCarcel(false);
                    jugadorActual.setTiradasCarcel(0);
                    avatarActual.moverAvatar(tablero.getPosiciones(), totalTirada);
                    jugadorActual.setpuede_volver_tirar(true);
                    tirado = false;
                }
            }
            if (lanzamientos >= 3) {
                System.out.println("Se han lanzado dobles 3 veces seguidas, el jugador entra en la carcel.");
                jugadorActual.encarcelar(tablero.getPosiciones());
                jugadorActual.setpuede_volver_tirar(false);
                tirado = true;
            }
        }
        else if (jugadorActual.getEnCarcel()) { // si no se han sacado dobles.
            tirado = true; // marcamos que el jugador actual ya ha tirado para que no tire mas veces de las que deberia
            jugadorActual.setTiradasCarcel(jugadorActual.getTiradasCarcel() + 1);
            if (jugadorActual.getTiradasCarcel() >= 3) {
                System.out.println("Tercer turno en cárcel sin dobles. Debe pagar fianza.");
            } else{
            jugadorActual.setTiradasCarcel(jugadorActual.getTiradasCarcel() + 1);
            jugadorActual.setpuede_volver_tirar(false);
            }
        }
        analizarCasilla();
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
                        float valor = c.getValor();
                        j.sumarFortuna(valor);
                        System.out.println(j.getNombre() + " cobra " + valor + "$ del bote del parking.");
                        c.sumarValor(-valor);

                        j.modificarEstadistica(Valor.premiosInversionesOBote, valor);
                        break;
                    case "carcel":
                        System.out.println(j.getNombre() + "está de visita en la carcel");
                        break;

                }
                break;
            case "suerte":
                Carta cars = tablero.obtenerCartaSuerte();
                System.out.println("Caes en surte y sacas una carta. Te ha tocado la carta " + cars.getNombre());
                cars.ejecutar(JugadorActual(), jugadores, tablero);
                break;
            case "caja":
                Carta car = tablero.obtenerCartaComunidad();
                System.out.println("Caes en comunidad y sacas una carta. Te ha tocado la carta " + car.getNombre());
                car.ejecutar(JugadorActual(), jugadores, tablero);
                break;
            case "impuesto":
                Casilla parking = tablero.encontrar_casilla("Parking");
                if (parking != null) {
                    float impuestoActual = c.getImpuesto();
                    parking.sumarValor(impuestoActual);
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

            jugadorActual.modificarEstadistica(Valor.pagoTasasEImpuestos, Valor.FIANZA_CARCEL);

            this.tirado = false;  // esto si se puede tirar una vez pagado salir-carcel

        } else {
            System.out.println("No tienes suficiente dinero para pagar la fianza.");
            if(jugadorActual.getTiradasCarcel() >= 3){
                bancarrotaJugador(JugadorActual());
            }
        }   
    }

    private void bancarrotaJugador(Jugador j){
        if(j == null) return;

        System.out.println("El jugador " + j.getNombre() + " ha caido en bancarrota. Se le va eliminar de la partida.");
        j.bancarrota(banca);
        avatares.remove(j.getAvatar());
        jugadores.remove(j);
        if(jugadores.size() <= 1){
            partidaAcabada = true;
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
        if(!this.tirado ||!this.solvente){
            System.out.println("No se puede acabar el turno sin tirar o sin ser solvente");
            return;
        }

        if(JugadorActual().tienePagosPendientes()){
            if(JugadorActual().getFortuna() >= JugadorActual().obtenerTotalPendiente())
                JugadorActual().pagarPendientes();
            else {
                System.out.println("No se puede acabar el turno, tienes pagos pendientes. Vende o hipoteca. Si no puedes, usa el comando 'bancarrota' para declararte en bancarrota y salir de la partida.");
                return;
            }
        }

        this.turno++;
        this.tirado = false;
        this.lanzamientos = 0;
        System.out.println("El jugador actual es " + JugadorActual().getNombre());
    }

    private void estadJuego(){
        //COMPROBACIÓN DE QUE EMPEZÓ EL JUEGO
        if(!partidaEmpezada){
            System.out.println("La partida aún no ha comenzado, no hay estadísticas.");
            return;
        }

        //Inicializar variables
        String casillaMasRentable = "Ninguna";
        String grupoMasRentable = "Ninguno";
        String casillaMasFrecuentada = "Ninguna";
        String jugadorMasVueltas = jugadores.getFirst().getNombre();
        String jugadorEnCabeza = jugadores.getFirst().getNombre();

        //Variables temporales para hacer las comparaciones
        float maxRentabilidad = 0;
        int maxFrecuencia = 0;
        float maxVueltas = jugadores.getFirst().getEstadisticas().get(Valor.pasarPorCasillaDeSalida);
        float maxFortunaTotal = calcularFortunaTotal(jugadores.getFirst());

        HashMap<String, Float> rentabilidadGrupos = new HashMap<>();

        //Buscar jugador con más vueltas y mayor fortuna total
        for (Jugador j : jugadores) {
            //Jugador con más vueltas
            float vueltas = j.getEstadisticas().get(Valor.pasarPorCasillaDeSalida);
            if (vueltas > maxVueltas) {
                maxVueltas = vueltas;
                jugadorMasVueltas = j.getNombre();
            }

            //Jugador en cabeza
            float fortunaTotal = calcularFortunaTotal(j);
            if (fortunaTotal > maxFortunaTotal) {
                maxFortunaTotal = fortunaTotal;
                jugadorEnCabeza = j.getNombre();
            }
        }

        //Buscar casilla más rentable y calcular rentabilidad por grupo
        float maxRentabilidadGrupo = 0;
        for (Jugador j : jugadores) {
            for (Casilla propiedad : j.getPropiedades()) {
                float rentabilidad = propiedad.getRentabilidadAcumulada();

                //Casilla más rentable individual
                if (rentabilidad > maxRentabilidad) {
                    maxRentabilidad = rentabilidad;
                    casillaMasRentable = propiedad.getNombre();
                }

                //Sumar al grupo si es solar
                if (propiedad.getTipo().equals("solar") && propiedad.getGrupo() != null) {
                    String colorGrupo = propiedad.getGrupo().getColorGrupo(); //Obtiene el color/grupo al que pertenece la propiedad
                    float rentabilidadActual = rentabilidadGrupos.getOrDefault(colorGrupo, 0f); //Si la clave existe en el HasMap devuelve su valor, sino el por defecto (0.f)
                    rentabilidadGrupos.put(colorGrupo, rentabilidadActual + rentabilidad); //Le suma al HasMap la rentabilidad de esta propiedad a la rentabilidad total del grupo

                    //Actualizar grupo más rentable
                    if (rentabilidadActual + rentabilidad > maxRentabilidadGrupo) {
                        maxRentabilidadGrupo = rentabilidadActual + rentabilidad;
                        grupoMasRentable = colorGrupo;
                    }
                }
            }
        }

        if (maxRentabilidadGrupo == 0) {
            grupoMasRentable = "Ninguno";
        }

        //Buscar casilla más frecuentada
        for (ArrayList<Casilla> lado : tablero.getPosiciones()) {
            for (Casilla casilla : lado) {
                if (casilla != null) {
                    int visitas = casilla.getContadorVisitas();
                    if (visitas > maxFrecuencia) {
                        maxFrecuencia = visitas;
                        casillaMasFrecuentada = casilla.getNombre();
                    }
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("casillaMasRentable: ").append(casillaMasRentable).append(",\n");
        sb.append("grupoMasRentable: ").append(grupoMasRentable).append(",\n");
        sb.append("casillaMasFrecuentada: ").append(casillaMasFrecuentada).append(",\n");
        sb.append("jugadorMasVueltas: ").append(jugadorMasVueltas).append(",\n");
        sb.append("jugadorEnCabeza: ").append(jugadorEnCabeza).append("\n");
        sb.append("}");

        System.out.println(sb);
    }

    private float calcularFortunaTotal(Jugador j) {
        float total = j.getFortuna();
        for (Casilla propiedad : j.getPropiedades()) { //Sumar el valor de todas sus propiedades
            total += propiedad.getValor();
            for (Edificio e : propiedad.getEdificios()) { //Sumar el valor de todos sus edificios
                total += e.getPrecio_compra();
            }
        }
        return total;
    }

    private void estadJugador(String[] partes){ //PROBAR SE SUPONE QUE HECHO
        String nombreBuscado = partes[1];

        for (Jugador j : jugadores) {
            String nombre = j.getNombre();
            if (nombre.equalsIgnoreCase(nombreBuscado)) {
                StringBuilder sb = new StringBuilder();
                HashMap<String, Float> estad =  j.getEstadisticas();

                sb.append("{\n");
                sb.append("dineroInvertido: ").append(estad.get(Valor.dineroInvertido)).append(",\n"); //Dinero usado para comprar casillas y edificios
                sb.append("pagoTasasEImpuestos: ").append(estad.get(Valor.pagoTasasEImpuestos)).append(",\n"); //Dinero pagado por impuestos y cárcel
                sb.append("pagoDeAlquileres: ").append(estad.get(Valor.pagoDeAlquileres)).append(",\n");
                sb.append("cobroDeAlquileres: ").append(estad.get(Valor.cobroDeAlquileres)).append(",\n");
                sb.append("pasarPorCasillaDeSalida: ").append(estad.get(Valor.pasarPorCasillaDeSalida)).append(",\n");
                sb.append("premiosInversionesOBote: ").append(estad.get(Valor.premiosInversionesOBote)).append(",\n"); //Llevar la cuenta del dinero que se recibe por cartas y parking
                sb.append("vecesEnLaCarcel: ").append(estad.get(Valor.vecesEnLaCarcel)).append("\n");
                sb.append("}");

                System.out.println(sb);
                break;
            }
        }
    }
}
