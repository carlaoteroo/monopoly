package monopoly;

import partida.Jugador;

public class CasillaPropiedad extends CasillaAntiguaBORRAR {
    private boolean hipotecada; //Para saber si la casilla ha sido hipotecada
    private float valor; //Valor de esa casilla (en la mayoría será valor de compra, en la casilla parking se usará como el bote).
    private float hipoteca;

    //Usamos el constructor de Casilla
    public CasillaPropiedad(String nombre, String tipo, int posicion, float valor, Jugador duenho) {
        super(nombre, tipo, posicion, valor, duenho); //Llamada al constructor de Casilla para Solar/Servicio/Transporte
        this.hipotecada = false;
        this.hipoteca = valor / 2;
    }

    public CasillaPropiedad() {
    }

    public float getValor() {
        return valor;
    }

    public boolean getHipotecada() {
        return this.hipotecada;
    }

    public void setHipoteca(float hipoteca) {
        this.hipoteca = hipoteca;
    }

    //Función para hipotecar una casilla determinada
    public void hipotecarCasilla(){
        if(!(this.tipo.equals("solar"))) {
            System.out.println("Solo se pueden hipotecar solares");
            return;
        }

        if(hipotecada){
            System.out.println("Esta casilla ya está hipotecada.");
            return;
        }

        if (this.nivel > 0 || this.numCasas > 0 || !edificios.isEmpty()) {
            System.out.println("No puedes hipotecar esta propiedad porque tiene edificios. Véndelos si quieres hipotecarla.");
            return;
        }

        duenho.sumarFortuna(this.hipoteca);
        this.hipotecada = true;
        System.out.println(duenho.getNombre() + " recibe " + this.hipoteca + "€ por la hipoteca de " + this.nombre + ". No puede recibir alquileres ni edificar en el grupo " + this.grupo.getColorGrupo() + ".");
    }

    public void deshipotecarCasilla(){
        if(!hipotecada){
            System.out.println("Esta casilla no está hipotecada.");
            return;
        }

        if(!(this.tipo.equals("solar") || this.tipo.equals("transporte") || this.tipo.equals("servicio"))) {
            System.out.println("Solo se pueden deshipotecar solares, servicio o transporte");
            return;
        }


        if (duenho.getFortuna() < hipoteca){
            System.out.println("No tienes suficiente dinero para deshipotecar esta propiedad, necesitas: " + hipoteca);
            return;
        }

        duenho.sumarFortuna(-hipoteca);
        this.hipotecada = false;
        System.out.println(duenho.getNombre() + " paga " + this.hipoteca + "€ y adquiere de vuelta " + this.nombre + ". Ahora puede recibir alquileres");
    }

    /*Método usado para comprar una casilla determinada. Parámetros:
     * - Jugador que solicita la compra de la casilla.
     * - Banca del monopoly (es el dueño de las casillas no compradas aún).*/
    public void comprarCasilla(Jugador solicitante, Jugador banca) {
        if (!(this.tipo.equals("solar") || this.tipo.equals("transporte") || this.tipo.equals("servicio"))) {
            System.out.println("Solo se pueden comprar solares, servicio o transporte");
            return;
        }

        if (solicitante.getFortuna() >= this.valor) {
            banca.eliminarPropiedad(this);
            solicitante.anhadirPropiedad(this);
            this.duenho = solicitante;
            solicitante.sumarFortuna(-this.valor);
            solicitante.sumarGastos(this.valor);

            System.out.println(solicitante.getNombre() + " ha comprado " + this.nombre + ". Fortuna actualizada: " + solicitante.getFortuna());

            //Cuando el jugador compra una casilla hace una inversión
            solicitante.modificarEstadistica(Valor.dineroInvertido, this.valor);
        } else {
            System.out.println(solicitante.getNombre() + " no tiene suficiente dinero para comprar " + this.nombre);
        }
    }
}
