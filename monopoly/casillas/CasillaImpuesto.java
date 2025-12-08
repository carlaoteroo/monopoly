package monopoly.casillas;

import monopoly.Valor;
import monopoly.exepciones.DineroInsuficiente;
import monopoly.exepciones.NoSolvente;
import partida.Jugador;

public class CasillaImpuesto extends Casilla {
    private final float impuesto; //Cantidad a pagar por caer en la casilla: el alquiler en solares/servicios/transportes o impuestos.

    public CasillaImpuesto(String nombre, int posicion, float impuesto, Jugador duenho) {
        super(nombre, posicion);
        this.impuesto = impuesto;
    }

    public float getImpuesto() {
        return this.impuesto;
    }

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        //La lógica completa del pago está en Juego.analizarCasilla()
        //Aquí solo verificamos si puede pagar
        if (actual.getFortuna() >= impuesto) {
            actual.sumarFortuna(-impuesto);
            actual.modificarEstadistica(Valor.pagoTasasEImpuestos, impuesto);
            return true; //Puede pagar
        } else {
            //NO PUEDE PAGAR -> crear pago pendiente
            NoSolvente e = new NoSolvente(actual.getNombre() + " no puede pagar el impuesto " + this.getNombre() + "Prueba a hipotecar o vender edificios. Recuerda que puedes usar el comando 'bancarrota' para declararte en bancarrota y abandonar la partida.");
            e.anhadirPago(new Jugador.PagoPendiente(
                    this.getDuenho(),
                    impuesto,
                    Valor.cobroDeAlquileres,
                    Valor.pagoDeAlquileres
            ));
            throw e;
        }
    }

    @Override
    public String infoCasilla() {
        return "{\n" +
                "tipo: impuesto,\n" +
                "nombre: " + getNombre() + ",\n" +
                "posición: " + getPosicion() + ",\n" +
                "impuesto: " + impuesto + "\n" +
                "}";
    }
}