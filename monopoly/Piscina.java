package monopoly;

public class Piscina extends Edificio{
    private static int contador = 0;

    public Piscina(CasillaAntiguaBORRAR lugar, float precio_compra, float precio_alquiler){
        super(lugar, precio_compra, precio_alquiler, ++contador);
    }
}
