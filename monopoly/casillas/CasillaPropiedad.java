package monopoly.casillas;

import monopoly.Valor;
import monopoly.exepciones.DineroInsuficiente;
import monopoly.exepciones.OperacionProhibida;
import partida.Jugador;

public abstract class CasillaPropiedad extends Casilla {
    private float valor; //Valor de esa casilla (en la mayoría será valor de compra, en la casilla parking se usará como el bote).
    private float rentabilidadAcumulada = 0; //Dinero recibido por esa casilla.

    public CasillaPropiedad(String nombre, int posicion, float valor, Jugador duenho) {
        super(nombre, posicion, duenho);
        this.valor = valor;
    }

    public float getValor() {
        return valor;
    }
    public float getRentabilidadAcumulada() {
        return this.rentabilidadAcumulada;
    }
    public void sumarRentabilidad(float cantidad) {
        this.rentabilidadAcumulada += cantidad;
    }

    /*Método usado para comprar una casilla determinada. Parámetros:
     * - Jugador que solicita la compra de la casilla.
     * - Banca del monopoly (es el dueño de las casillas no compradas aún).*/
    public void comprarCasilla(Jugador solicitante, Jugador banca) throws DineroInsuficiente, OperacionProhibida {
        if(!this.getDuenho().equals(banca))
            throw new OperacionProhibida(solicitante.getNombre() + " no puede comprar " + this.getNombre()  + " porque ya tiene dueño. (" + this.getDuenho().getNombre() + ")");

        if(solicitante.getFortuna() < this.getValor())
            throw new DineroInsuficiente(solicitante.getNombre() + " no tiene dinero suficiente para comprar " + this.getNombre());

        banca.eliminarPropiedad(this);
        solicitante.anhadirPropiedad(this);
        this.setDuenho(solicitante);
        solicitante.sumarFortuna(-this.valor);
        solicitante.sumarGastos(this.valor);

        //Cuando el jugador compra una casilla hace una inversión
        solicitante.modificarEstadistica(Valor.dineroInvertido, this.valor);
    }
}
