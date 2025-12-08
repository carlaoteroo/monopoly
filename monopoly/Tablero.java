package monopoly;

import monopoly.cartas.*;
import monopoly.casillas.*;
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
        insertarCartas();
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
        Casilla salida = new CasillaEspecial("Salida", 0, this.banca);
        PropiedadSolar solar1 = new PropiedadSolar("Solar1", 1, 600000, this.banca);
        AccionComunidad caja = new AccionComunidad("Caja",2);
        PropiedadSolar solar2 = new PropiedadSolar("Solar2", 3, 600000, this.banca);
        CasillaImpuesto imp1 = new CasillaImpuesto("Imp1", 4, 200000, this.banca); // impuesto
        PropiedadTransporte trans1 = new PropiedadTransporte("Trans1", 5, 2000000, this.banca);
        PropiedadSolar solar3 = new PropiedadSolar("Solar3", 6, 1000000, this.banca);
        AccionSuerte suerte = new AccionSuerte("Suerte", 7);
        PropiedadSolar solar4 = new PropiedadSolar("Solar4", 8, 1000000, this.banca);
        PropiedadSolar solar5 = new PropiedadSolar("Solar5", 9, 1200000, this.banca);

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
        CasillaEspecial carcel = new CasillaEspecial("Cárcel", 10, this.banca);
        PropiedadSolar solar6 = new PropiedadSolar("Solar6",11, 1400000, this.banca);
        PropiedadServicio serv1 = new PropiedadServicio("Serv1", 12, 1500000, this.banca);
        PropiedadSolar solar7 = new PropiedadSolar("Solar7",13, 1400000, this.banca);
        PropiedadSolar solar8 = new PropiedadSolar("Solar8", 14, 1600000, this.banca);
        PropiedadTransporte trans2 = new PropiedadTransporte("Trans2", 15, 2000000, this.banca);
        PropiedadSolar solar9 = new PropiedadSolar("Solar9", 16, 1800000, this.banca);
        AccionComunidad caja = new AccionComunidad("Caja", 17);  //estaban intercambiadas caja e solar10😭
        PropiedadSolar solar10 = new PropiedadSolar("Solar10",18, 1800000, this.banca);
        PropiedadSolar solar11 = new PropiedadSolar("Solar11",19, 2200000, this.banca);

        solar6.anhadirPreciosAlquiler(100000f, 1500000f, 7500000f, 1500000f, 1500000f);
        solar7.anhadirPreciosAlquiler(100000f, 1500000f, 7500000f, 1500000f, 1500000f);
        solar8.anhadirPreciosAlquiler(120000f, 1750000f, 9000000f, 1800000f, 1800000f);
        solar9.anhadirPreciosAlquiler(140000f, 1850000f, 9500000f, 1900000f, 1900000f);
        solar10.anhadirPreciosAlquiler(140000f, 1850000f, 9500000f, 1900000f, 1900000f);
        solar11.anhadirPreciosAlquiler(160000f, 2000000f, 10000000f, 2000000f, 2000000f);

        solar11.setHipoteca(1000000f); //ÚNICO solar cuya hipoteca no es la mitad de su precio.

        Grupo g3 = new Grupo(solar6, solar7, solar8, "violeta");
        Grupo g4 = new Grupo(solar9, solar10, solar11,   "beis");
        grupos.put("violeta", g3);
        grupos.put("beis", g4);

        ArrayList<Casilla> lado_oeste =  new ArrayList<>(Arrays.asList(carcel, solar6, serv1, solar7, solar8, trans2, solar9, caja, solar10, solar11));
        posiciones.add(lado_oeste);
    }

    //Método para insertar las casillas del lado norte.
    private void insertarLadoNorte() {
        AccionParking parking = new AccionParking("Parking", 20);
        PropiedadSolar solar12 = new PropiedadSolar("Solar12",21, 2200000, this.banca);
        AccionSuerte suerte = new AccionSuerte("Suerte", 22);
        PropiedadSolar solar13 = new PropiedadSolar("Solar13",23, 2200000, this.banca);
        PropiedadSolar solar14 = new PropiedadSolar("Solar14",24, 2400000, this.banca);
        PropiedadTransporte trans3 = new PropiedadTransporte("Trans3", 25, 2000000, this.banca);
        PropiedadSolar solar15 = new PropiedadSolar("Solar15", 26, 2600000, this.banca);
        PropiedadSolar solar16 = new PropiedadSolar("Solar16", 27, 2600000, this.banca);
        PropiedadServicio serv2 = new PropiedadServicio("Serv2", 28, 1500000, this.banca);
        PropiedadSolar solar17 = new PropiedadSolar("Solar17", 29, 2800000, this.banca);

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
        CasillaEspecial irCarcel = new CasillaEspecial("IrCarcel", 30, this.banca);
        PropiedadSolar solar18 = new PropiedadSolar("Solar18", 31, 3000000, this.banca);
        PropiedadSolar solar19 = new PropiedadSolar("Solar19", 32, 3000000, this.banca);
        AccionComunidad caja = new AccionComunidad("Caja", 33);
        PropiedadSolar solar20 = new PropiedadSolar("Solar20", 34, 3200000, this.banca);
        PropiedadTransporte trans4 = new PropiedadTransporte("Trans4",  35, 2000000, this.banca);
        AccionSuerte suerte = new AccionSuerte("Suerte", 36);
        PropiedadSolar solar21 = new PropiedadSolar("Solar21",  37, 3500000, this.banca);
        CasillaImpuesto imp2 = new CasillaImpuesto("Imp2", 38, 200000, this.banca);
        PropiedadSolar solar22 = new PropiedadSolar("Solar22", 39, 4000000, this.banca);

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
            Casilla c = obtenerCasillaPorNumero(Valor.MOD(posicionActual + i, 40));
            if(c instanceof PropiedadTransporte) {
                return c;
            }
        }
        return null; // nunca debería pasar
    }

    private void insertarCartas(){

        //Cartas suerte
        cartasSuerte.add(new CartaMoverSuerte(1 , "Suerte 1", "Decides hacer un viaje de placer. Avanza hasta Solar19. Si pasas por la casilla de Salida, cobra 2.000.000€.", encontrar_casilla("Solar19"), true, banca));
        cartasSuerte.add(new CartaCarcelSuerte(2,"Suerte 2", "Los acreedores te persiguen por impago. Ve a la Cárcel. Ve directamente sin pasar por la casilla de Salida y sin cobrar los 2.000.000€."));
        cartasSuerte.add(new CartaDineroSuerte(3, "Suerte 3", "¡Has ganado el bote de la lotería! Recibe 1.000.000€.",  1000000));
        cartasSuerte.add(new CartaPagoJugadoresSuerte(4, "Suerte 4", "Has sido elegido presidente de la junta directiva. Paga a cada jugador 250.000€.",250000));
        cartasSuerte.add(new CartaMoverSuerte(5, "Suerte 5", "¡Hora punta de tráfico! Retrocede tres casillas.", -3, false, banca));
        cartasSuerte.add(new CartaDineroSuerte(6, "Suerte 6", "Te multan por usar el móvil mientras conduces. Paga 150.000€. ",  150000));
        cartasSuerte.add(new CartaMoverSuerte(7, "Suerte 7", "Avanza hasta la casilla de transporte más cercana. Si no tiene dueño, puedes comprarla. Si tiene dueño paga al dueño el doble de la operación indicada.", true, 2, banca));

        //Cartas comunidad
        cartasComunidad.add(new CartaDineroComunidad(1, "Comunidad 1", "Paga 500.000€ por un fin de semana en un balneario de 5 estrellas.",  -500000));
        cartasComunidad.add(new CartaCarcelComunidad(2, "Comunidad 2", "Te investigan por fraude de identidad. Ve a la Cárcel. Ve directamente sin pasar por la casilla de Salida y sin cobrar los 2.000.000€."));
        cartasComunidad.add(new CartaMoverComunidad(3, "Comunidad 3", "Colócate en la casilla de Salida. Cobra 2.000.000€.", encontrar_casilla("Salida"), true, banca)); //ESTO: (PropiedadSolar) encontrar_casilla("Salida") HACE UN CAST A PROPIEDAD SOLAR  //non era necesario, cambiei o constructor e ahora recibe Casilla
        cartasComunidad.add(new CartaDineroComunidad(4, "Comunidad 4", "Devolución de Hacienda. Cobra 500.000€.", 500000));
        cartasComunidad.add(new CartaMoverComunidad(5, "Comunidad 5", "Retrocede hasta Solar1 para comprar antigüedades exóticas.", encontrar_casilla("Solar1"), false, banca));
        cartasComunidad.add(new CartaMoverComunidad(6, "Comunidad 6", "Ve a Solar20 para disfrutar del San Fermín. Si pasas por la casilla de Salida, cobra 2.000.000€.", encontrar_casilla("Solar20"), true, banca));

    }

    //Función para obtener el color de una casilla solar
    private String obtenerColorCasilla(Casilla c) {
        //VERIFICAR SI ES UN SOLAR USANDO instanceof
        if (!(c instanceof PropiedadSolar solar)) return Valor.UWHITE;

        //Verificar que tenga grupo
        if (solar.getGrupo() == null) return Valor.UWHITE;

        String color = solar.getGrupo().getColorGrupo();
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
    }

    //Función para obtener los avatares en una casilla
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

            //Primera línea (norte + irCarcel)
            sb.append("\n");
            sb.append(linea__);  //Línea separadora horizontal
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
