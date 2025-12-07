package monopoly.casillas;

import partida.Jugador;

public class AccionComunidad extends CasillaAccion {
    public AccionComunidad(String nombre, int posicion) {
        super(nombre, posicion);  // ← SOLO 2 ARGUMENTOS
    }

    @Override
    public void ejecutarAccion(Jugador jugador, Jugador banca) {
        //Lógica para sacar carta de comunidad
        System.out.println(jugador.getNombre() + " cae en casilla de Comunidad");
    }

    @Override
    public String infoCasilla() {
        return "{\n" +
                "tipo: comunidad,\n" +
                "nombre: " + getNombre() + ",\n" +
                "posición: " + getPosicion() + "\n" +
                "}";
    }
}
