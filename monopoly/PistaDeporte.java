package monopoly;

public class PistaDeporte extends Edificio{

    private static int contador = 0;

    public PistaDeporte(CasillaAntiguaBORRAR lugar, float precio_compra, float precio_alquiler){
        super(lugar, precio_compra, precio_alquiler, ++contador);
    }
}
