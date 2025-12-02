package monopoly.casillas;

import monopoly.Valor;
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
                System.out.println(actual.getNombre() + " paga " + alquiler + " a " + this.getDuenho().getNombre() +
                        " por el servicio " + this.getNombre());

                //Estadísticas
                actual.modificarEstadistica(Valor.pagoDeAlquileres, alquiler);
                getDuenho().modificarEstadistica(Valor.cobroDeAlquileres, alquiler);
                return true;
            } else {
                System.out.println(actual.getNombre() + " no puede pagar el alquiler de " + this.getNombre());
                return false;
            }
        }
        return true;
    }

    private float calcularAlquiler(int tirada) {
        // Lógica del Monopoly:
        // Si el dueño tiene 1 servicio: alquiler = 4 * tirada
        // Si el dueño tiene 2 servicios: alquiler = 10 * tirada
        // Necesitarías contar cuántos servicios tiene el dueño
        // Por ahora, usaremos un factor fijo como en tu código original

        return 4 * tirada * Valor.FACTOR_SERVICIO;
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

