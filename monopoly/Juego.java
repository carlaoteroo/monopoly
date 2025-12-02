package monopoly;

import java.util.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

import monopoly.cartas.Carta;
import monopoly.casillas.*;
import monopoly.edificios.Edificio;
import monopoly.exepciones.ArgumentoInvalido;
import monopoly.exepciones.DineroInsuficiente;
import monopoly.exepciones.Excepcion;
import monopoly.exepciones.OperacionProhibida;
import partida.*;

public class Juego {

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
    private static ConsolaNormal consola;

    public Juego(){
        iniciarPartida();
    }

    // Método para iniciar una partida: crea los jugadores y avatares.
    private void iniciarPartida(){
        consola = new ConsolaNormal();
        consola.imprimir("Iniciando partida");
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

        consola.imprimir("Partida inicia, usa el comando 'ayuda' para ver los comandos disponibles.");
        //LEER COMANDOS DE CONSOLA
        String comando;
        while (true) {
            if(partidaAcabada){
                consola.imprimir("La partida ha acabado porque solo queda 1 jugador.");
                break;
            }

            consola.imprimir("Introduce un comando: ");
            comando = sc.nextLine();
            consola.imprimir("Comando: " + comando);

            try {
                analizarComando(comando);
            } catch (Excepcion e) {
                consola.imprimir(e.getMessage());            }
        }
    }

    /*Método que interpreta el comando introducido y toma la acción correspondiente.
     * Parámetro: cadena de caracteres (el comando).
     */
    private void analizarComando(String comando) throws Excepcion {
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
                consola.imprimir("El jugador actual es: " + JugadorActual().getNombre());
                break;
            case "lanzar":  //Lanzar dados
                if (jugadores.toArray().length < 2)
                    throw new ArgumentoInvalido("Tienen que haber mínimo dos jugadores para empezar a jugar");

                partidaEmpezada = true;
                lanzarDados(comando);
                consola.imprimir(tablero.toString());
                break;
            case "listar":
                if(palabras.length < 2)
                    throw new ArgumentoInvalido("Opción incorrecta en comando listar, usar 'jugadores' o 'enventa'");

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
                        consola.imprimir("Opción incorrecta en comando listar, usar 'jugadores', 'enventa', 'edifcios' o 'edificios <color>'");
                        break;
                }
                break;
            case "salir":
                if((palabras.length < 2) || !(palabras[1].equals("carcel") || palabras[1].equals("cárcel")))
                    throw new ArgumentoInvalido("Opción incorrecta en comando salir, usar 'salir carcel'");

                salirCarcel();
                break;
            case "describir":
                if (palabras.length < 2)
                    throw new ArgumentoInvalido("Opción incorrecta en comando describir, usar 'jugador <nombre>' o '<casilla>'");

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
                if(palabras.length < 2)
                    throw new ArgumentoInvalido("Opción incorrecta en comando comprar, usar 'comprar <casilla>'");

                comprar(palabras[1]);
                break;
            case "edificar": //Construir un edificio
                if (palabras.length < 2) {
                    consola.imprimir("Opción incorrecta en comando edificar, usar 'edificar <edificio>'");
                    break;
                }

                if (JugadorActual().getCasilla() instanceof PropiedadSolar solarActual) {
                    solarActual.edificarEdificios(palabras[1], JugadorActual());
                } else {
                    consola.imprimir("No se puede edificar aquí. Solo se puede edificar en solares.");
                }
                break;
            case "hipotecar":
                if(palabras.length < 2)
                    throw new ArgumentoInvalido("Opción incorrecta en comando hipotecar, usar 'hipotecar <propiedad>'");

                propiedad = tablero.encontrar_casilla(palabras[1]);

                if(propiedad == null)
                    throw new OperacionProhibida("La propiedad no existe");

                if(propiedad.getDuenho() != JugadorActual())
                    throw new OperacionProhibida("No eres el dueño de esta propiedad por lo que no la puedes hipotecar");

                if (propiedad instanceof PropiedadSolar solar) {
                    solar.hipotecarCasilla();
                } else {
                    throw new OperacionProhibida("Esta casilla no se puede hipotecar, no es un solar");
                }

                break;
            case "deshipotecar":
                if(palabras.length < 2)
                    throw new ArgumentoInvalido("Opción incorrecta en comando deshipotecar, usar 'deshipotecar <propiedad>'");

                propiedad = tablero.encontrar_casilla(palabras[1]);

                if(propiedad == null)
                    throw new OperacionProhibida("La propiedad no existe");

                if(propiedad.getDuenho() != JugadorActual())
                    throw new OperacionProhibida("No eres el dueño de esta propiedad por lo que no la puedes deshipotecar");

                if (propiedad instanceof PropiedadSolar solar) {
                    solar.deshipotecarCasilla();
                } else {
                    throw new OperacionProhibida("Esta casilla no se puede deshipotecar, no es un solar");
                }
                break;
            case "vender":
                if(palabras.length < 4)
                    throw new ArgumentoInvalido("Opción incorrecta en comando vender, usar 'vender <edificio> <propiedad> <cantidad>'");

                propiedad = tablero.encontrar_casilla(palabras[2]);
                int cantidad = Integer.parseInt(palabras[3]);

                if(propiedad == null)
                    throw new OperacionProhibida("La propiedad no existe");

                if (!(propiedad instanceof PropiedadSolar solar)) {
                    throw new OperacionProhibida("Solo se pueden vender edificios de solares.");
                }

                solar.venderEdificios(palabras[1], JugadorActual(), cantidad);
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
                consola.imprimir(tablero.toString());
                break;
            default:
                consola.imprimir("Comando invalido");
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
        consola.imprimir(sb);
    }

    private void listarEdificios() {

        StringBuilder sb = new StringBuilder();
        sb.append("{");

        for (ArrayList<Casilla> lado : tablero.getPosiciones()) {
            for (Casilla casilla : lado) {
                if(casilla.getTipo().equalsIgnoreCase("Solar") || casilla.getTipo().equalsIgnoreCase("Transporte") || casilla.getTipo().equalsIgnoreCase("Servicio")){
                    for(Edificio e: casilla.getEdificios()){
                        consola.imprimir(e.obtenerInformacion());
                    }
                }
            }
        }

        sb.append("}");
        consola.imprimir(sb.toString());
    }

    private void listarEdificiosGrupo(String colorGrupo){
        Grupo g = tablero.obtenerGrupoPorColor(colorGrupo);
        if(g == null){
            consola.imprimir("Grupo " + colorGrupo+ " no encontrado");
            return;
        }
        int[] niveles = {0, 0, 0, 0};

        for(Casilla c : g.getMiembros()){
            consola.imprimir(c.obtenerEdificiosString());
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

        consola.imprimir("Falta por construir: " + niveles[0] + " casas, " + niveles[1] + " hoteles, " + niveles[2] + " piscinas y " + niveles[3] + " pistas de deporte.");
    }

    //Crea un jugador con el formato: crear jugador <nombre> <avatar>
    private void crearJugador(String[] palabras) throws Excepcion {
        if(partidaEmpezada)
            throw new OperacionProhibida("La partida ya está empezada, no se pueden añadir nuevos jugadores.");

        if (palabras.length < 4)
            throw new ArgumentoInvalido("Comando crear incompleto. Uso: crear jugador <nombre> <avatar>");
        
        if (palabras[1].equals("jugador")) {
            String nombre = palabras[2];
            String avatarTipo = palabras[3];

            //Comprobamos que el avatar es válido
            if(!esAvatarValido(avatarTipo))
                throw new OperacionProhibida("El avatar seleccionado no existe. Elija uno entre: coche, sombrero, pelota y esfinge");
            //Crear jugador
            Jugador jugador = new Jugador(nombre, avatarTipo, tablero.obtenerCasillaSalida(), avatares);
            jugadores.add(jugador); //Añadir jugador a la lista de jugadores

            //Obtener el avatar del jugador y añadirlo a la lista de avatares
            Avatar av = jugador.getAvatar();
            avatares.add(av);

            //Colocamos avatar en la casilla de salida
            Casilla inicio = tablero.obtenerCasillaSalida();
            if (inicio != null){ //Comprobamos que esté en la casilla de salida
                inicio.anhadirAvatar(av);
            }

            //Mostramos resultado por consola
            consola.imprimir(jugador.informacionBasica());
        }
    }

    /*Método que realiza las acciones asociadas al comando 'describir jugador'.
     * Parámetro: comando introducido
     */
    private void descJugador(String[] partes) {
        String nombreBuscado = partes[2];
        for (Jugador j : jugadores) { //Recorremos la lista de jugadores de la partida
            String nombre = j.getNombre(); //Obtenemos el nombre del jugador actual
            if (nombre.equalsIgnoreCase(nombreBuscado)) { //Comprobamos ignorando mayúsculas o minúsculas
                consola.imprimir(j.toString()); //Mostramos la información del jugador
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
                consola.imprimir(av.toString());
                return;
            }
        }
        consola.imprimir("No existe el avatar con el id: " + ID);
    }

    /* Método que realiza las acciones asociadas al comando 'describir nombre_casilla'.
     * Parámetros: nombre de la casilla a describir.
     */
    private void descCasilla(String nombre) {
        Casilla casilla = tablero.encontrar_casilla(nombre); //Buscamos la casilla con el nombre indicado
        if(casilla == null) //Comprobamos si existe
            throw new ArgumentoInvalido("Casilla no encontrada");

        consola.imprimir(casilla.infoCasilla()); //Mostramos su informacion
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'lanzar dados'.
    private void lanzarDados(String comando) {
        Jugador jugadorActual = JugadorActual();
        if(tirado && !jugadorActual.getpuede_volver_tirar()){
            consola.imprimir("El jugador actual ya ha consumido sus tiradas este turno.");
            return;
        }
        int n1, n2;
        //Separa el comando en palabras
        String[] partes = comando.split(" ");

        if (partes.length == 3){ //Lanzar dados forzado
            String[] valores = partes[2].split("\\+"); //separa la cadena por el signo + y devuelve un array con ambos números
            if(valores.length!=2){
                consola.imprimir("Error analizando el comando lanzar dados forzado");
                return;
            }
            n1 = Integer.parseInt(valores[0]); //convierte el texto en un número entero
            n2 = Integer.parseInt(valores[1]);

            //Forzar los valores de los dados
            dado1.forzarValor(n1);
            dado2.forzarValor(n2);

            consola.imprimir("Se ha forzado el lanzamiento:" + dado1.getValor() + "," + dado2.getValor());
        }else if (partes.length == 2){ //Lanzar dados aleatoriamente
            n1 = dado1.hacerTirada();
            n2 = dado2.hacerTirada();

            consola.imprimir("Se han lanzado los dados: dado 1: " + n1 + ", dado 2: " + n2);
        }else{
            consola.imprimir("Comando inválido");
            return;
        }

        boolean doubles = dado1.getValor() == dado2.getValor();
        if(doubles){
            consola.imprimir("Se han sacado dobles !!");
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
                    consola.imprimir("Se han sacado dobles, el jugador actual sale de la carcel.");
                    jugadorActual.setEnCarcel(false);
                    jugadorActual.setTiradasCarcel(0);
                    avatarActual.moverAvatar(tablero.getPosiciones(), totalTirada);
                    jugadorActual.setpuede_volver_tirar(true);
                    tirado = false;
                }
            }
            if (lanzamientos >= 3) {
                consola.imprimir("Se han lanzado dobles 3 veces seguidas, el jugador entra en la carcel.");
                jugadorActual.encarcelar(tablero.getPosiciones());
                jugadorActual.setpuede_volver_tirar(false);
                tirado = true;
            }
        }
        else if (jugadorActual.getEnCarcel()) { // si no se han sacado dobles.
            tirado = true; //Marcamos que el jugador actual ya ha tirado para que no tire más veces de las que debería
            jugadorActual.setTiradasCarcel(jugadorActual.getTiradasCarcel() + 1);
            if (jugadorActual.getTiradasCarcel() >= 3) {
                consola.imprimir("Tercer turno en cárcel sin dobles. Debe pagar fianza.");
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
                        consola.imprimir(j.getNombre() + " cobra " + valor + "$ del bote del parking.");
                        c.sumarValor(-valor);

                        j.modificarEstadistica(Valor.premiosInversionesOBote, valor);
                        break;
                    case "carcel":
                        consola.imprimir(j.getNombre() + "está de visita en la carcel");
                        break;

                }
                break;
            case "suerte":
                Carta cars = tablero.obtenerCartaSuerte();
                consola.imprimir("Caes en surte y sacas una carta. Te ha tocado la carta " + cars.getNombre());
                cars.ejecutar(JugadorActual(), jugadores, tablero);
                break;
            case "caja":
                Carta car = tablero.obtenerCartaComunidad();
                consola.imprimir("Caes en comunidad y sacas una carta. Te ha tocado la carta " + car.getNombre());
                car.ejecutar(JugadorActual(), jugadores, tablero);
                break;
            case "impuesto":
                Casilla parking = tablero.encontrar_casilla("Parking");
                if (parking != null) {
                    float impuestoActual = c.getImpuesto();
                    parking.sumarValor(impuestoActual);
                    float boteActual = parking.getValor();
                    consola.imprimir("Se añaden " + impuestoActual + "€ al bote del Parking. Bote actual: " + boteActual + "€");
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
    private void comprar(String nombre) throws OperacionProhibida, DineroInsuficiente {
        Jugador jugadorActual = JugadorActual();
        Casilla casillaActual = jugadorActual.getCasilla();

        if(!(casillaActual instanceof CasillaPropiedad))
            throw new OperacionProhibida("La casilla que quieres comprar no es una propiedad adquirible.");

        if(!casillaActual.equals(tablero.encontrar_casilla(nombre)))
            throw new OperacionProhibida("El jugador actual no puede comprar esa casilla pues no está en esa.");

        ((CasillaPropiedad) casillaActual).comprarCasilla(jugadorActual, banca);
        consola.imprimir(JugadorActual().getNombre() + " ha comprado " + casillaActual.getNombre() + ". Fortuna actualizada: " + jugadorActual.getFortuna());
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'salir carcel'. 
    private void salirCarcel() {
        Jugador jugadorActual = JugadorActual();
        if(tirado){
            consola.imprimir("Ya has tirado, no puedes pagar la fianza de la carcel hasta tu proximo turno");
            return;
        }

        if (!jugadorActual.getEnCarcel()) {
            consola.imprimir("El jugador " + jugadorActual.getNombre() + " no está en la cárcel. Seleccione otra opción.");
            return;
        }

        if (jugadorActual.getFortuna() >= Valor.FIANZA_CARCEL) {
            jugadorActual.setFortuna(jugadorActual.getFortuna() - Valor.FIANZA_CARCEL);
            jugadorActual.setEnCarcel(false);
            jugadorActual.setTiradasCarcel(0);
            consola.imprimir(jugadorActual.getNombre() + " paga " + Valor.FIANZA_CARCEL + "€ y sale de la cárcel. Puede lanzar los dados en el siguiente turno.");

            jugadorActual.modificarEstadistica(Valor.pagoTasasEImpuestos, Valor.FIANZA_CARCEL);

            this.tirado = false;  //Para poder tirar una vez pagado salir-carcel

        } else {
            consola.imprimir("No tienes suficiente dinero para pagar la fianza.");
            if(jugadorActual.getTiradasCarcel() >= 3){
                bancarrotaJugador(JugadorActual());
            }
        }   
    }

    private void bancarrotaJugador(Jugador j){
        if(j == null) return;

        consola.imprimir("El jugador " + j.getNombre() + " ha caído en bancarrota. Se le va eliminar de la partida.");
        j.bancarrota(banca);
        avatares.remove(j.getAvatar());
        jugadores.remove(j);
        if(jugadores.size() <= 1){
            partidaAcabada = true;
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar enventa'.
    private void listarVenta() {
        consola.imprimir("Propiedades en venta:");
        boolean hayPropiedades = false;

        for (ArrayList<Casilla> lado : tablero.getPosiciones()) { //Recorremos todos los lados del tablero
            for (Casilla casilla : lado) { //Recorremos las casillas de cada lado
                if (casilla == null) continue;

                Jugador duenho = casilla.getDuenho();

                boolean esPropiedadVendible = casilla instanceof PropiedadSolar || casilla instanceof PropiedadServicio || casilla instanceof PropiedadTransporte;

                if (esPropiedadVendible) {
                    if (duenho == tablero.getBanca()) { //Si pertenece a la banca, está en venta
                        hayPropiedades = true;
                        consola.imprimir(obtenerInfoVenta(casilla));
                    }
                }
            }
        }
        if (!hayPropiedades) {
            consola.imprimir("No hay propiedades en venta");
        }
    }

    // MÉTODO AUXILIAR para reemplazar casEnVenta()
    private String obtenerInfoVenta(Casilla casilla) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n").append("nombre: ").append(casilla.getNombre()).append(",\n");

        switch (casilla) { //ESTE SWITCH LO HIZO EL INTELLIJ A PARTIR DE UN IF
            case PropiedadSolar solar -> {
                sb.append("tipo: solar,\n");
                if (solar.getGrupo() != null) {
                    sb.append("grupo: ").append(solar.getGrupo().getColorGrupo()).append(",\n");
                }
            }
            case PropiedadServicio propiedadServicio -> sb.append("tipo: servicio,\n");
            case PropiedadTransporte propiedadTransporte -> sb.append("tipo: transporte,\n");
            default -> {}
        }

        if (casilla instanceof CasillaPropiedad prop) {
            sb.append("valor: ").append(prop.getValor()).append("\n");
        }

        sb.append("}");
        return sb.toString();
    }

    // Método que realiza las acciones asociadas al comando 'listar jugadores'.
    private void listarJugadores() {
        consola.imprimir("Jugadores: \n");
        for (int i = 0; i < jugadores.size(); i++) {
            consola.imprimir("Jugador " + i + ": " + jugadores.get(i).toString());
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar avatares'.
    private void listarAvatares() {
        consola.imprimir("Avatares: ");
        for(Avatar av : this.avatares){
            consola.imprimir(av.toString());
        }
    }

    // Método que realiza las acciones asociadas al comando 'acabar turno'.
    private void acabarTurno() {
        if(!this.tirado ||!this.solvente){
            consola.imprimir("No se puede acabar el turno sin tirar o sin ser solvente");
            return;
        }

        if(JugadorActual().tienePagosPendientes()){
            if(JugadorActual().getFortuna() >= JugadorActual().obtenerTotalPendiente())
                JugadorActual().pagarPendientes();
            else {
                consola.imprimir("No se puede acabar el turno, tienes pagos pendientes. Vende o hipoteca. Si no puedes, usa el comando 'bancarrota' para declararte en bancarrota y salir de la partida.");
                return;
            }
        }

        this.turno++;
        this.tirado = false;
        this.lanzamientos = 0;
        consola.imprimir("El jugador actual es " + JugadorActual().getNombre());
    }

    private void estadJuego(){
        //COMPROBACIÓN DE QUE EMPEZÓ EL JUEGO
        if(!partidaEmpezada){
            consola.imprimir("La partida aún no ha comenzado, no hay estadísticas.");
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

        consola.imprimir(sb.toString());
    }

    private float calcularFortunaTotal(Jugador j) {
        float total = j.getFortuna();

        for (Casilla propiedad : j.getPropiedades()) {
            if (propiedad instanceof CasillaPropiedad prop) {
                total += prop.getValor();
            }

            //Verificar si es un solar (tiene edificios)
            if (propiedad instanceof PropiedadSolar solar) {
                for (Edificio e : solar.getEdificios()) {
                    total += e.getPrecio_compra();
                }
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

                consola.imprimir(sb.toString());
                break;
            }
        }
    }
}
