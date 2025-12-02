package monopoly.edificios;

import monopoly.casillas.PropiedadSolar;
import monopoly.casillas.*;

public abstract class Edificio {

    private int ID;
    private float precio_compra;
    private float precio_alquiler;
    private PropiedadSolar lugar;

    public Edificio(){

    }

    public Edificio(PropiedadSolar lugar, float precio_compra, float precio_alquiler, int ID){
        this.lugar = lugar;
        this.precio_compra = precio_compra;
        this.precio_alquiler = precio_alquiler;
        this.ID = ID;
    }

    public float getPrecio_alquiler() {
        return precio_alquiler;
    }

    public float getPrecio_compra() {
        return precio_compra;
    }

    public int getID(){
        return ID;
    }

    public PropiedadSolar getLugar(){
        return  lugar;
    }

    public String obtenerInformacion(){
        return "{\n" +
                "id:" + this.toString() + ",\n" +
                "propietario:" + this.lugar.getDuenho().getNombre() + ",\n" +
                "casilla:" + lugar.getNombre() + ",\n" +
                "grupo:" + this.lugar.getGrupo().getColorGrupo() + ",\n" +
                "coste:" + this.precio_compra    + "\n" +
                "}\n";
    }


    @Override
    public String toString(){
        return getClass().getSimpleName() + "-" + ID;
    }

}
