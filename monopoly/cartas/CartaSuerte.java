package monopoly.cartas;

public abstract class CartaSuerte extends Carta {
    public CartaSuerte(int ID, String nombre, String descripcion) {
        super(ID, nombre, descripcion, "Suerte");
    }
}
