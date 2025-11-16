package monopoly;

import partida.Jugador;
import partida.Avatar;
import java.util.ArrayList;

public class CartaMover extends Carta {

    private Casilla destino;
    private boolean cobraSalida;
    private int saltos;
    private String subtipo;
    private int multiplicador;
    Jugador banca;

    public CartaMover(int ID, String nombre, String descripcion, String tipo, Casilla a_ir, boolean pasar_por_inicio) {
        super(ID, nombre, descripcion, tipo);
        this.destino = a_ir;
        this.cobraSalida = pasar_por_inicio;
        subtipo = "TP";
    }

    public CartaMover(int ID, String nombre, String descripcion, String tipo, int saltos, boolean pasar_por_inicio) {
        super(ID, nombre, descripcion, tipo);
        this.saltos = saltos;
        this.cobraSalida = pasar_por_inicio;
        subtipo = "SALTAR";
    }

    // para ir a transporte mas cercano
    public CartaMover(int ID, String nombre, String descripcion, String tipo, boolean pasar_por_inicio, int multiplicador, Jugador banca) {
        super(ID, nombre, descripcion, tipo);
        this.cobraSalida = pasar_por_inicio;
        subtipo = "TRANS";
        this.multiplicador = multiplicador;
        banca = banca;
    }

    public void ejecutar(Jugador jugador, ArrayList<Jugador> jugadores, Tablero tablero) {
        System.out.println("Accion: " + getDescripcion());
        int tirada = 0;
        Casilla casilla_obj = destino;

        if(subtipo.equalsIgnoreCase("TRANS")) {
            casilla_obj = tablero.transporteMasCercano(jugador.getCasilla().getPosicion());
            if(!casilla_obj.getDuenho().equals(banca)) {
                jugador.setMultiplicador_proximo_pago(multiplicador);
            }
            tirada = Valor.MOD(casilla_obj.getPosicion() - jugador.getCasilla().getPosicion(), 40) + 1;
        }

        if(subtipo.equalsIgnoreCase("SALTAR"))
            tirada = saltos;
        jugador.setNo_cobrar_proxima_salida(!cobraSalida);  //ahora que fixen esto doume conta que non facia falta 💕
        jugador.getAvatar().moverAvatar(tablero.getPosiciones(), tirada);
        casilla_obj.evaluarCasilla(jugador, banca, tirada);

        if(subtipo.equalsIgnoreCase("TP")) {
            tirada = Valor.MOD(casilla_obj.getPosicion() - jugador.getCasilla().getPosicion(), 40 ) + 1;
        }
    }
}