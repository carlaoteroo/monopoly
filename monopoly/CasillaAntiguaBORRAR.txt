package monopoly;

import monopoly.edificios.Edificio;
import partida.*;

import java.util.ArrayList;


public class CasillaAntiguaBORRAR {
    //Atributos:
    private String nombre; //Nombre de la casilla
    private int posicion; //Posición que ocupa la casilla en el tablero (entero entre 1 y 40)..
    private Jugador duenho; //Dueño de la casilla (por defecto sería la banca).
    private ArrayList<Avatar> avatares; //Avatares que están situados en la casilla.
    private int contadorVisitas = 0; //Número de veces que han caído en esa casilla.
    private float rentabilidadAcumulada = 0; //Dinero recibido por esa casilla.

    //Constructores:
    public CasillaAntiguaBORRAR() {
    }//Parámetros vacíos

    /*Constructor para casillas tipo Solar, Servicios o Transporte:
     * Parámetros: nombre casilla, tipo (debe ser solar, serv. o transporte), posición en el tablero, valor y dueño.
     */
    public CasillaAntiguaBORRAR(String nombre, String tipo, int posicion, float valor, Jugador duenho) {
        if (!(tipo.equals("solar") || tipo.equals("servicio") || tipo.equals("transporte"))) {
            System.out.println("❗❗Tipo incorrecto introducido en la casilla " + nombre);
            return;
        }
        this.avatares = new ArrayList<>();
        this.edificios = new ArrayList<>();
        this.nombre = nombre;
        this.tipo = tipo;
        this.posicion = posicion;
        this.precios_compra = Valor.PRECIOS_COMPRA[(posicion) / 10];
    }

    /*Constructor utilizado para inicializar las casillas de tipo IMPUESTOS.
     * Parámetros: nombre, posición en el tablero, impuesto establecido y dueño.
     */
    public CasillaAntiguaBORRAR(String nombre, int posicion, float impuesto, Jugador duenho) {
        this.tipo = "impuesto";
        this.nombre = nombre;
        this.posicion = posicion;
    }

    /*Constructor utilizado para crear las otras casillas (Suerte, Caja de comunidad y Especiales):
     * Parámetros: nombre, tipo de la casilla (será uno de los que queda), posición en el tablero y dueño.
     */
    public CasillaAntiguaBORRAR(String nombre, String tipo, int posicion, Jugador duenho) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.posicion = posicion;
    }

    public Jugador getDuenho() {
        return duenho;
    }

    public void setDuenho(Jugador duenho) {
        this.duenho = duenho;
    }

    public String getTipo() {
        return tipo;
    }

    public int getPosicion() {
        return posicion;
    }

    public ArrayList<Avatar> getAvatares() {
        return avatares;
    }

    public void incrementarVisitas() {
        this.contadorVisitas++;
    }

    public int getContadorVisitas() {
        return this.contadorVisitas;
    }

    public String getNombre() {
        return nombre;
    }

    //Método utilizado para añadir un avatar al array de avatares en casilla.
    public void anhadirAvatar(Avatar av) {
        //Si la lista de avatares no ha sido inicializada, la creamos
        if (this.avatares == null) {
            this.avatares = new ArrayList<>();
        }
        //Añadimos el avatar a la lista si no está ya
        if (!this.avatares.contains(av)) {
            this.avatares.add(av);
        }
    }

    //Método utilizado para eliminar un avatar del array de avatares en casilla.
    public void eliminarAvatar(Avatar av) {
        //Si la lista no se inicializo no hacemos nada
        if (this.avatares == null) {
            return;
        } else {
            //Si la lista existe, eliminamos el avatar
            this.avatares.remove(av);
        }
    }


    /*Método para evaluar qué hacer en una casilla concreta. Parámetros:
     * - Jugador cuyo avatar está en esa casilla.
     * - La banca (para ciertas comprobaciones).
     * - El valor de la tirada: para determinar impuesto a pagar en casillas de servicios.
     * Valor devuelto: true en caso de ser solvente (es decir, de cumplir las deudas), y false
     * en caso de no cumplirlas.*/
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        switch (this.tipo.toLowerCase()) {
            //AQUI CREO QUE SOLAR,TRANSPORTE E SERVICIO TEÑEN EXACTAMENTE O MISMO CODIGO DENTRO ENTONCES PODRIAMOS UNIFICALO PERO SON AS 00:39🙏
            case "solar":
                if (this.duenho != null && !this.duenho.equals(actual) && !this.duenho.equals(banca)) { //La casilla pertenece a otro jugador: pagar alquiler
                    float alquiler = 0;

                    if (this.precios_alquiler != null) {
                        alquiler = this.precios_alquiler[0];
                        for (Edificio ed : this.edificios) {
                            alquiler += ed.getPrecio_alquiler();
                        }

                    } else {
                        alquiler = 0;
                    }

                    if (hipotecada) { //LA CASILLA ESTA HIPOTECADA, ENTONCES SI OTRO JUGADOR CAE AQUÍ NO PAGA
                        return true;
                    }

                    if (actual.getMultiplicador_proximo_pago() != 1) {  //esto es para la carta
                        alquiler *= actual.getMultiplicador_proximo_pago();
                        actual.resetMultiplicador_proximo_pago();
                    }

                    if (actual.getFortuna() >= alquiler) {
                        actual.sumarFortuna(-alquiler); //Restamos el alquiler a la fortuna del jugador
                        this.duenho.sumarFortuna(alquiler); //Sumamos el alquiler al dueño
                        this.sumarRentabilidad(alquiler);
                        System.out.println(actual.getNombre() + " paga " + alquiler + " a " + this.duenho.getNombre());

                        actual.modificarEstadistica(Valor.pagoDeAlquileres, alquiler);
                        duenho.modificarEstadistica(Valor.cobroDeAlquileres, alquiler);
                    } else {
                        System.out.println(actual.getNombre() + " no puede pagar el alquiler de " + this.nombre);
                        System.out.println("Prueba a hipotecar o vender edificios. Recuerda que puedes usar el comando 'bancarrota' para declararte en bancarrota y abandonar la partida.");
                        actual.anhadirPagoPendiente(new Jugador.PagoPendiente(this.duenho, alquiler, Valor.cobroDeAlquileres, Valor.pagoDeAlquileres));
                        return false;
                    }
                }
                break;
            case "transporte":
                if (this.duenho != null && !this.duenho.equals(actual) && !this.duenho.equals(banca)) { //La casilla pertenece a otro jugador: pagar alquiler
                    float alquiler = this.getValor();

                    if (hipotecada) { //LA CASILLA ESTA HIPOTECADA, ENTONCES SI OTRO JUGADOR CAE AQUÍ NO PAGA
                        return true;
                    }

                    if (actual.getFortuna() >= alquiler) {
                        actual.sumarFortuna(-alquiler);
                        this.duenho.sumarFortuna(alquiler);
                        this.sumarRentabilidad(alquiler);
                        System.out.println(actual.getNombre() + " paga " + alquiler + " a " + this.duenho.getNombre());

                        actual.modificarEstadistica(Valor.pagoDeAlquileres, alquiler);
                        duenho.modificarEstadistica(Valor.cobroDeAlquileres, alquiler);
                    } else {
                        System.out.println(actual.getNombre() + " no puede pagar el alquiler de " + this.nombre);
                        System.out.println("Prueba a hipotecar o vender edificios. Recuerda que puedes usar el comando 'bancarrota' para declararte en bancarrota y abandonar la partida.");
                        actual.anhadirPagoPendiente(new Jugador.PagoPendiente(this.duenho, alquiler, Valor.cobroDeAlquileres, Valor.pagoDeAlquileres));
                        return false;
                    }
                }
                break;
            case "servicio":
                if (this.duenho != null && !this.duenho.equals(actual) && !this.duenho.equals(banca)) { //La casilla pertenece a otro jugador: pagar alquiler
                    float alquiler = 4 * tirada * Valor.FACTOR_SERVICIO;

                    if (hipotecada) { //LA CASILLA ESTA HIPOTECADA, ENTONCES SI OTRO JUGADOR CAE AQUÍ NO PAGA
                        return true;
                    }

                    if (actual.getFortuna() >= alquiler) {
                        actual.sumarFortuna(-alquiler);
                        this.duenho.sumarFortuna(alquiler);
                        this.sumarRentabilidad(alquiler);
                        System.out.println(actual.getNombre() + " paga " + alquiler + " a " + this.duenho.getNombre());

                        actual.modificarEstadistica(Valor.pagoDeAlquileres, alquiler);
                        duenho.modificarEstadistica(Valor.cobroDeAlquileres, alquiler);
                    } else {
                        System.out.println(actual.getNombre() + " no puede pagar el alquiler de " + this.nombre);
                        System.out.println("Prueba a hipotecar o vender edificios. Recuerda que puedes usar el comando 'bancarrota' para declararte en bancarrota y abandonar la partida.");
                        actual.anhadirPagoPendiente(new Jugador.PagoPendiente(this.duenho, alquiler, Valor.cobroDeAlquileres, Valor.pagoDeAlquileres));
                        return false;
                    }
                }
                break;
            case "impuesto":
                if (actual.getFortuna() >= impuesto) {
                    actual.sumarFortuna(-this.impuesto);
                    System.out.println(actual.getNombre() + " paga impuesto de " + this.impuesto);
                    actual.modificarEstadistica(Valor.pagoTasasEImpuestos, this.impuesto);
                } else {
                    System.out.println(actual.getNombre() + "no puede pagar el impuesto de " + this.impuesto);
                    System.out.println("Prueba a hipotecar o vender edificios. Recuerda que puedes usar el comando 'bancarrota' para declararte en bancarrota y abandonar la partida.");
                    actual.anhadirPagoPendiente(new Jugador.PagoPendiente(this.duenho, this.impuesto, Valor.cobroDeAlquileres, Valor.pagoTasasEImpuestos));
                    return false;
                }
                break;
        }
        return true;
    }

    /*Método para añadir valor a una casilla. Utilidad:
     * - Sumar valor a la casilla de parking.
     * - Sumar valor a las casillas de solar al no comprarlas tras cuatro vueltas de todos los jugadores.
     * Este método toma como argumento la cantidad a añadir del valor de la casilla.*/
    public void sumarValor(float suma) {
        this.valor += suma;
    }

    /*Método para mostrar información sobre una casilla.
     * Devuelve una cadena con información específica de cada tipo de casilla.*/
    public String infoCasilla() {
        //Casillas suerte, irCarcel, caja comunidad no se describen
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");

        switch (this.tipo) {
            case "solar":
                sb.append("tipo: solar,\n");
                sb.append("grupo: ").append(this.grupo.getColorGrupo()).append(",\n");
                sb.append("propietario: ").append(this.duenho.getNombre()).append(",\n");
                sb.append(this.obtenerPreciosComoString());
                break;
            case "impuesto":
                sb.append("tipo: impuesto,\n");
                sb.append("a pagar: ").append(this.impuesto).append("\n");
                break;
            case "especial": //Carcel, parking, salida, irCarcel
                switch (this.nombre) {
                    case "parking":
                        sb.append("bote: ").append(this.valor).append(",\n");
                        sb.append("jugadores: ").append(imprimirJugadoresEnCasilla()).append("\n");
                        break;
                    case "carcel":
                        sb.append("salir: 500000,\n");
                        sb.append("jugadores: ").append(imprimirJugadoresEnCarcel()).append("\n");
                        break;
                    case "salida": //NO SE DESCRIBEN
                    case "ircarcel":
                        break;
                    default:
                        break;
                }
            case "transporte":
            case "servicio":
                sb.append("tipo: ").append(this.tipo).append(",\n");
                sb.append("valor: ").append(this.valor).append(",\n");
                sb.append("propietario: ").append(this.duenho.getNombre()).append("\n");
                break;

            case "caja": //NO SE DESCRIBEN
            case "suerte":
                break;
        }
        sb.append("}");
        return sb.toString();
    }

    private String imprimirJugadoresEnCasilla() {
        if (this.avatares == null || this.avatares.isEmpty()) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder("[");
        String separador = "";  //Se inicializa vacío

        for (Avatar avatar : this.avatares) {
            sb.append(separador).append(avatar.obtenerJugador().getNombre());
            separador = ", ";  //Después del primer nombre se pone coma
        }

        sb.append("]");
        return sb.toString();
    }

    /* Método para mostrar información de una casilla en venta.
     * Valor devuelto: texto con esa información.
     */
    public String casEnVenta() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n").append("nombre: ").append(this.getNombre()).append("tipo: ").append(this.tipo).append(", ");
        if (tipo.equalsIgnoreCase("solar") && grupo != null) {
            sb.append("\ngrupo: ").append(grupo.getColorGrupo()).append(",");
        }
        //Mostramos el valor
        sb.append("\nvalor: ").append(this.getValor()).append("\n}");
        return sb.toString();
    }
}
