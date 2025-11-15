package monopoly;

import partida.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;


public class Tablero {
    //Atributos.
    private ArrayList<ArrayList<Casilla>> posiciones; //Posiciones del tablero: se define como un arraylist de arraylists de casillas (uno por cada lado del tablero).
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
    }

    public Casilla obtenerCasillaSalida(){
        return this.posiciones.getFirst().getFirst();
    }

    public Casilla obtenerCasillaCarcel(){ return this.posiciones.get(1).getFirst(); } // carcel es la primera casilla del lado oeste

    public ArrayList<ArrayList<Casilla>> getPosiciones(){
        return posiciones;
    }

    public Jugador getBanca() {
        return banca;
    }

    public Casilla obtenerCasillaPorNumero(int numero){
        return  posiciones.get((numero - 1) / 10).get((numero - 1) % 10); // los -1 son porque las casillas empiezan en 1 y las listas en 0
    }

    private int bote;  // Dinero acumulado en el Parking

    public void sumarBote(int cantidad) {
        bote += cantidad;
    }

    public int getBote() {
        return bote;
    }

    public void vaciarBote() {
        bote = 0;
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
        indiceSuerte = (indiceSuerte + 1 ) % cartasSuerte.size();
        return cartasSuerte.get(indiceSuerte);
    }

    public Carta obtenerCartaComunidad(){
        indiceComunidad = (indiceComunidad + 1 ) % cartasComunidad.size();
        return cartasComunidad.get(indiceComunidad);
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
        Casilla salida = new Casilla("Salida", "especial", 1, this.banca);
        Casilla solar1 = new Casilla("Solar1", "solar", 2, 600000, this.banca);
        Casilla caja = new Casilla("Caja", "caja", 3, this.banca);
        Casilla solar2 = new Casilla("Solar2", "solar", 4, 600000, this.banca);
        Casilla imp1 = new Casilla("Imp1", 5, 200000, this.banca); // impuesto
        Casilla trans1 = new Casilla("Trans1", "transporte", 6, 2000000, this.banca);
        Casilla solar3 = new Casilla("Solar3", "solar", 7, 1000000, this.banca);
        Casilla suerte = new Casilla("Suerte", "suerte", 8, this.banca);
        Casilla solar4 = new Casilla("Solar4", "solar", 9, 1000000, this.banca);
        Casilla solar5 = new Casilla("Solar5", "solar", 10, 1200000, this.banca);

        solar1.anhadirPreciosAlquiler(20000f, 400000f, 2500000f, 500000f, 500000f);
        solar2.anhadirPreciosAlquiler(40000f, 800000f, 4500000f, 900000f, 900000f);
        solar3.anhadirPreciosAlquiler(60000f, 1000000f, 5500000f, 1100000f, 1100000f);
        solar4.anhadirPreciosAlquiler(60000f, 1000000f, 5500000f, 1100000f, 1100000f);
        solar5.anhadirPreciosAlquiler(80000f, 1250000f, 6000000f, 1200000f, 1200000f);

        Grupo g1 = new Grupo(solar1, solar2, "marron");
        Grupo g2 = new Grupo(solar3, solar4, solar5, "azul");
        grupos.put("marron", g1);
        grupos.put("azul", g2);

        ArrayList<Casilla> lado_sur =  new ArrayList<>(Arrays.asList(salida, solar1, caja, solar2, imp1, trans1, solar3, suerte, solar4, solar5));
        posiciones.add(lado_sur);
    }

    //Método para insertar las casillas del lado oeste.
    private void insertarLadoOeste() {
        Casilla carcel = new Casilla("Cárcel", "especial", 11, this.banca);
        Casilla solar6 = new Casilla("Solar6", "solar", 12, 1400000, this.banca);
        Casilla serv1 = new Casilla("Serv1", "servicio", 13, 1500000, this.banca);
        Casilla solar7 = new Casilla("Solar7", "solar", 14, 1400000, this.banca);
        Casilla solar8 = new Casilla("Solar8", "solar", 15, 1600000, this.banca);
        Casilla trans2 = new Casilla("Trans2", "transporte", 16, 2000000, this.banca);
        Casilla solar9 = new Casilla("Solar9", "solar", 17, 1800000, this.banca);
        Casilla solar10 = new Casilla("Solar10", "solar", 18, 1800000, this.banca);
        Casilla caja = new Casilla("Caja", "caja", 19, this.banca);
        Casilla solar11 = new Casilla("Solar11", "solar", 20, 2200000, this.banca);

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

        ArrayList<Casilla> lado_oeste =  new ArrayList<>(Arrays.asList(carcel, solar6, serv1, solar7, solar8, trans2, solar9, caja, solar10, solar11));
        posiciones.add(lado_oeste);
    }

    //Método para insertar las casillas del lado norte.
    private void insertarLadoNorte() {
        Casilla parking = new Casilla("Parking", "especial", 21, this.banca);
        Casilla solar12 = new Casilla("Solar12", "solar", 22, 2200000, this.banca);
        Casilla suerte = new Casilla("Suerte", "suerte", 23, this.banca);
        Casilla solar13 = new Casilla("Solar13", "solar", 24, 2200000, this.banca);
        Casilla solar14 = new Casilla("Solar14", "solar", 25, 2400000, this.banca);
        Casilla trans3 = new Casilla("Trans3", "transporte", 26, 2000000, this.banca);
        Casilla solar15 = new Casilla("Solar15", "solar", 27, 2600000, this.banca);
        Casilla solar16 = new Casilla("Solar16", "solar", 28, 2600000, this.banca);
        Casilla serv2 = new Casilla("Serv2", "servicio", 29, 1500000, this.banca);
        Casilla solar17 = new Casilla("Solar17", "solar", 30, 2800000, this.banca);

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

        ArrayList<Casilla> lado_norte =  new ArrayList<>(Arrays.asList(parking, solar12, suerte, solar13, solar14, trans3, solar15, solar16, serv2, solar17));
        posiciones.add(lado_norte);
    }

    //Método que inserta casillas del lado este.
    private void insertarLadoEste() {
        Casilla irCarcel = new Casilla("IrCarcel", "especial", 31, this.banca);
        Casilla solar18 = new Casilla("Solar18", "solar", 32, 3000000, this.banca);
        Casilla solar19 = new Casilla("Solar19", "solar", 33, 3000000, this.banca);
        Casilla caja = new Casilla("Caja", "caja", 34, this.banca);
        Casilla solar20 = new Casilla("Solar20", "solar", 35, 3200000, this.banca);
        Casilla trans4 = new Casilla("Trans4", "transporte", 36, 2000000, this.banca);
        Casilla suerte = new Casilla("Suerte", "suerte", 37, this.banca);
        Casilla solar21 = new Casilla("Solar21", "solar", 38, 3500000, this.banca);
        Casilla imp2 = new Casilla("Imp2", 39, 200000, this.banca);
        Casilla solar22 = new Casilla("Solar22", "solar", 40, 4000000, this.banca);

        solar18.anhadirPreciosAlquiler(260000f, 2750000f, 12750000f, 2550000f, 2550000f);
        solar19.anhadirPreciosAlquiler(260000f, 2750000f, 12750000f, 2550000f, 2550000f);
        solar20.anhadirPreciosAlquiler(280000f, 3000000f, 14000000f, 2800000f, 2800000f);
        solar21.anhadirPreciosAlquiler(350000f, 3250000f, 17000000f, 3400000f, 3400000f);
        solar22.anhadirPreciosAlquiler(500000f, 4250000f, 20000000f, 4000000f, 4000000f);

        Grupo g8 = new Grupo(solar18, solar19, solar20,"verde");
        Grupo g9 = new Grupo(solar21, solar22,"morado");
        grupos.put("verde", g8);
        grupos.put("morado", g9);

        ArrayList<Casilla> lado_este =  new ArrayList<>(Arrays.asList(irCarcel, solar18, solar19, caja, solar20, trans4, suerte, solar21, imp2, solar22));
        posiciones.add(lado_este);
    }

    public Casilla transporteMasCercano(int posicionActual) {
        for(int i = 1; i <= 40; i++) {
            Casilla c = obtenerCasillaPorNumero(Valor.MOD(posicionActual + i - 1, 40));
            if(c.getTipo().equals("transporte")) {
                return c;
            }
        }
        return null; // nunca debería pasar
    }


    private void insertarCartas(){
        //Cartas suerte
        cartasSuerte.add(new CartaMover(1 , "Suerte 1", "Decides hacer un viaje de placer. Avanza hasta Solar19. Si pasas por la casilla de Salida, cobra 2.000.000€.", "suerte", encontrar_casilla("Solar19"), true));
        cartasSuerte.add(new CartaCarcel(2,"Suerte 2", "Los acreedores te persiguen por impago. Ve a la Cárcel. Ve directamente sin pasar por la casilla de Salida y sin cobrar los 2.000.000€.", "suerte"));
        cartasSuerte.add(new CartaDinero(3, "Suerte 3", "¡Has ganado el bote de la lotería! Recibe 1.000.000€.", "suerte", 1000000));
        cartasSuerte.add(new CartaPagoJugadores(4, "Suerte 4", "Has sido elegido presidente de la junta directiva. Paga a cada jugador 250.000€.", "suerte", 250000 ));
        cartasSuerte.add(new CartaMover(5, "Suerte 5", "¡Hora punta de tráfico! Retrocede tres casillas.", "suerte", -3, false));
        cartasSuerte.add(new CartaDinero(6, "Suerte 6", "Te multan por usar el móvil mientras conduces. Paga 150.000€. ", "suerte", 150000));
        cartasSuerte.add(new CartaMover(7, "Suerte 7", "Avanza hasta la casilla de transporte más cercana. Si no tiene dueño, puedes comprarla. Si tiene dueño paga al dueño el doble de la operación indicada.", "suerte",false));

        //Cartas comunidad
        cartasComunidad.add(new CartaDinero(1, "Comunidad 1", "Paga 500.000€ por un fin de semana en un balneario de 5 estrellas.", "comunidad", -500000));
        cartasComunidad.add(new CartaCarcel(2, "Comunidad 2", "Te investigan por fraude de identidad. Ve a la Cárcel. Ve directamente sin pasar por la casilla de Salida y sin cobrar los 2.000.000€.", "comunidad"));
        cartasComunidad.add(new CartaMover(3, "Comunidad 3", "Colócate en la casilla de Salida. Cobra 2.000.000€.", "comunidad", encontrar_casilla("Salida"), true));
        cartasComunidad.add(new CartaDinero (4, "Comunidad 4", "Devolución de Hacienda. Cobra 500.000€.", "comunidad", 500000));
        cartasComunidad.add(new CartaMover(5, "Comunidad 5", "Retrocede hasta Solar1 para comprar antigüedades exóticas.", "comunidad", encontrar_casilla("Solar1"), false));
        cartasComunidad.add(new CartaMover(6, "Comunidad 6", "Ve a Solar20 para disfrutar del San Fermín. Si pasas por la casilla de Salida, cobra 2.000.000€.", "comunidad", encontrar_casilla("Solar20"), true));

    }


    // funcion para obtener el color de una casilla solar
    private String obtenerColorCasilla(Casilla c) {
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
    private String obtenerAvataresEnCasilla(Casilla c){
        if (c.getAvatares() == null || c.getAvatares().isEmpty()) return "";
        StringBuilder a = new StringBuilder(" ");
        for (Avatar av : c.getAvatares()) a.append("&").append(av.getId()); // Asumiendo getId()
        return a.toString();
    }

    private String obtenerStringCasilla(Casilla c) {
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

            ArrayList<Casilla> sur = posiciones.get(0);
            ArrayList<Casilla> oeste = posiciones.get(1);
            ArrayList<Casilla> norte = posiciones.get(2);
            ArrayList<Casilla> este = posiciones.get(3);

            // primera linea (norte + irCarcel)
            sb.append("\n");
            sb.append(linea__);  //linea separadora horizontal
            for (Casilla c: norte) {
                String s = obtenerStringCasilla(c);
                sb.append(obtenerStringCasilla(c));
            }
            Casilla irCarcel = este.getFirst();
            sb.append(obtenerStringCasilla(irCarcel));
            sb.append("|\n");



            // este y oeste
            for (int i = 1; i <= 9; i++) {
                Casilla izquierda = oeste.get(oeste.size() - i);
                Casilla derecha = este.get(i);
                sb.append(obtenerStringCasilla(izquierda))
                        .append("|")
                        .append(i == 9 ? linea__centro__ultima : linea__centro__)
                        .append(obtenerStringCasilla(derecha))
                        .append("|\n");
            }

            // ultima linea (sur + Carcel)
            Casilla carcel = oeste.getFirst();
            sb.append(obtenerStringCasilla(carcel));
            for (Casilla c : sur.reversed()) {
                sb.append(obtenerStringCasilla(c));
            }
            sb.append("|\n");

            return sb.toString();
        }
    }
    
    //Método usado para buscar la casilla con el nombre pasado como argumento:
    public Casilla encontrar_casilla(String nombre){
        for(ArrayList<Casilla> lado : posiciones){
            for(Casilla casilla : lado){
                if(casilla.getNombre().equalsIgnoreCase(nombre)){
                    return casilla;
                }
            }
        }
        return null;
    }
}
