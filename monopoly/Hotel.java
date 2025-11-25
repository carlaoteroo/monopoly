package monopoly;

public class Hotel extends Edificio {

    private static int contador = 0;

    public Hotel(CasillaAntiguaBORRAR lugar, float precio_compra, float precio_alquiler){
        super(lugar, precio_compra, precio_alquiler, ++contador);
    }
}
