package monopoly;

public class Casa extends Edificio{

    public static int contador = 0;

    public Casa(CasillaAntiguaBORRAR lugar, float precio_compra, float precio_alquiler){
        super(lugar, precio_compra, precio_alquiler, ++contador);
    }
}
