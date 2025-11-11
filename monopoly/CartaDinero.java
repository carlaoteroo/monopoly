package monopoly;

import partida.Jugador;

public class CartaDinero extends Carta{
    private float cantidad;

    public CartaDinero(String nombre, String descripcion, String tipo, float cantidad) {
        super(nombre, descripcion, tipo);
        this.cantidad = cantidad;
    }

    public void ejecutar(Jugador jugador, Tablero tablero) {
        System.out.println("Accion: " + getDescripcion());
        jugador.sumarFortuna(cantidad);
    }
}
