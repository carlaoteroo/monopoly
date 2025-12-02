package monopoly.edificios;

import monopoly.casillas.PropiedadSolar;

public class Hotel extends Edificio {

    private static int contador = 0;

    public Hotel(PropiedadSolar lugar, float precio_compra, float precio_alquiler){
        super(lugar, precio_compra, precio_alquiler, ++contador);
    }
}
