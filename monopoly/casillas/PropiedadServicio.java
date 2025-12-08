package monopoly.casillas;

import monopoly.Juego;
import monopoly.Valor;
import monopoly.exepciones.DineroInsuficiente;
import partida.Jugador;

public class PropiedadServicio extends CasillaPropiedad {
    public PropiedadServicio(String nombre, int posicion, float valor, Jugador duenho) {
        super(nombre, posicion, valor, duenho);
    }

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        if (this.getDuenho() != null && !this.getDuenho().equals(actual) && !this.getDuenho().equals(banca)) {
            // El alquiler de servicios depende de la tirada
            float alquiler = calcularAlquiler(tirada);

            if (actual.getFortuna() >= alquiler) {
                actual.sumarFortuna(-alquiler);
                this.getDuenho().sumarFortuna(alquiler);
                this.sumarRentabilidad(alquiler);
                Juego.consola.imprimir(actual.getNombre() + " paga " + alquiler + " a " + this.getDuenho().getNombre() + " por el servicio " + this.getNombre());

                //Estadísticas
                actual.modificarEstadistica(Valor.pagoDeAlquileres, alquiler);
                getDuenho().modificarEstadistica(Valor.cobroDeAlquileres, alquiler);
                return true;
            } else {
                throw new DineroInsuficiente(actual.getNombre() + " no puede pagar el alquiler de " + this.getNombre());
            }
        }
        return true;
    }

    private float calcularAlquiler(int tirada) {
        //Contar cuántos servicios tiene el dueño
        int serviciosPoseidos = 0;
        for (Casilla propiedad : getDuenho().getPropiedades()) {
            if (propiedad instanceof PropiedadServicio) { //Devuelve true si propiedad es un objeto de la clase PropiedadServicio.
                serviciosPoseidos++;
            }
        }

        if (serviciosPoseidos == 1) {
            return 4 * tirada * Valor.FACTOR_SERVICIO;
        } else if (serviciosPoseidos >= 2) {
            return 10 * tirada * Valor.FACTOR_SERVICIO;
        }

        return 4 * tirada * Valor.FACTOR_SERVICIO; //Por defecto
    }

    @Override
    public String infoCasilla() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n")
                .append("tipo: servicio,\n")
                .append("nombre: ").append(getNombre()).append(",\n")
                .append("valor: ").append(getValor()).append(",\n")
                .append("propietario: ").append(getDuenho() != null ? getDuenho().getNombre() : "Banca").append(",\n")
                .append("alquiler base: ").append(getValor()).append(" (multiplicado por tirada)\n")
                .append("}");
        return sb.toString();
    }
}

