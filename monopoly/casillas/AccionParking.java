package monopoly.casillas;

import monopoly.Juego;
import partida.Jugador;

public class AccionParking extends CasillaAccion {
    private float bote; //Dinero acumulado en el parking

    //Constructor
    public AccionParking(String nombre, int posicion) {
        super(nombre, posicion);
        this.bote = 0; //Empieza vacío
    }

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        Juego.consola.imprimir(actual.getNombre() + " cae en el Parking Gratuito");
        ejecutarAccion(actual, banca);
        return true; //Nunca causa bancarrota
    }

    @Override
    public void ejecutarAccion(Jugador jugador, Jugador banca) {
        //Si hay bote, el jugador lo cobra
        if (bote > 0) {
            Juego.consola.imprimir("¡" + jugador.getNombre() + " cobra el bote del parking: " + bote + "€!");
            jugador.sumarFortuna(bote);
            bote = 0; //Se vacía el bote
        } else {
            Juego.consola.imprimir("El parking está vacío. No hay bote para cobrar.");
        }
    }

    @Override
    public String infoCasilla() {
        return "{\n" +
                "tipo: parking,\n" +
                "nombre: " + getNombre() + ",\n" +
                "bote: " + bote + "\n" +
                "}";
    }

    //Métodos para manejar el bote (desde otras clases)
    public void añadirAlBote(float cantidad) {
        if (cantidad > 0) {
            bote += cantidad;
        }
    }

    public float getBote() {
        return bote;
    }

    public void vaciarBote() {
        bote = 0;
    }
}
