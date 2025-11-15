package monopoly;

import java.lang.classfile.instruction.ReturnInstruction;

public class Edificio {
    private static int contadorCasasGlobal = 0;
    private static int contadorHotelesGlobal = 0;
    private static int contadorPiscinasGlobal = 0;
    private static int contadorPistasGlobal = 0;

    private int ID;
    private String tipo;
    private float precio_compra;
    private float precio_alquiler;
    private Casilla lugar;

    public Edificio(){

    }

    public Edificio(String tipo, Casilla lugar, float precio_compra, float precio_alquiler){
        if(!(tipo.equalsIgnoreCase("casa") || tipo.equalsIgnoreCase("hotel") || tipo.equalsIgnoreCase("piscina") || tipo.equalsIgnoreCase("pista_deporte")))
            {
                System.out.println("Tipo incorrecto de edificio");
                return;
            }
        switch (tipo){
            case "casa":
                this.ID = ++contadorCasasGlobal;
            case "hotel":
                this.ID = ++contadorHotelesGlobal;
            case "piscina":
                this.ID = ++contadorPiscinasGlobal;
            case  "pista_deporte":
                this.ID = ++contadorPistasGlobal;
        }
        this.tipo = tipo;
        this.precio_compra = precio_compra;
        this.precio_alquiler = precio_alquiler;
        this.lugar = lugar;
    }

    public float getPrecio_alquiler() {
        return precio_alquiler;
    }

    public String getTipo()
    {return tipo;}

    public float getPrecio_compra() {
        return precio_compra;
    }

    public int getID(){
        return ID;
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

    public Casilla getLugar(){
        return  lugar;
    }

    @Override
    public String toString(){
        return tipo + "-" + ID;
    }

}
