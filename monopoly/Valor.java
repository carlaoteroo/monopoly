package monopoly;


public class Valor {
    //Se incluyen una serie de constantes útiles para no repetir valores.
    public static final float FORTUNA_BANCA = Float.MAX_VALUE; // Cantidad que tiene inicialmente la Banca
    public static final float FORTUNA_INICIAL = 15000000; // Cantidad que recibe cada jugador al comenzar la partida
    public static final float SUMA_VUELTA = 2000000; // Cantidad que recibe un jugador al pasar pos la Salida
    public static final float FIANZA_CARCEL = 500000;

    public static final float FACTOR_SERVICIO = 50000;

    //                                                      CASA  HOTEL    PISCINA  PISTA DEPORTES
    private static final float[] PRECIOS_COMPRA_GRUPO_1 = {500000, 500000, 100000, 200000};      // solar 1-5
    private static final float[] PRECIOS_COMPRA_GRUPO_2 = {1000000, 1000000, 200000, 400000};    // solar 6-11
    private static final float[] PRECIOS_COMPRA_GRUPO_3 = {1500000, 1500000, 300000, 600000};    // solar 12-17
    private static final float[] PRECIOS_COMPRA_GRUPO_4 = {2000000, 2000000, 400000, 800000};    // solar 18-22
    public static final float[][] PRECIOS_COMPRA = {PRECIOS_COMPRA_GRUPO_1, PRECIOS_COMPRA_GRUPO_2, PRECIOS_COMPRA_GRUPO_3, PRECIOS_COMPRA_GRUPO_4};

    // os precios dos alquileres, POR ALGUN MOTIVO, son practicamente todos distintos entre si.


    //Colores del texto:
    public static final String RESET = "\u001B[0m";
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    public static final String UBLACK="\033[4;30m";
    public static final String URED="\033[4;31m";
    public static final String UGREEN="\033[4;32m";
    public static final String UYELLOW = "\033[4;33m";
    public static final String UBLUE ="\033[4;34m";
    public static final String UPURPLE="\033[4;35m";
    public static final String UCYAN="\033[4;36m";
    public static final String UWHITE="\033[4;37m";

    //VARIABLES ESTADÍSTICAS JUGADOR
    public static final String dineroInvertido = "DI";
    public static final String pagoTasasEImpuestos = "PTI";
    public static final String pagoDeAlquileres = "PA";
    public static final String cobroDeAlquileres = "CA";
    public static final String pasarPorCasillaDeSalida = "PCS";
    public static final String premiosInversionesOBote = "PIB";
    public static final String vecesEnLaCarcel = "VC";

    //VARIABLES ESTADÍSTICAS JUEGO --> Como se calculan en el momento no hace falta que estén aquí
    /*public static final String casillaMasRentable = "CMR";
    public static final String grupoMasRentable = "GMR";
    public static final String casillaMasFrecuentada = "CMF";
    public static final String jugadorMasVueltas = "JMV";
    public static final String jugadorEnCabeza = "JC";*/

    //Función para hacer módulo y que de siempre positivo
    public static int MOD(int num, int mod){
        return ((num % mod) + mod) % mod;
    }
}


