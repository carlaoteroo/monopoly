package monopoly;

import partida.*;
import java.util.ArrayList;
import java.util.HashMap;


public class Tablero {
    //Atributos.
    private ArrayList<ArrayList<Casilla>> posiciones; //Posiciones del tablero: se define como un arraylist de arraylists de casillas (uno por cada lado del tablero).
    private HashMap<String, Grupo> grupos; //Grupos del tablero, almacenados como un HashMap con clave String (será el color del grupo).
    private Jugador banca; //Un jugador que será la banca.

    //Constructor: únicamente le pasamos el jugador banca (que se creará desde el menú).
    public Tablero(Jugador banca) {
        this.banca = banca;
        generarCasillas();
    }

    public Casilla obtenerCasillaSalida(){
        return this.posiciones.getFirst().getFirst();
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
        Casilla salida = new Casilla("Salida", "especial", 1, null);
        Casilla solar1 = new Casilla("Solar1", "solar", 2, 600000, null);
        Casilla caja = new Casilla("Caja", "caja", 3, null);
        Casilla solar2 = new Casilla("Solar2", "solar", 4, 600000, null);
        Casilla imp1 = new Casilla("Imp1", 5, 200000, null); // impuesto
        Casilla trans1 = new Casilla("Trans1", "transporte", 6, 2000000, null);
        Casilla solar3 = new Casilla("Solar3", "solar", 7, 1000000, null);
        Casilla suerte = new Casilla("Suerte", "suerte", 8, null);
        Casilla solar4 = new Casilla("Solar4", "solar", 9, 1000000, null);
        Casilla solar5 = new Casilla("Solar5", "solar", 10, 1200000, null);

        ArrayList<Casilla> lado_sur =  new ArrayList<>();
        lado_sur.add(salida);
        lado_sur.add(solar1);
        lado_sur.add(caja);
        lado_sur.add(solar2);
        lado_sur.add(imp1);
        lado_sur.add(trans1);
        lado_sur.add(solar3);
        lado_sur.add(suerte);
        lado_sur.add(solar4);
        lado_sur.add(solar5);

        posiciones.add(lado_sur);
    }

    //Método para insertar las casillas del lado oeste.
    private void insertarLadoOeste() {
        Casilla carcel = new Casilla("Cárcel", "especial", 11, null);
        Casilla solar6 = new Casilla("Solar6", "solar", 12, 1400000, null);
        Casilla serv1 = new Casilla("Serv1", "servicio", 13, 1500000, null);
        Casilla solar7 = new Casilla("Solar7", "solar", 14, 1400000, null);
        Casilla solar8 = new Casilla("Solar8", "solar", 15, 1600000, null);
        Casilla trans2 = new Casilla("Trans2", "transporte", 16, 2000000, null);
        Casilla solar9 = new Casilla("Solar9", "solar", 17, 1800000, null);
        Casilla solar10 = new Casilla("Solar10", "solar", 18, 1800000, null);
        Casilla caja = new Casilla("Caja", "caja", 19, null);
        Casilla solar11 = new Casilla("Solar11", "solar", 20, 2200000, null);

        ArrayList<Casilla> lado_oeste =  new ArrayList<>();
        lado_oeste.add(carcel);
        lado_oeste.add(solar6);
        lado_oeste.add(serv1);
        lado_oeste.add(solar7);
        lado_oeste.add(solar8);
        lado_oeste.add(trans2);
        lado_oeste.add(solar9);
        lado_oeste.add(solar10);
        lado_oeste.add(caja);
        lado_oeste.add(solar11);


        posiciones.add(lado_oeste);
    }

    //Método para insertar las casillas del lado norte.
    private void insertarLadoNorte() {
        Casilla parking = new Casilla("Parking", "especial", 21, null);
        Casilla solar12 = new Casilla("Solar12", "solar", 22, 2200000, null);
        Casilla suerte = new Casilla("Suerte", "suerte", 23, null);
        Casilla solar13 = new Casilla("Solar13", "solar", 24, 2200000, null);
        Casilla solar14 = new Casilla("Solar14", "solar", 25, 2400000, null);
        Casilla trans3 = new Casilla("Trans3", "transporte", 26, 2000000, null);
        Casilla solar15 = new Casilla("Solar15", "solar", 27, 2600000, null);
        Casilla solar16 = new Casilla("Solar16", "solar", 28, 2600000, null);
        Casilla serv2 = new Casilla("Serv2", "servicio", 29, 1500000, null);
        Casilla solar17 = new Casilla("Solar17", "solar", 30, 2800000, null);

        ArrayList<Casilla> lado_norte =  new ArrayList<>();
        lado_norte.add(parking);
        lado_norte.add(solar12);
        lado_norte.add(suerte);
        lado_norte.add(solar13);
        lado_norte.add(solar14);
        lado_norte.add(trans3);
        lado_norte.add(solar15);
        lado_norte.add(solar16);
        lado_norte.add(serv2);
        lado_norte.add(solar17);

        posiciones.add(lado_norte);
    }

    //Método que inserta casillas del lado este.
    private void insertarLadoEste() {
        Casilla irCarcel = new Casilla("IrCarcel", "especial", 31, null);
        Casilla solar18 = new Casilla("Solar18", "solar", 32, 3000000, null);
        Casilla solar19 = new Casilla("Solar19", "solar", 33, 3000000, null);
        Casilla caja = new Casilla("Caja", "caja", 34, null);
        Casilla solar20 = new Casilla("Solar20", "solar", 35, 3200000, null);
        Casilla trans4 = new Casilla("Trans4", "transporte", 36, 2000000, null);
        Casilla suerte = new Casilla("Suerte", "suerte", 37, null);
        Casilla solar21 = new Casilla("Solar21", "solar", 38, 3500000, null);
        Casilla imp2 = new Casilla("Imp2", 39, 200000, null);
        Casilla solar22 = new Casilla("Solar22", "solar", 40, 4000000, null);

        ArrayList<Casilla> lado_este =  new ArrayList<>();
        lado_este.add(irCarcel);
        lado_este.add(solar18);
        lado_este.add(solar19);
        lado_este.add(caja);
        lado_este.add(solar20);
        lado_este.add(trans4);
        lado_este.add(suerte);
        lado_este.add(solar21);
        lado_este.add(imp2);
        lado_este.add(solar22);

        posiciones.add(lado_este);
    }


    //Para imprimir el tablero, modificamos el método toString().
    @Override
    public String toString() {
        return ""; //CAMBIAR !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
    }
    
    //Método usado para buscar la casilla con el nombre pasado como argumento:
    public Casilla encontrar_casilla(String nombre){
        for(int i = 0; i < posiciones.toArray().length; i++){
            for(int j = 0; j < posiciones.get(i).toArray().length; j++){
                if(posiciones.get(i).get(i).getNombre().compareToIgnoreCase(nombre) == 0){
                    return  posiciones.get(i).get(j);
                }
            }
        }
        // RETURNEAR ALGO POR SI LA CASILLA NO EXISTE
        //AUN NO HECHO !!!
        return null;
    }
}
