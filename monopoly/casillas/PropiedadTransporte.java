package monopoly.casillas;

import monopoly.Valor;
import partida.Jugador;

public class PropiedadTransporte extends CasillaPropiedad {
    public PropiedadTransporte(String nombre, int posicion, float valor, Jugador duenho) {
        super(nombre, posicion, valor, duenho);
    }

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        if (this.getDuenho() != null && !this.getDuenho().equals(actual) && !this.getDuenho().equals(banca)) {
            float alquiler = this.getValor();

            if (actual.getFortuna() >= alquiler) {
                actual.sumarFortuna(-alquiler);
                this.getDuenho().sumarFortuna(alquiler);
                this.sumarRentabilidad(alquiler);

                //Estadísticas
                actual.modificarEstadistica(Valor.pagoDeAlquileres, alquiler);
                getDuenho().modificarEstadistica(Valor.cobroDeAlquileres, alquiler);
                return true;
            } else {
                //NO PUEDE PAGAR -> crear pago pendiente
                System.out.println(actual.getNombre() + " no puede pagar el alquiler de " + this.getNombre());
                System.out.println("Prueba a hipotecar o vender edificios. Recuerda que puedes usar el comando 'bancarrota' para declararte en bancarrota y abandonar la partida.");
                actual.anhadirPagoPendiente(new Jugador.PagoPendiente(
                        this.getDuenho(),
                        alquiler,
                        Valor.cobroDeAlquileres,
                        Valor.pagoDeAlquileres
                ));
            }
        }
        return true;
    }

    @Override
    // REVISAAAAAAAAAAAR RARETE
    public String infoCasilla() {
        return "{\ntipo: transporte,\nvalor: " + getValor() + ",\npropietario: " + (getDuenho() != null ? getDuenho().getNombre() : "Banca") + "\n}";
    }
}
