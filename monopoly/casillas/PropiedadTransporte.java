package monopoly.casillas;

import partida.Jugador;

public class PropiedadTransporte extends CasillaPropiedad {
    public PropiedadTransporte(String nombre, int posicion, float valor, Jugador duenho) {
        super(nombre, posicion, valor, duenho);
    }

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {ç
        if (this.getDuenho() != null && !this.getDuenho().equals(actual) && !this.getDuenho().equals(banca)) {
            float alquiler = this.getValor();

            if (actual.getFortuna() >= alquiler) {
                actual.sumarFortuna(-alquiler);
                this.getDuenho().sumarFortuna(alquiler);
                this.sumarRentabilidad(alquiler);
                return true;
            }
            return false;
        }
        return true;
    }

    @Override
    // REVISAAAAAAAAAAAR RARETE
    public String infoCasilla() {
        return "{\ntipo: transporte,\nvalor: " + getValor() + ",\npropietario: " + (getDuenho() != null ? getDuenho().getNombre() : "Banca") + "\n}";
    }
}
