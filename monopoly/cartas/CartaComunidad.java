package monopoly.cartas;

public abstract class CartaComunidad extends Carta{
    public CartaComunidad(int ID, String nombre, String descripcion){
        super(ID, nombre, descripcion, "Comunidad");
    }
}
