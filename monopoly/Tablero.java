package monopoly;

import partida.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;


public class Tablero {
    //Atributos.
    private ArrayList<ArrayList<CasillaAntiguaBORRAR>> posiciones; //Posiciones del tablero: se define como un arraylist de arraylists de casillas (uno por cada lado del tablero).
    private HashMap<String, Grupo> grupos; //Grupos del tablero, almacenados como un HashMap con clave String (será el color del grupo).
    private Jugador banca; //Un jugador que será la banca.
    static final private int longitudCasillaImprimida = 15;
    private ArrayList<Carta> cartasComunidad;
    private ArrayList<Carta> cartasSuerte;
    int indiceSuerte = 0;
    int indiceComunidad = 0;

    //Constructor: únicamente le pasamos el jugador banca (que se creará desde el menú).
    public Tablero(Jugador banca) {
        this.banca = banca;
        this.grupos = new HashMap<>();
        this.posiciones = new ArrayList<>();
        this.cartasComunidad = new ArrayList<>();
        this.cartasSuerte = new ArrayList<>();
        generarCasillas();
        insertarCartas();
    }

    public CasillaAntiguaBORRAR obtenerCasillaSalida(){
        return this.posiciones.getFirst().getFirst();
    }

    public CasillaAntiguaBORRAR obtenerCasillaCarcel(){ return this.posiciones.get(1).getFirst(); } // carcel es la primera casilla del lado oeste

    public ArrayList<ArrayList<CasillaAntiguaBORRAR>> getPosiciones(){
        return posiciones;
    }

    public Jugador getBanca() {
        return banca;
    }

    public CasillaAntiguaBORRAR obtenerCasillaPorNumero(int numero){
        return  posiciones.get(numero / 10).get(numero % 10);
    }

    public Grupo obtenerGrupoPorColor(String color){
        for(String c: grupos.keySet()){
            if(c.equals(color)){
                return grupos.get(c);
            }
        }
        return null;
    }

    public Carta obtenerCartaSuerte(){
        Carta c = cartasSuerte.get(indiceSuerte);
        indiceSuerte = (indiceSuerte + 1 ) % cartasSuerte.size();
        return c;
    }

    public Carta obtenerCartaComunidad(){
        Carta c = cartasComunidad.get(indiceComunidad);
        indiceComunidad = (indiceComunidad + 1 ) % cartasComunidad.size();
        return c;
    }

    //Método para crear todas las casillas del tablero. Formado a su vez por cuatro métodos (1/lado).
    private void generarCasillas() {
        this.insertarLadoSur();
        this.insertarLadoOeste();
        this.insertarLadoNorte();
        this.insertarLadoEste();
    }

    //Método para insertar las casillas del lado sur.
    private void insertarLadoSur() {
        CasillaAntiguaBORRAR salida = new CasillaAntiguaBORRAR("Salida", "especial", 0, this.banca);
        CasillaAntiguaBORRAR solar1 = new CasillaAntiguaBORRAR("Solar1", "solar", 1, 600000, this.banca);
        CasillaAntiguaBORRAR caja = new CasillaAntiguaBORRAR("Caja", "caja", 2, this.banca);
        CasillaAntiguaBORRAR solar2 = new CasillaAntiguaBORRAR("Solar2", "solar", 3, 600000, this.banca);
        CasillaAntiguaBORRAR imp1 = new CasillaAntiguaBORRAR("Imp1", 4, 200000, this.banca); // impuesto
        CasillaAntiguaBORRAR trans1 = new CasillaAntiguaBORRAR("Trans1", "transporte", 5, 2000000, this.banca);
        CasillaAntiguaBORRAR solar3 = new CasillaAntiguaBORRAR("Solar3", "solar", 6, 1000000, this.banca);
        CasillaAntiguaBORRAR suerte = new CasillaAntiguaBORRAR("Suerte", "suerte", 7, this.banca);
        CasillaAntiguaBORRAR solar4 = new CasillaAntiguaBORRAR("Solar4", "solar", 8, 1000000, this.banca);
        CasillaAntiguaBORRAR solar5 = new CasillaAntiguaBORRAR("Solar5", "solar", 9, 1200000, this.banca);

        solar1.anhadirPreciosAlquiler(20000f, 400000f, 2500000f, 500000f, 500000f);
        solar2.anhadirPreciosAlquiler(40000f, 800000f, 4500000f, 900000f, 900000f);
        solar3.anhadirPreciosAlquiler(60000f, 1000000f, 5500000f, 1100000f, 1100000f);
        solar4.anhadirPreciosAlquiler(60000f, 1000000f, 5500000f, 1100000f, 1100000f);
        solar5.anhadirPreciosAlquiler(80000f, 1250000f, 6000000f, 1200000f, 1200000f);

        Grupo g1 = new Grupo(solar1, solar2, "marron");
        Grupo g2 = new Grupo(solar3, solar4, solar5, "azul");
        grupos.put("marron", g1);
        grupos.put("azul", g2);

        ArrayList<CasillaAntiguaBORRAR> lado_sur =  new ArrayList<>(Arrays.asList(salida, solar1, caja, solar2, imp1, trans1, solar3, suerte, solar4, solar5));
        posiciones.add(lado_sur);
    }

    //Método para insertar las casillas del lado oeste.
    private void insertarLadoOeste() {
        CasillaAntiguaBORRAR carcel = new CasillaAntiguaBORRAR("Cárcel", "especial", 10, this.banca);
        CasillaAntiguaBORRAR solar6 = new CasillaAntiguaBORRAR("Solar6", "solar", 11, 1400000, this.banca);
        CasillaAntiguaBORRAR serv1 = new CasillaAntiguaBORRAR("Serv1", "servicio", 12, 1500000, this.banca);
        CasillaAntiguaBORRAR solar7 = new CasillaAntiguaBORRAR("Solar7", "solar", 13, 1400000, this.banca);
        CasillaAntiguaBORRAR solar8 = new CasillaAntiguaBORRAR("Solar8", "solar", 14, 1600000, this.banca);
        CasillaAntiguaBORRAR trans2 = new CasillaAntiguaBORRAR("Trans2", "transporte", 15, 2000000, this.banca);
        CasillaAntiguaBORRAR solar9 = new CasillaAntiguaBORRAR("Solar9", "solar", 16, 1800000, this.banca);
        CasillaAntiguaBORRAR solar10 = new CasillaAntiguaBORRAR("Solar10", "solar", 17, 1800000, this.banca);
        CasillaAntiguaBORRAR caja = new CasillaAntiguaBORRAR("Caja", "caja", 18, this.banca);
        CasillaAntiguaBORRAR solar11 = new CasillaAntiguaBORRAR("Solar11", "solar", 19, 2200000, this.banca);

        solar6.anhadirPreciosAlquiler(100000f, 1500000f, 7500000f, 1500000f, 1500000f);
        solar7.anhadirPreciosAlquiler(100000f, 1500000f, 7500000f, 1500000f, 1500000f);
        solar8.anhadirPreciosAlquiler(120000f, 1750000f, 9000000f, 1800000f, 1800000f);
        solar9.anhadirPreciosAlquiler(140000f, 1850000f, 9500000f, 1900000f, 1900000f);
        solar10.anhadirPreciosAlquiler(140000f, 1850000f, 9500000f, 1900000f, 1900000f);
        solar11.anhadirPreciosAlquiler(160000f, 2000000f, 10000000f, 2000000f, 2000000f);

        solar11.setHipoteca(1000000f); // este es el UNICO solar cuya hipoteca no es la mitad de su precio.

        Grupo g3 = new Grupo(solar6, solar7, solar8, "violeta");
        Grupo g4 = new Grupo(solar9, solar10, solar11,   "beis");
        grupos.put("violeta", g3);
        grupos.put("beis", g4);

        ArrayList<CasillaAntiguaBORRAR> lado_oeste =  new ArrayList<>(Arrays.asList(carcel, solar6, serv1, solar7, solar8, trans2, solar9, caja, solar10, solar11));
        posiciones.add(lado_oeste);
    }

    //Método para insertar las casillas del lado norte.
    private void insertarLadoNorte() {
        CasillaAntiguaBORRAR parking = new CasillaAntiguaBORRAR("Parking", "especial", 20, this.banca);
        CasillaAntiguaBORRAR solar12 = new CasillaAntiguaBORRAR("Solar12", "solar", 21, 2200000, this.banca);
        CasillaAntiguaBORRAR suerte = new CasillaAntiguaBORRAR("Suerte", "suerte", 22, this.banca);
        CasillaAntiguaBORRAR solar13 = new CasillaAntiguaBORRAR("Solar13", "solar", 23, 2200000, this.banca);
        CasillaAntiguaBORRAR solar14 = new CasillaAntiguaBORRAR("Solar14", "solar", 24, 2400000, this.banca);
        CasillaAntiguaBORRAR trans3 = new CasillaAntiguaBORRAR("Trans3", "transporte", 25, 2000000, this.banca);
        CasillaAntiguaBORRAR solar15 = new CasillaAntiguaBORRAR("Solar15", "solar", 26, 2600000, this.banca);
        CasillaAntiguaBORRAR solar16 = new CasillaAntiguaBORRAR("Solar16", "solar", 27, 2600000, this.banca);
        CasillaAntiguaBORRAR serv2 = new CasillaAntiguaBORRAR("Serv2", "servicio", 28, 1500000, this.banca);
        CasillaAntiguaBORRAR solar17 = new CasillaAntiguaBORRAR("Solar17", "solar", 29, 2800000, this.banca);

        solar12.anhadirPreciosAlquiler(180000f, 2200000f, 10500000f, 2100000f, 2100000f);
        solar13.anhadirPreciosAlquiler(180000f, 2200000f, 10500000f, 2100000f, 2100000f);
        solar14.anhadirPreciosAlquiler(200000f, 2325000f, 11000000f, 2200000f, 2200000f);
        solar15.anhadirPreciosAlquiler(220000f, 2450000f, 11500000f, 2300000f, 2300000f);
        solar16.anhadirPreciosAlquiler(220000f, 2450000f, 11500000f, 2300000f, 2300000f);
        solar17.anhadirPreciosAlquiler(240000f, 2600000f, 12000000f, 2400000f, 2400000f);

        Grupo g6 = new Grupo(solar12, solar13, solar14,"rojo");
        Grupo g7 = new Grupo(solar15, solar16, solar17,"amarillo");
        grupos.put("rojo", g6);
        grupos.put("amarillo", g7);

        ArrayList<CasillaAntiguaBORRAR> lado_norte =  new ArrayList<>(Arrays.asList(parking, solar12, suerte, solar13, solar14, trans3, solar15, solar16, serv2, solar17));
        posiciones.add(lado_norte);
    }

    //Método que inserta casillas del lado este.
    private void insertarLadoEste() {
        CasillaAntiguaBORRAR irCarcel = new CasillaAntiguaBORRAR("IrCarcel", "especial", 30, this.banca);
        CasillaAntiguaBORRAR solar18 = new CasillaAntiguaBORRAR("Solar18", "solar", 31, 3000000, this.banca);
        CasillaAntiguaBORRAR solar19 = new CasillaAntiguaBORRAR("Solar19", "solar", 32, 3000000, this.banca);
        CasillaAntiguaBORRAR caja = new CasillaAntiguaBORRAR("Caja", "caja", 33, this.banca);
        CasillaAntiguaBORRAR solar20 = new CasillaAntiguaBORRAR("Solar20", "solar", 34, 3200000, this.banca);
        CasillaAntiguaBORRAR trans4 = new CasillaAntiguaBORRAR("Trans4", "transporte", 35, 2000000, this.banca);
        CasillaAntiguaBORRAR suerte = new CasillaAntiguaBORRAR("Suerte", "suerte", 36, this.banca);
        CasillaAntiguaBORRAR solar21 = new CasillaAntiguaBORRAR("Solar21", "solar", 37, 3500000, this.banca);
        CasillaAntiguaBORRAR imp2 = new CasillaAntiguaBORRAR("Imp2", 38, 200000, this.banca);
        CasillaAntiguaBORRAR solar22 = new CasillaAntiguaBORRAR("Solar22", "solar", 39, 4000000, this.banca);

        solar18.anhadirPreciosAlquiler(260000f, 2750000f, 12750000f, 2550000f, 2550000f);
        solar19.anhadirPreciosAlquiler(260000f, 2750000f, 12750000f, 2550000f, 2550000f);
        solar20.anhadirPreciosAlquiler(280000f, 3000000f, 14000000f, 2800000f, 2800000f);
        solar21.anhadirPreciosAlquiler(350000f, 3250000f, 17000000f, 3400000f, 3400000f);
        solar22.anhadirPreciosAlquiler(500000f, 4250000f, 20000000f, 4000000f, 4000000f);

        Grupo g8 = new Grupo(solar18, solar19, solar20,"verde");
        Grupo g9 = new Grupo(solar21, solar22,"morado");
        grupos.put("verde", g8);
        grupos.put("morado", g9);

        ArrayList<CasillaAntiguaBORRAR> lado_este =  new ArrayList<>(Arrays.asList(irCarcel, solar18, solar19, caja, solar20, trans4, suerte, solar21, imp2, solar22));
        posiciones.add(lado_este);
    }

    public CasillaAntiguaBORRAR transporteMasCercano(int posicionActual) {
        for(int i = 1; i <= 40; i++) {
            CasillaAntiguaBORRAR c = obtenerCasillaPorNumero(Valor.MOD(posicionActual + i, 40));
            if(c.getTipo().equals("transporte")) {
                return c;
            }
        }
        return null; // nunca debería pasar
    }

    private void insertarCartas(){

        //Cartas suerte
        cartasSuerte.add(new CartaMover(1 , "Suerte 1", "Decides hacer un viaje de placer. Avanza hasta Solar19. Si pasas por la casilla de Salida, cobra 2.000.000€.", "suerte", encontrar_casilla("Solar19"), true, banca));
        cartasSuerte.add(new CartaCarcel(2,"Suerte 2", "Los acreedores te persiguen por impago. Ve a la Cárcel. Ve directamente sin pasar por la casilla de Salida y sin cobrar los 2.000.000€.", "suerte"));
        cartasSuerte.add(new CartaDinero(3, "Suerte 3", "¡Has ganado el bote de la lotería! Recibe 1.000.000€.", "suerte", 1000000));
        cartasSuerte.add(new CartaPagoJugadores(4, "Suerte 4", "Has sido elegido presidente de la junta directiva. Paga a cada jugador 250.000€.", "suerte", 250000 ));
        cartasSuerte.add(new CartaMover(5, "Suerte 5", "¡Hora punta de tráfico! Retrocede tres casillas.", "suerte", -3, false, banca));
        cartasSuerte.add(new CartaDinero(6, "Suerte 6", "Te multan por usar el móvil mientras conduces. Paga 150.000€. ", "suerte", 150000));
        cartasSuerte.add(new CartaMover(7, "Suerte 7", "Avanza hasta la casilla de transporte más cercana. Si no tiene dueño, puedes comprarla. Si tiene dueño paga al dueño el doble de la operación indicada.", "suerte",true, 2, banca));

        //Cartas comunidad
        cartasComunidad.add(new CartaDinero(1, "Comunidad 1", "Paga 500.000€ por un fin de semana en un balneario de 5 estrellas.", "comunidad", -500000));
        cartasComunidad.add(new CartaCarcel(2, "Comunidad 2", "Te investigan por fraude de identidad. Ve a la Cárcel. Ve directamente sin pasar por la casilla de Salida y sin cobrar los 2.000.000€.", "comunidad"));
        cartasComunidad.add(new CartaMover(3, "Comunidad 3", "Colócate en la casilla de Salida. Cobra 2.000.000€.", "comunidad", encontrar_casilla("Salida"), true, banca));
        cartasComunidad.add(new CartaDinero (4, "Comunidad 4", "Devolución de Hacienda. Cobra 500.000€.", "comunidad", 500000));
        cartasComunidad.add(new CartaMover(5, "Comunidad 5", "Retrocede hasta Solar1 para comprar antigüedades exóticas.", "comunidad", encontrar_casilla("Solar1"), false, banca));
        cartasComunidad.add(new CartaMover(6, "Comunidad 6", "Ve a Solar20 para disfrutar del San Fermín. Si pasas por la casilla de Salida, cobra 2.000.000€.", "comunidad", encontrar_casilla("Solar20"), true, banca));

    }

    // funcion para obtener el color de una casilla solar
    private String obtenerColorCasilla(CasillaAntiguaBORRAR c) {
        if (!c.getTipo().equalsIgnoreCase("solar")) return Valor.UWHITE;
        String color = c.getGrupo().getColorGrupo();
        return switch (color) {
            case "marron" -> Valor.UYELLOW;
            case "azul" -> Valor.UCYAN;
            case "violeta" -> Valor.UPURPLE;
            case "beis" -> Valor.UYELLOW;
            case "rojo" -> Valor.URED;
            case "amarillo" -> Valor.UYELLOW;
            case "verde" -> Valor.UGREEN;
            case "morado" -> Valor.UBLUE;
            default -> Valor.UWHITE;
        };

    };

    // funcion para obtener los avatares en una casilla
    private String obtenerAvataresEnCasilla(CasillaAntiguaBORRAR c){
        if (c.getAvatares() == null || c.getAvatares().isEmpty()) return "";
        StringBuilder a = new StringBuilder(" ");
        for (Avatar av : c.getAvatares()) a.append("&").append(av.getId()); // Asumiendo getId()
        return a.toString();
    }

    private String obtenerStringCasilla(CasillaAntiguaBORRAR c) {
        String casilla =
                c.getNombre() +
                obtenerAvataresEnCasilla(c);
        int longitud = casilla.length();


        return "|" + obtenerColorCasilla(c) + casilla + " ".repeat(longitudCasillaImprimida - longitud) + Valor.RESET;
    }

    //Para imprimir el tablero, modificamos el método toString().
    @Override
    public String toString() {

        {
            String caracter_vacio = String.valueOf(' ');
            int longitud_linea = 11 * (longitudCasillaImprimida + 1); //el +1 es por los '|'
            String linea__ = Valor.UWHITE + caracter_vacio.repeat(longitud_linea) + "\n";
            String linea__centro__ = caracter_vacio.repeat(((longitudCasillaImprimida + 1) * 9) - 1);
            String linea__centro__ultima = Valor.UWHITE + caracter_vacio.repeat(((longitudCasillaImprimida + 1) * 9) - 1);  // - 1 por el '|'

            StringBuilder sb = new StringBuilder();

            ArrayList<CasillaAntiguaBORRAR> sur = posiciones.get(0);
            ArrayList<CasillaAntiguaBORRAR> oeste = posiciones.get(1);
            ArrayList<CasillaAntiguaBORRAR> norte = posiciones.get(2);
            ArrayList<CasillaAntiguaBORRAR> este = posiciones.get(3);

            // primera linea (norte + irCarcel)
            sb.append("\n");
            sb.append(linea__);  //linea separadora horizontal
            for (CasillaAntiguaBORRAR c: norte) {
                String s = obtenerStringCasilla(c);
                sb.append(obtenerStringCasilla(c));
            }
            CasillaAntiguaBORRAR irCarcel = este.getFirst();
            sb.append(obtenerStringCasilla(irCarcel));
            sb.append("|\n");



            // este y oeste
            for (int i = 1; i <= 9; i++) {
                CasillaAntiguaBORRAR izquierda = oeste.get(oeste.size() - i);
                CasillaAntiguaBORRAR derecha = este.get(i);
                sb.append(obtenerStringCasilla(izquierda))
                        .append("|")
                        .append(i == 9 ? linea__centro__ultima : linea__centro__)
                        .append(obtenerStringCasilla(derecha))
                        .append("|\n");
            }

            // ultima linea (sur + Carcel)
            CasillaAntiguaBORRAR carcel = oeste.getFirst();
            sb.append(obtenerStringCasilla(carcel));
            for (CasillaAntiguaBORRAR c : sur.reversed()) {
                sb.append(obtenerStringCasilla(c));
            }
            sb.append("|\n");

            return sb.toString();
        }
    }
    
    //Método usado para buscar la casilla con el nombre pasado como argumento:
    public CasillaAntiguaBORRAR encontrar_casilla(String nombre){
        for(ArrayList<CasillaAntiguaBORRAR> lado : posiciones){
            for(CasillaAntiguaBORRAR casilla : lado){
                if(casilla.getNombre().equalsIgnoreCase(nombre)){
                    return casilla;
                }
            }
        }
        return null;
    }
}
