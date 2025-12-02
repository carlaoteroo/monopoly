package monopoly.cartas;

import monopoly.CasillaAntiguaBORRAR;
import monopoly.Tablero;
import monopoly.Valor;
import monopoly.casillas.Casilla;
import monopoly.casillas.CasillaAccion;
import partida.Jugador;

import java.util.ArrayList;

public class CartaMoverSuerte extends CartaSuerte {
    private Casilla destino;
    private boolean cobraSalida;
    private int saltos;
    private String subtipo; //TP, SALTAR o TRANS
    private int multiplicador; //Para cartas de transporte
    Jugador banca;

    //Constructor para teletransporte a una casilla exacta
    public CartaMoverSuerte(int ID, String nombre, String descripcion, Casilla a_ir, boolean pasar_por_inicio, Jugador banca) {
        super(ID, nombre, descripcion);
        this.destino = a_ir;
        this.cobraSalida = pasar_por_inicio;
        subtipo = "TP";
        this.banca = banca;
    }

    //Constructor para mover saltos
    public CartaMoverSuerte(int ID, String nombre, String descripcion, int saltos, boolean pasar_por_inicio, Jugador banca) {
        super(ID, nombre, descripcion);
        this.saltos = saltos;
        this.cobraSalida = pasar_por_inicio;
        subtipo = "SALTAR";
        this.banca = banca;
    }

    //Constructor para ir al transporte mas cercano
    public CartaMoverSuerte(int ID, String nombre, String descripcion, boolean pasar_por_inicio, int multiplicador, Jugador banca) {
        super(ID, nombre, descripcion);
        this.cobraSalida = pasar_por_inicio;
        subtipo = "TRANS";
        this.multiplicador = multiplicador;
        this.banca = banca;
    }

    public void ejecutar(Jugador jugador, ArrayList<Jugador> jugadores, Tablero tablero) {
        System.out.println("Acción: " + getDescripcion()); //Muestra la descripción de la carta
        int tirada = 0;
        Casilla casilla_obj = destino;

        if(subtipo.equalsIgnoreCase("TRANS")) { //Dependiendo del subtipo hace lo que se pida
            casilla_obj = tablero.transporteMasCercano(jugador.getCasilla().getPosicion()); //Busca el transporte más cercano
            if(!casilla_obj.getDuenho().equals(banca)) {
                jugador.setMultiplicador_proximo_pago(multiplicador);
            }
        }
        tirada = Valor.MOD(casilla_obj.getPosicion() - jugador.getCasilla().getPosicion(), 40); //Se mueve al destino

        if(subtipo.equalsIgnoreCase("SALTAR"))
            tirada = saltos;

        jugador.setNo_cobrar_proxima_salida(!cobraSalida);  //ahora que fixen esto doume conta que non facia falta 💕  //si que facia falta 🩹
        jugador.getAvatar().moverAvatar(tablero.getPosiciones(), tirada);
        casilla_obj.evaluarCasilla(jugador, banca, tirada);
    }
}
