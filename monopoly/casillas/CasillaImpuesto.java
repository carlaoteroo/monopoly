package monopoly.casillas;

import partida.Jugador;

public abstract class CasillaImpuesto extends Casilla {
    private final float impuesto; //Cantidad a pagar por caer en la casilla: el alquiler en solares/servicios/transportes o impuestos.

    public CasillaImpuesto(String nombre, int posicion, float impuesto, Jugador duenho) {
        super(nombre, posicion);
        this.impuesto = impuesto;
    }


    public float getImpuesto() {
        return this.impuesto;
    }
}
