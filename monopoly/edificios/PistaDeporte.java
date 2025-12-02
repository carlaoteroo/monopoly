package monopoly.edificios;

import monopoly.casillas.PropiedadSolar;

public class PistaDeporte extends Edificio {

    private static int contador = 0;

    public PistaDeporte(PropiedadSolar lugar, float precio_compra, float precio_alquiler){
        super(lugar, precio_compra, precio_alquiler, ++contador);
    }
}
