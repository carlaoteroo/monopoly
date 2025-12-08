package monopoly;

import java.util.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

import monopoly.cartas.Carta;
import monopoly.casillas.*;
import monopoly.edificios.Edificio;
import monopoly.exepciones.*;
import partida.*;

public class Juego implements Comando {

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
    private boolean partidaEmpezada = false;
    private boolean partidaAcabada = false;
    public static ConsolaNormal consola;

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


        consola.imprimir("Partida iniciada, usa el comando 'ayuda' para ver los comandos disponibles.");
        //LEER COMANDOS DE CONSOLA
        String comando;
        while (true) {
            if(partidaAcabada){
                consola.imprimir("La partida ha acabado porque solo queda 1 jugador.");
                break;
            }

            comando = consola.leer("Introduce un comando: ");
            consola.imprimir("Comando: " + comando);

            try {
                analizarComando(comando);
            } catch (Excepcion e) {
                consola.imprimir(e.getMessage());
            }
        }
    }

    /*Método que interpreta el comando introducido y toma la acción correspondiente.
     * Parámetro: cadena de caracteres (el comando).
     */
    private void analizarComando(String comando) throws Excepcion {
        String[] palabras = comando.toLowerCase().split(" "); //Dividir por palabras

        switch (palabras[0]) {
            case "comandos" -> leerComandosArchivo();
            case "ayuda" -> ayuda();
            case "crear" -> crearJugador(palabras);
            case "jugador" -> imprimirJugadorActual();
            case "lanzar" -> lanzarDados(comando);
            case "listar" -> listar(palabras);
            case "salir" -> salirCarcel(palabras);
            case "describir" -> describir(palabras);
            case "acabar" -> acabarTurno();
            case "comprar" -> comprar(palabras);
            case "edificar" -> edificar(palabras);
            case "hipotecar" -> hipotecar(palabras);
            case "deshipotecar" -> deshipotecar(palabras);
            case "vender" -> vender(palabras);
            case "estadisticas", "estadísticas" -> estadisticas(palabras);
            case "ver" -> verTablero();
            case "trato" -> proponerTrato(comando);
            case "aceptar" -> aceptarTrato(palabras);
            case "rechazar" -> rechazarTrato(palabras);
            case "eliminar" -> eliminarTrato(palabras);
            case "bancarrota" -> bancarrotaJugador(jugadorActual());
            default -> consola.imprimir("Comando invalido");
        }
    }

    //comandos de jugador
    //Crea un jugador con el formato: crear jugador <nombre> <avatar>
    public void crearJugador(String[] palabras) throws Excepcion {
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

    //Método que ejecuta todas las acciones relacionadas con el comando 'lanzar dados'.
    public void lanzarDados(String comando) throws Excepcion{
        if (jugadores.toArray().length < 2)
            throw new OperacionProhibida("Tienen que haber mínimo dos jugadores para empezar a jugar");
        partidaEmpezada = true;

        Jugador jugadorActual = jugadorActual();
        if(tirado && !jugadorActual.getpuede_volver_tirar()){
            consola.imprimir("El jugador actual ya ha consumido sus tiradas este turno.");
            return;
        }
        int n1, n2;
        //Separa el comando en palabras
        String[] partes = comando.split(" ");

        if (partes.length == 3){ //Lanzar dados forzado
            String[] valores = partes[2].split("\\+"); //Separa la cadena por el signo + y devuelve un array con ambos números
            if(valores.length!=2){
                consola.imprimir("Error analizando el comando lanzar dados forzado");
                return;
            }
            n1 = Integer.parseInt(valores[0]); //Convierte el texto en un número entero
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
            consola.imprimir(avatarActual.moverAvatar(tablero.getPosiciones(), totalTirada));
            jugadorActual.setpuede_volver_tirar(false);
        }

        if (!doubles && !jugadorActual.getEnCarcel()) {
            tirado = true;
            jugadorActual.setpuede_volver_tirar(false);
            lanzamientos = 0;
        }

        //Evaluamos la casilla donde cae el jugador
        Casilla casillaActual = jugadorActual.getCasilla();
        try {
            solvente = casillaActual.evaluarCasilla(jugadorActual, banca, totalTirada);
        }
        catch (NoSolvente e){
            consola.imprimir(e.getMessage());
            e.solucionar(jugadorActual());  //anhade pagos pendientes al jugador
        }
        catch (Excepcion e){
            consola.imprimir(e.getMessage());
            solvente = false;  //si ha habido un error es que no es solvente le jugador
        }

/*        if(!solvente){
            bancarrotaJugador(jugadorActual());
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
        else if (jugadorActual.getEnCarcel()) { //Si no se han sacado dobles.
            tirado = true; //Marcamos que el jugador actual ya ha tirado para que no tire más veces de las que debería
            jugadorActual.setTiradasCarcel(jugadorActual.getTiradasCarcel() + 1);
            if (jugadorActual.getTiradasCarcel() >= 3) {
                consola.imprimir("Tercer turno en cárcel sin dobles. Debe pagar fianza.");
            } else{
                jugadorActual.setpuede_volver_tirar(false);
            }
        }
        analizarCasilla();
        verTablero();
    }

    // Método que realiza las acciones asociadas al comando 'acabar turno'.
    public void acabarTurno() {
        if(!this.tirado){
            consola.imprimir("No se puede acabar el turno sin tirar");
            return;
        }

        if(jugadorActual().tienePagosPendientes()){
            if(jugadorActual().getFortuna() >= jugadorActual().obtenerTotalPendiente())
                consola.imprimir(jugadorActual().pagarPendientes());
            else {
                consola.imprimir("No se puede acabar el turno, tienes pagos pendientes. Vende o hipoteca. Si no puedes, usa el comando 'bancarrota' para declararte en bancarrota y salir de la partida.");
                return;
            }
        }

        this.turno++;
        this.tirado = false;
        this.lanzamientos = 0;
        this.solvente = true;

        consola.imprimir("El jugador actual es " + jugadorActual().getNombre());
        //MOSTRAR TRATOS AL NUEVO JUGADOR
        ArrayList<Trato> propuestos = jugadorActual().getTratosPropuestos();
        if (!propuestos.isEmpty()) {
            consola.imprimir("\n--- TRATOS PROPUESTOS ---\n");
            for (Trato t : propuestos) {
                consola.imprimir(t.mostrarTrato());
            }
        }
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'salir carcel'.
    public void salirCarcel(String[] palabras) throws Excepcion {
        if((palabras.length < 2) || !(palabras[1].equals("carcel") || palabras[1].equals("cárcel")))
            throw new ArgumentoInvalido("Opción incorrecta en comando salir, usar 'salir carcel'");

        Jugador jugadorActual = jugadorActual();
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
                jugadorActual.anhadirPagoPendiente(new Jugador.PagoPendiente(banca, Valor.FIANZA_CARCEL, Valor.cobroDeAlquileres, Valor.pagoTasasEImpuestos));
                //bancarrotaJugador(jugadorActual());  en vez de mandarlo a bancarrota, añadimos pago pendiente y asi puede hipotecar o lo que sea
            }
        }
    }

    //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //Comandos de propiedades
    /*Método que ejecuta todas las acciones realizadas con el comando 'comprar nombre_casilla'.
     * Parámetro: cadena de caracteres con el nombre de la casilla.
     */
    @Override
    public void comprar(String[] palabras) throws OperacionProhibida, DineroInsuficiente {
        if(palabras.length < 2)
            throw new ArgumentoInvalido("Opción incorrecta en comando comprar, usar 'comprar <casilla>'");

        String nombre = palabras[1];
        Jugador jugadorActual = jugadorActual();
        Casilla casillaActual = jugadorActual.getCasilla();

        if(!(casillaActual instanceof CasillaPropiedad))
            throw new OperacionProhibida("La casilla que quieres comprar no es una propiedad adquirible.");

        if(!casillaActual.equals(tablero.encontrar_casilla(nombre)))
            throw new OperacionProhibida("El jugador actual no puede comprar esa casilla pues no está en esa.");

        ((CasillaPropiedad) casillaActual).comprarCasilla(jugadorActual, banca);
        consola.imprimir(jugadorActual().getNombre() + " ha comprado " + casillaActual.getNombre() + ". Fortuna actualizada: " + jugadorActual.getFortuna());
    }

    @Override
    public void edificar(String[] palabras){
        if (palabras.length < 2)
            throw new ArgumentoInvalido("Opción incorrecta en comando edificar, usar 'edificar <edificio>'");

        if (jugadorActual().getCasilla() instanceof PropiedadSolar solarActual) {
            String msg = solarActual.edificarEdificios(palabras[1], jugadorActual());
            consola.imprimir(msg);
        } else {
            throw new OperacionProhibida("No se puede edificar aquí. Solo se puede edificar en solares.");
        }
    }

    @Override
    public void hipotecar(String[] palabras){
        if(palabras.length < 2)
            throw new ArgumentoInvalido("Opción incorrecta en comando hipotecar, usar 'hipotecar <propiedad>'");

        Casilla propiedad = tablero.encontrar_casilla(palabras[1]);

        if(propiedad == null)
            throw new OperacionProhibida("La propiedad no existe");

        if(propiedad.getDuenho() != jugadorActual())
            throw new OperacionProhibida("No eres el dueño de esta propiedad por lo que no la puedes hipotecar");

        if (propiedad instanceof PropiedadSolar solar) {
            solar.hipotecarCasilla();
            consola.imprimir(solar.getDuenho().getNombre() + " recibe " + solar.getHipoteca() + "€ por la hipoteca de " + solar.getNombre() + ". No puede recibir alquileres ni edificar en el grupo " + solar.getGrupo().getColorGrupo() + ".");

        } else {
            throw new OperacionProhibida("Esta casilla no se puede hipotecar, no es un solar");
        }

    }

    @Override
    public void deshipotecar(String[] palabras){
        if(palabras.length < 2)
            throw new ArgumentoInvalido("Opción incorrecta en comando deshipotecar, usar 'deshipotecar <propiedad>'");

        Casilla propiedad = tablero.encontrar_casilla(palabras[1]);

        if(propiedad == null)
            throw new OperacionProhibida("La propiedad no existe");

        if(propiedad.getDuenho() != jugadorActual())
            throw new OperacionProhibida("No eres el dueño de esta propiedad por lo que no la puedes deshipotecar");

        if (propiedad instanceof PropiedadSolar solar) {
            solar.deshipotecarCasilla();
            consola.imprimir(solar.getDuenho().getNombre() + " paga " + solar.getHipoteca() + "€ y adquiere de vuelta " + solar.getNombre() + ". Ahora puede recibir alquileres");
        } else {
            throw new OperacionProhibida("Esta casilla no se puede deshipotecar, no es un solar");
        }
    }

    @Override
    public void vender(String[] palabras){
        if(palabras.length < 4)
            throw new ArgumentoInvalido("Opción incorrecta en comando vender, usar 'vender <edificio> <propiedad> <cantidad>'");

        Casilla propiedad = tablero.encontrar_casilla(palabras[2]);
        int cantidad = Integer.parseInt(palabras[3]);

        if(propiedad == null)
            throw new OperacionProhibida("La propiedad no existe");

        if (!(propiedad instanceof PropiedadSolar solar)) {
            throw new OperacionProhibida("Solo se pueden vender edificios de solares.");
        }

        String msg = solar.venderEdificios(palabras[1], jugadorActual(), cantidad);
        consola.imprimir(msg);
    }

    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //Comandos de informacion
    // Método que realiza las acciones asociadas al comando 'listar jugadores'.
    @Override
    public void listar(String[] palabras){
        if(palabras.length < 2)
            throw new ArgumentoInvalido("Opción incorrecta en comando listar, usar 'jugadores', 'enventa' o 'tratos'");

        switch (palabras[1]) {
            case "jugadores" -> listarJugadores();
            case "enventa" -> listarVenta();
            case "avatares" -> listarAvatares();
            case "edificios" -> listarEdificios(palabras);
            case "tratos" -> listarTratos();
            default -> throw new ArgumentoInvalido("Opción incorrecta en comando listar, usar 'jugadores', 'enventa', 'edifcios' o 'edificios <color>'");
        }
    }

    @Override
    public void listarJugadores() {
        consola.imprimir("Jugadores: \n");
        for (int i = 0; i < jugadores.size(); i++) {
            consola.imprimir("Jugador " + i + ": " + jugadores.get(i).toString());
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar enventa'.
    @Override
    public void listarVenta() {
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

    @Override
    public void listarEdificios(String[] palabras) {
        //Listar edificios por Grupo
        if (palabras.length == 3){
            String colorGrupo =  palabras[2];
            Grupo g = tablero.obtenerGrupoPorColor(colorGrupo);
            if(g == null){
                consola.imprimir("Grupo " + colorGrupo+ " no encontrado");
                return;
            }
            int[] niveles = {0, 0, 0, 0};

            for(PropiedadSolar c : g.getMiembros()){
                consola.imprimir(c.obtenerEdificiosString());
                int nivel = c.getNivel();
                if(nivel > 0 && nivel < 3)
                    niveles[nivel + 1] += 1;
                else if (nivel == 0)
                    niveles[0] += 4 - c.getNumCasas();
                if(c.getNumCasas() == 4)
                    niveles[1]+= 1;
            }
            consola.imprimir("Falta por construir: " + niveles[0] + " casas, " + niveles[1] + " hoteles, " + niveles[2] + " piscinas y " + niveles[3] + " pistas de deporte.");
        }
        //Listar todos los edificios
        else {
            StringBuilder sb = new StringBuilder();
            sb.append("{");

            for (ArrayList<Casilla> lado : tablero.getPosiciones()) {
                for (Casilla casilla : lado) {
                    if (casilla instanceof PropiedadSolar solar) {
                        for (Edificio e : solar.getEdificios()) {
                            consola.imprimir(e.obtenerInformacion());
                        }
                    }
                }
            }

            sb.append("}");
            consola.imprimir(sb.toString());
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar avatares'.
    @Override
    public void listarAvatares() {
        consola.imprimir("Avatares: ");
        for(Avatar av : this.avatares){
            consola.imprimir(av.toString());
        }
    }

    //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //Comandos de descripcion
    @Override
    public void describir(String[] palabras) throws Excepcion{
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
    }

    @Override
    /*Método que realiza las acciones asociadas al comando 'describir jugador'.
     * Parámetro: comando introducido
     */
    public void descJugador(String[] partes) {
        String nombreBuscado = partes[2];
        for (Jugador j : jugadores) { //Recorremos la lista de jugadores de la partida
            String nombre = j.getNombre(); //Obtenemos el nombre del jugador actual
            if (nombre.equalsIgnoreCase(nombreBuscado)) { //Comprobamos ignorando mayúsculas o minúsculas
                consola.imprimir(j.toString()); //Mostramos la información del jugador
                return;
            }
        }
        throw new ArgumentoInvalido("No existe el jugador " + nombreBuscado);
    }

    /* Método que realiza las acciones asociadas al comando 'describir nombre_casilla'.
     * Parámetros: nombre de la casilla a describir.
     */
    @Override
    public void descCasilla(String nombre) {
        Casilla casilla = tablero.encontrar_casilla(nombre); //Buscamos la casilla con el nombre indicado
        if(casilla == null) //Comprobamos si existe
            throw new ArgumentoInvalido("Casilla no encontrada");

        consola.imprimir(casilla.infoCasilla()); //Mostramos su informacion
    }

    /*Método que realiza las acciones asociadas al comando 'describir avatar'.
     * Parámetro: id del avatar a describir.
     */
    @Override
    public void descAvatar(String ID) {
        for(Avatar av: avatares){
            if(av.getId().equals(ID)){
                consola.imprimir(av.toString());
                return;
            }
        }
        throw new ArgumentoInvalido("No existe el avatar con el id: " + ID);
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //Comandos de estadisticas
    @Override
    public void estadisticas(String[] palabras){
        if(palabras.length==1){
            estadisticasPartida(); //Mostrar las estadísticas del juego
        } else{
            estadisticasJugador(palabras); //Mostrar las estadísticas del jugador
        }
    }

    @Override
    public void estadisticasPartida(){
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
                float rentabilidad = 0;

                if (propiedad instanceof CasillaPropiedad prop) {
                    rentabilidad = prop.getRentabilidadAcumulada();
                }

                //Casilla más rentable individual
                if (rentabilidad > maxRentabilidad) {
                    maxRentabilidad = rentabilidad;
                    casillaMasRentable = propiedad.getNombre();
                }

                //Sumar al grupo si es solar
                if (propiedad instanceof PropiedadSolar solar) {
                    if (solar.getGrupo() != null) {
                        String colorGrupo = solar.getGrupo().getColorGrupo();
                        float rentabilidadActual = rentabilidadGrupos.getOrDefault(colorGrupo, 0f);
                        float nuevaRentabilidad = rentabilidadActual + rentabilidad;
                        rentabilidadGrupos.put(colorGrupo, nuevaRentabilidad);

                        //Actualizar grupo más rentable
                        if (nuevaRentabilidad > maxRentabilidadGrupo) {
                            maxRentabilidadGrupo = nuevaRentabilidad;
                            grupoMasRentable = colorGrupo;
                        }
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

    @Override
    public void estadisticasJugador(String[] partes){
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

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //Comandos del tablero
    @Override
    public void verTablero(){
        consola.imprimir(tablero.toString());
    }

    @Override
    public void imprimirJugadorActual(){
        consola.imprimir("El jugador actual es: " + jugadorActual().getNombre());
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //Comando de ayuda
    @Override
    public void ayuda(){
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
                "listar tratos: lista los tratos propuestos al jugador actual\n" +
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
                "trato <jugador>: cambiar(<propiedad/dinero>, <propiedad/dinero>): propone un trato\n" +
                "aceptar <id_trato>: acepta un trato propuesto\n" +
                "rechazar <id_trato>: rechaza un trato propuesto\n" +
                "eliminar <id_trato>: elimina un trato que has propuesto\n" +
                "estadísticas: muestra las estadísticas del juego \n" +
                "estadísticas <nombre_jugador> \n" +
                "ver: imprime el tablero \n"+
                "bancarrota: declarate en bancarrota y abandona la partida";
                //AÑADIR TRATOS
        consola.imprimir(sb);
    }

    //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //Comando de archivo
    @Override
    public void leerComandosArchivo(){
        File archivo = new File("./" + nombre_archivo); //Definimos el archivo
        Scanner leerarchivo;
        try {
            leerarchivo = new Scanner(archivo); //Abre el archivo
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e); //Si no funciona da error
        }
        while(leerarchivo.hasNextLine()) {
            String texto = leerarchivo.nextLine(); //lee archivo
            try {
                analizarComando(texto); //Se realizan los comandos dados
                 }
            catch (NoSolvente e){
                consola.imprimir(e.getMessage());
                e.solucionar(jugadorActual());  //anhade pagos pendientes al jugador
            }
            catch(Excepcion e){
            consola.imprimir(e.getMessage());  //catcheamos aqui la expresion para que siga leyendo todos los msgs
        }

      }
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //Funciones auxiliares

    private boolean esAvatarValido(String avatar) {

        return Arrays.asList(Avatar.tipos_validos).contains(avatar);
    }

    private void analizarCasilla(){
        Jugador j = jugadorActual();
        Casilla c = j.getCasilla();

        if (c instanceof AccionParking parking) {
            float bote = parking.getBote();
            if (bote > 0) {
                j.sumarFortuna(bote);
                consola.imprimir(j.getNombre() + " cobra " + bote + "$ del bote del parking.");
                parking.vaciarBote();
                j.modificarEstadistica(Valor.premiosInversionesOBote, bote);
            } else {
                consola.imprimir("El parking está vacío. No hay bote para cobrar.");
            }
        }
        else if (c instanceof CasillaEspecial) {
            switch(c.getNombre().toLowerCase()) {
                case "ircarcel":
                    j.encarcelar(tablero.getPosiciones());
                    consola.imprimir(jugadorActual().getNombre() + " ha entrado en la carcel.");

                    break;
                case "cárcel":
                case "carcel":
                    consola.imprimir(j.getNombre() + " está de visita en la cárcel");
                    break;
            }
        }
        else if (c instanceof AccionSuerte) {
            Carta cars = tablero.obtenerCartaSuerte();
            consola.imprimir("Caes en suerte y sacas una carta. Te ha tocado la carta " + cars.getNombre());
            consola.imprimir(cars.getDescripcion());
            cars.ejecutar(j, jugadores, tablero);
        }
        else if (c instanceof AccionComunidad) {
            Carta carc = tablero.obtenerCartaComunidad();
            consola.imprimir("Caes en comunidad y sacas una carta. Te ha tocado la carta " + carc.getNombre());
            consola.imprimir(carc.getDescripcion());
            carc.ejecutar(j, jugadores, tablero);
        }
        else if (c instanceof CasillaImpuesto impuestoCasilla) {
            float impuestoActual = impuestoCasilla.getImpuesto();

            //Buscar el parking
            Casilla parking = tablero.encontrar_casilla("Parking");
            if (parking instanceof AccionParking accionParking) {
                accionParking.añadirAlBote(impuestoActual);
                float boteActual = accionParking.getBote();
                consola.imprimir("Se añaden " + impuestoActual + "€ al bote del Parking. Bote actual: " + boteActual + "€");
            }
        }
    }

    //Elimina a un jugador de la partida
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

    //Obtiene el jugador que tiene el turno
    public Jugador jugadorActual(){
        return jugadores.get(turno % jugadores.toArray().length);
    }

    private void proponerTrato(String comando) throws Excepcion {
        String[] partes = comando.toLowerCase().split(":");
        if (partes.length != 2) {
            throw new ArgumentoInvalido("Formato incorrecto. Uso: trato <jugador>: cambiar(<ofrece>, <recibe>)");
        }

        //Obtener jugador destino
        String parteTrato = partes[0].trim(); //.trim() elimina los espacios en blanco al principio y al final de una cadena
        String[] partesTrato = parteTrato.split(" ");
        if (partesTrato.length != 2) {
            throw new ArgumentoInvalido("Debe especificar un jugador: trato <jugador>");
        }

        String nombreDestino = partesTrato[1].trim();
        Jugador jugadorPropone = jugadorActual();
        Jugador jugadorRecibe = null;

        for (Jugador j : jugadores) {
            if (j.getNombre().equalsIgnoreCase(nombreDestino)) {
                jugadorRecibe = j;
                break;
            }
        }

        if (jugadorRecibe == null) {
            throw new Excepcion("No existe el jugador " + nombreDestino + ".");
        }
        if (jugadorRecibe.equals(jugadorPropone)) {
            throw new ArgumentoInvalido("No puedes proponerte trato a ti mismo.");
        }

        //Ver la oferta "cambiar(<ofrece>, <recibe>)"
        String accion = partes[1].trim();
        if (!accion.toLowerCase().startsWith("cambiar")) {
            throw new ArgumentoInvalido("Solo se admiten tratos de tipo cambiar.");
        }

        //Extraer contenido entre paréntesis
        int inicioParentesis = accion.indexOf("(");
        int finParentesis = accion.lastIndexOf(")");
        if (inicioParentesis == -1 || finParentesis == -1) {
            throw new ArgumentoInvalido("Formato incorrecto. Uso: cambiar(<ofrece>, <recibe>)");
        }

        String contenido = accion.substring(inicioParentesis + 1, finParentesis).trim();
        if (contenido.isEmpty()) {
            throw new ArgumentoInvalido("El trato no contiene datos.");
        }

        //Separar por la coma principal
        String[] partesContenido = contenido.split(",");
        if (partesContenido.length < 2) {
            throw new ArgumentoInvalido("Formato: cambiar(<ofrece>, <recibe>)");
        }

        String strOfrece = partesContenido[0].trim();
        String strRecibe = partesContenido[1].trim();

        //Ver lo que se ofrece (puede ser: "propiedad", "dinero", o "propiedad y dinero")
        String propOfrece = null;
        Float dineroOfrece = null;

        if (strOfrece.contains(" y ")) {
            String[] subpartes = strOfrece.split(" y ");
            if (subpartes.length != 2) {
                throw new ArgumentoInvalido("Formato incorrecto en: " + strOfrece);
            }

            //Determinar cuál es propiedad y cuál es dinero
            String parte1 = subpartes[0].trim();
            String parte2 = subpartes[1].trim();

            if (esNumero(parte1)) {
                dineroOfrece = Float.parseFloat(parte1);
                propOfrece = parte2;
            } else if (esNumero(parte2)) {
                dineroOfrece = Float.parseFloat(parte2);
                propOfrece = parte1;
            } else {
                throw new ArgumentoInvalido("Una parte debe ser un número: " + strOfrece);
            }
        } else {
            //Solo un elemento
            if (esNumero(strOfrece)) {
                dineroOfrece = Float.parseFloat(strOfrece);
            } else {
                propOfrece = strOfrece;
            }
        }

        //Ver lo que ser recibe
        String propRecibe = null;
        Float dineroRecibe = null;

        if (strRecibe.contains(" y ")) {
            String[] subpartes = strRecibe.split(" y ");
            if (subpartes.length != 2) {
                throw new ArgumentoInvalido("Formato incorrecto en: " + strRecibe);
            }

            String parte1 = subpartes[0].trim();
            String parte2 = subpartes[1].trim();

            if (esNumero(parte1)) {
                dineroRecibe = Float.parseFloat(parte1);
                propRecibe = parte2;
            } else if (esNumero(parte2)) {
                dineroRecibe = Float.parseFloat(parte2);
                propRecibe = parte1;
            } else {
                throw new ArgumentoInvalido("Una parte debe ser un número: " + strRecibe);
            }
        } else {
            if (esNumero(strRecibe)) {
                dineroRecibe = Float.parseFloat(strRecibe);
            } else {
                propRecibe = strRecibe;
            }
        }

        //Validar y obtener propiedades
        Casilla propiedadOfrecida = null;
        if (propOfrece != null) {
            propiedadOfrecida = tablero.encontrar_casilla(propOfrece);
            if (propiedadOfrecida == null) {
                throw new OperacionProhibida("La propiedad " + propOfrece + " no existe.");
            }
            if (propiedadOfrecida.getDuenho() != jugadorPropone) {
                throw new OperacionProhibida("No posees " + propiedadOfrecida.getNombre() + ".");
            }
        }

        Casilla propiedadRecibida = null;
        if (propRecibe != null) {
            propiedadRecibida = tablero.encontrar_casilla(propRecibe);
            if (propiedadRecibida == null) {
                throw new OperacionProhibida("La propiedad " + propRecibe + " no existe.");
            }
            if (propiedadRecibida.getDuenho() != jugadorRecibe) {
                throw new OperacionProhibida(propiedadRecibida.getNombre() + " no pertenece a " + jugadorRecibe.getNombre() + ".");
            }
        }

        //Validar dinero
        if (dineroOfrece != null && jugadorPropone.getFortuna() < dineroOfrece) {
            throw new OperacionProhibida("No tienes suficiente dinero para ofrecer " + dineroOfrece + "€.");
        }

        if (dineroRecibe != null && jugadorRecibe.getFortuna() < dineroRecibe) {
            throw new OperacionProhibida(jugadorRecibe.getNombre() + " no tiene suficiente dinero para ofrecer " + dineroRecibe + "€.");
        }

        //Crear trato
        Trato trato = new Trato(jugadorPropone, jugadorRecibe, propiedadOfrecida, propiedadRecibida, dineroOfrece, dineroRecibe);
        jugadorRecibe.agregarTratoPropuesto(trato);

        consola.imprimir(trato.mostrarTrato());
    }

    //Método auxiliar para verificar si es número
    private boolean esNumero(String str) {
        try {
            Float.parseFloat(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void ejecutarTrato(Trato trato) throws OperacionProhibida {
        Jugador jugadorPropone = trato.getJugadorPropone();
        Jugador jugadorRecibe = trato.getJugadorRecibe();

        //Verificar que sigue siendo válido
        if (trato.getPropiedadOfrecida() != null && trato.getPropiedadOfrecida().getDuenho() != jugadorPropone) {
            throw new OperacionProhibida(jugadorPropone.getNombre() + " ya no posee " + trato.getPropiedadOfrecida().getNombre());
        }

        if (trato.getPropiedadRecibida() != null && trato.getPropiedadRecibida().getDuenho() != jugadorRecibe) {
            throw new OperacionProhibida(jugadorRecibe.getNombre() + " ya no posee " + trato.getPropiedadRecibida().getNombre());
        }

        //Verificar dinero
        if (trato.getDineroOfrece() != null && jugadorPropone.getFortuna() < trato.getDineroOfrece()) {
            throw new OperacionProhibida(jugadorPropone.getNombre() + " no dispone de " + trato.getDineroOfrece() + "€.");
        }

        if (trato.getDineroRecibe() != null && jugadorRecibe.getFortuna() < trato.getDineroRecibe()) {
            throw new OperacionProhibida(jugadorRecibe.getNombre() + " no dispone de " + trato.getDineroRecibe() + "€.");
        }

        //EJECUTAR INTERCAMBIO
        //Transferir propiedades
        if (trato.getPropiedadOfrecida() != null) {
            trato.getPropiedadOfrecida().setDuenho(jugadorRecibe);
            jugadorPropone.eliminarPropiedad(trato.getPropiedadOfrecida());
            jugadorRecibe.anhadirPropiedad(trato.getPropiedadOfrecida());
        }

        if (trato.getPropiedadRecibida() != null) {
            trato.getPropiedadRecibida().setDuenho(jugadorPropone);
            jugadorRecibe.eliminarPropiedad(trato.getPropiedadRecibida());
            jugadorPropone.anhadirPropiedad(trato.getPropiedadRecibida());
        }

        //Transferir dinero
        if (trato.getDineroOfrece() != null) {
            jugadorPropone.sumarFortuna(-trato.getDineroOfrece());
            jugadorRecibe.sumarFortuna(trato.getDineroOfrece());
        }

        if (trato.getDineroRecibe() != null) {
            jugadorRecibe.sumarFortuna(-trato.getDineroRecibe());
            jugadorPropone.sumarFortuna(trato.getDineroRecibe());
        }
    }

    public void aceptarTrato(String[] palabras) {
        if (palabras.length < 2) {
            throw new ArgumentoInvalido("Uso: aceptar <id_trato>");
        }

        String idTrato = palabras[1].trim();
        Jugador actual = jugadorActual();
        ArrayList<Trato> propuestos = actual.getTratosPropuestos();

        //Buscar trato por ID
        Trato trato = null;
        for (Trato t : propuestos) {
            if (t.getId().equalsIgnoreCase(idTrato)) {
                trato = t;
                break;
            }
        }

        if (trato == null) {
            throw new ArgumentoInvalido("No tienes ningún trato con ID " + idTrato + ".");
        }

        try {
            ejecutarTrato(trato);
            //Eliminar de la lista del receptor (ya aceptado)
            propuestos.remove(trato);

            consola.imprimir("Se ha aceptado el siguiente trato con " + trato.getJugadorPropone().getNombre() + ": le doy " +
                    (trato.getPropiedadRecibida() != null ? trato.getPropiedadRecibida().getNombre() + " " : "") +
                    (trato.getDineroRecibe() != null ? trato.getDineroRecibe() + "€ " : "") +
                    "y " + trato.getJugadorPropone().getNombre() + " me da " +
                    (trato.getPropiedadOfrecida() != null ? trato.getPropiedadOfrecida().getNombre() + " " : "") +
                    (trato.getDineroOfrece() != null ? trato.getDineroOfrece() + "€" : ""));
        } catch (OperacionProhibida e) {
            consola.imprimir("El trato no puede ser aceptado: " + e.getMessage());
        }
    }

    public void rechazarTrato(String[] palabras) {
        if (palabras.length < 2) {
            throw new ArgumentoInvalido("Uso: rechazar <id_trato>");
        }

        String idTrato = palabras[1].trim();
        Jugador actual = jugadorActual();
        ArrayList<Trato> propuestos = actual.getTratosPropuestos();

        //Buscar trato por ID
        Trato trato = null;
        for (Trato t : propuestos) {
            if (t.getId().equalsIgnoreCase(idTrato)) {
                trato = t;
                break;
            }
        }

        if (trato == null) {
            throw new ArgumentoInvalido("No tienes ningún trato con ID " + idTrato + ".");
        }

        propuestos.remove(trato);
        consola.imprimir("Trato " + idTrato + " rechazado.");
    }

    public void eliminarTrato(String[] palabras) {
        if (palabras.length < 2) {
            throw new ArgumentoInvalido("Uso: eliminar <id_trato>");
        }

        String idTrato = palabras[1].trim();
        Jugador actual = jugadorActual();
        boolean encontrado = false;

        //Buscar en todos los jugadores tratos propuestos por el actual
        for (Jugador j : jugadores) {
            if (!j.equals(actual)) {
                ArrayList<Trato> propuestos = j.getTratosPropuestos();
                for (Trato t : propuestos) {
                    if (t.getId().equalsIgnoreCase(idTrato) && t.getJugadorPropone().equals(actual)) {
                        //Eliminar trato de la lista del otro jugador
                        propuestos.remove(t);
                        consola.imprimir("Se ha eliminado el " + idTrato + ".");
                        encontrado = true;
                        break;
                    }
                }
            }
            if (encontrado) break;
        }

        if (!encontrado) {
            throw new ArgumentoInvalido("No puedes eliminar el trato " + idTrato + ". Solo puedes eliminar tratos que hayas propuesto y no hayan sido aceptados.");
        }
    }

    public void listarTratos() {
        Jugador actual = jugadorActual();
        ArrayList<Trato> propuestos = actual.getTratosPropuestos();

        if (propuestos.isEmpty()) {
            consola.imprimir("{}");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < propuestos.size(); i++) {
            Trato t = propuestos.get(i);
            sb.append(t.imprimirTratos());
            if (i < propuestos.size() - 1) {
                sb.append(",\n");
            }
        }

        consola.imprimir(sb.toString());
    }
}
