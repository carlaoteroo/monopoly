package partida;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;


import monopoly.*;
import monopoly.casillas.*;
import monopoly.edificios.Edificio;
import monopoly.exepciones.ArgumentoInvalido;
import monopoly.exepciones.DineroInsuficiente;
import monopoly.exepciones.ErrorInterno;
import monopoly.exepciones.Excepcion;

public class Jugador {

    //Atributos:
    private String nombre; //Nombre del jugador.
    private Avatar avatar; //Avatar que tiene en la partida.
    private float fortuna; //Dinero que posee.
    private float gastos; //Gastos realizados a lo largo del juego.
    private boolean enCarcel; //Será true si el jugador está en la carcel
    private int tiradasCarcel; //Cuando está en la carcel, contará las tiradas sin éxito que ha hecho allí para intentar salir (se usa para limitar el número de intentos).
    private int vueltas; //Cuenta las vueltas dadas al tablero.
    private ArrayList<Casilla> propiedades; //Propiedades que posee el jugador.
    private Casilla casilla;
    private HashMap<String, Float> estadisticas;
    private ArrayList<PagoPendiente> pagosPendientes;
    private int multiplicador_proximo_pago = 1;
    private boolean no_cobrar_proxima_salida = false;
    private boolean puede_volver_tirar = false;
    private ArrayList<Trato> tratosPropuestos = new ArrayList<>();

    //Constructor vacío. Se usará para crear la banca.
    public Jugador() {
        this.estadisticas = new HashMap<>();
    }

    /*Constructor principal. Requiere parámetros:
     * Nombre del jugador, tipo del avatar que tendrá, casilla en la que empezará y ArrayList de
     * avatares creados (usado para dos propósitos: evitar que dos jugadores tengan el mismo nombre y
     * que dos avatares tengan mismo ID). Desde este constructor también se crea el avatar.
     */
    public Jugador(String nombre, String tipoAvatar, Casilla inicio, ArrayList<Avatar> avCreados) throws ArgumentoInvalido {

        for (Avatar av : avCreados) {
            if (av.obtenerJugador().nombre.equalsIgnoreCase(nombre)) {
                throw new ArgumentoInvalido("Nombre repetido.");
            }
        }

        this.nombre = nombre;
        this.avatar = new Avatar(tipoAvatar, this, inicio, avCreados);
        this.fortuna = Valor.FORTUNA_INICIAL;
        this.enCarcel = false;
        this.casilla = inicio;
        this.propiedades = new ArrayList<>();
        this.estadisticas = new HashMap<>();

        //Iniciamos estadisticas a 0
        estadisticas.put(Valor.dineroInvertido, 0f);
        estadisticas.put(Valor.pagoTasasEImpuestos, 0f);
        estadisticas.put(Valor.pagoDeAlquileres, 0f);
        estadisticas.put(Valor.cobroDeAlquileres, 0f);
        estadisticas.put(Valor.pasarPorCasillaDeSalida, 0f);
        estadisticas.put(Valor.premiosInversionesOBote, 0f);
        estadisticas.put(Valor.vecesEnLaCarcel, 0f);

        this.pagosPendientes = new ArrayList<>();
    }

    public String getNombre() {
        return this.nombre;
    }

    public Casilla getCasilla() {
        return this.casilla;
    }

    //Esto crea una clase que solo sirve para guardar datos. En este caso el dinero pendiente, el destinatario y el concepto para añadir a las estadisticas
    public record PagoPendiente(Jugador jugador, float cantidad, String conceptoReceptor, String conceptoEmisor) {
    }

    public float getFortuna() {
        return this.fortuna;
    }

    public float getGastos() {
        return this.gastos;
    }

    public boolean getNo_cobrar_proxima_salida() {
        return no_cobrar_proxima_salida;
    }

    public void setNo_cobrar_proxima_salida(boolean no_cobrar_proxima_salida) {
        this.no_cobrar_proxima_salida = no_cobrar_proxima_salida;
    }

    public Avatar getAvatar() {
        return this.avatar;
    }

    public HashMap<String, Float> getEstadisticas() {
        return estadisticas;
    }

    public boolean getEnCarcel() {
        return this.enCarcel;
    }

    public int getTiradasCarcel() {
        return this.tiradasCarcel;
    }

    public boolean tienePagosPendientes() {
        return !this.pagosPendientes.isEmpty();
    }

    public float obtenerTotalPendiente() {
        float total = 0;
        for (PagoPendiente p : pagosPendientes)
            total += p.cantidad;
        return total;
    }

    public String pagarPendientes() {
        if (fortuna < obtenerTotalPendiente())
            throw new DineroInsuficiente(nombre + " no tiene dinero para resolver los pagos pendientes.");

        StringBuilder mensaje_final = new StringBuilder();

        for (PagoPendiente p : pagosPendientes) {
            p.jugador.sumarFortuna(p.cantidad);
            this.sumarFortuna(-p.cantidad);
            p.jugador.modificarEstadistica(p.conceptoReceptor, p.cantidad);
            this.modificarEstadistica(p.conceptoEmisor, p.cantidad);
            mensaje_final.append(nombre).append(" paga a ").append(p.jugador.nombre).append(" ").append(p.cantidad).append("$\n");
        }
        pagosPendientes.clear();
        return mensaje_final.toString();
    }

    public void agregarTratoPropuesto(Trato t) {
        if (tratosPropuestos == null) {
            tratosPropuestos = new ArrayList<>();
        }
        tratosPropuestos.add(t);
    }

    public ArrayList<Trato> getTratosPropuestos() {
        if (tratosPropuestos == null) {
            tratosPropuestos = new ArrayList<>();
        }
        return tratosPropuestos;
    }

    public boolean getpuede_volver_tirar() {
        return puede_volver_tirar;
    }

    public void setpuede_volver_tirar(boolean valor) {
        this.puede_volver_tirar = valor;
    }

    public void setMultiplicador_proximo_pago(int i) {
        multiplicador_proximo_pago = i;
    }

    public int getMultiplicador_proximo_pago() {
        return multiplicador_proximo_pago;
    }

    public void resetMultiplicador_proximo_pago() {
        multiplicador_proximo_pago = 1;
    }

    public void anhadirPagoPendiente(PagoPendiente p) {
        pagosPendientes.add(p);
    }

    public int getVueltas() {
        return this.vueltas;
    }

    public ArrayList<Casilla> getPropiedades() {
        return this.propiedades;
    }

    public void setTiradasCarcel(int tiradasCarcel) {
        this.tiradasCarcel = tiradasCarcel;
    }

    public void setEnCarcel(boolean enCarcel) {
        this.enCarcel = enCarcel;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setVueltas(int vueltas) {
        this.vueltas = vueltas;
    }

    public void setCasilla(Casilla casilla) {
        this.casilla = casilla;
    }

    //Otros métodos:
    //Método para añadir una propiedad al jugador. Como parámetro, la casilla a añadir.
    public void anhadirPropiedad(Casilla casilla) {
        if (propiedades == null) {
            return;
        }
        if (!propiedades.contains(casilla))
            this.propiedades.add(casilla);
    }

    //Método para eliminar una propiedad del arraylist de propiedades de jugador.
    public void eliminarPropiedad(Casilla casilla) {
        if (propiedades == null) {
            return;
        }
        if (propiedades.contains(casilla))
            this.propiedades.remove(casilla);
    }

    //Método para añadir fortuna a un jugador
    //Como parámetro se pide el valor a añadir. Si hay que restar fortuna, se pasaría un valor negativo.
    public void sumarFortuna(float valor) {
        this.fortuna += valor;
    }

    public void modificarEstadistica(String indice, float valor) throws Excepcion {
        if (!estadisticas.containsKey(indice))
            throw new ErrorInterno("NO EXISTE LA CLAVE " + indice + " EN ESTADÍSTICAS DE JUGADOR");

        estadisticas.put(indice, estadisticas.get(indice) + valor);
    }

    //
    //Parámetro: valor a añadir a los gastos del jugador (será el precio de un solar, impuestos pagados...).
    public void sumarGastos(float valor) {
        this.gastos += valor;
    }

    /*Método para establecer al jugador en la cárcel.
     * Se requiere disponer de las casillas del tablero para ello (por eso se pasan como parámetro).*/
    public void encarcelar(ArrayList<ArrayList<Casilla>> pos) {
        this.casilla.eliminarAvatar(this.avatar);
        Casilla carcel = pos.get(1).get(0); // la carcel es el primer elemento del oeste
        carcel.anhadirAvatar(this.avatar);
        //this.avatar.setLugar() = carcel;
        this.casilla = carcel;
        this.casilla.anhadirAvatar(this.avatar);
        this.avatar.setLugar(carcel);
        this.enCarcel = true;
        this.tiradasCarcel = 0;
        modificarEstadistica(Valor.vecesEnLaCarcel, 1);
    }

    public void setFortuna(float f) {
        this.fortuna = f;
    }

    public String informacionBasica() {
        return "{\n" +
                "nombre: " + this.nombre + "\n" +
                "avatar: " + this.avatar.getId() +
                "\n}";
    }

    @Override
    public String toString() {
        DecimalFormat df = new DecimalFormat("#,###.0"); //para que imprima los floats como 15,000,000.0 en vez de 1.5E5

        return "{\n" +
                "nombre: " + this.nombre + ",\n" +
                "avatar: " + this.avatar.getId() + ",\n" +
                "fortuna: " + df.format(this.fortuna) + "$,\n" +
                "propiedades: " + obtenerStringPropiedades() + ",\n" +
                "hipotecas: " + obtenerStringHipotecas() + ",\n" +
                "edificios: " + obtenerStringEdificios() + "\n" +
                "}";
    }

    private String obtenerStringPropiedades() {
        if (this.propiedades == null || this.propiedades.isEmpty()) {
            return "[]"; //Si no tiene propiedades devuelve el array vacío
        }

        StringBuilder sb = new StringBuilder("[");
        boolean primero = true;

        for (Casilla casilla : this.propiedades) {
            if (!primero) {
                sb.append(", ");  //Añade coma antes de cada elemento excepto del primero
            }
            sb.append(casilla.getNombre());
            primero = false;  //Después del primer elemento, ya no es el primero
        }

        sb.append("]");
        return sb.toString(); //Se convierte el StringBuilder a String
    }

    private String obtenerStringHipotecas() {
        StringBuilder sb = new StringBuilder("[");
        String separador = "";

        for (Casilla c : propiedades) {
            if (c instanceof PropiedadSolar solar) {
                if (solar.getHipotecada()) {
                    sb.append(separador).append(c.getNombre());
                    separador = ", ";
                }
            }
        }
        sb.append("]");

        return sb.toString();
    }

    private String obtenerStringEdificios() {
        if (this.propiedades.isEmpty()) {
            return "[]"; //Si no tiene propiedades devuelve el array vacío
        }
        StringBuilder sb = new StringBuilder("[");
        String separador = "";

        for (Casilla casilla : this.propiedades) {
            if (casilla instanceof PropiedadSolar solar) {
                for (Edificio e : solar.getEdificios()) {
                    sb.append(separador).append(e.toString());
                    separador = ", ";
                }
            }
        }
        sb.append("]");
        return sb.toString();
    }

    public void bancarrota(Jugador duenho) {

        //Le damos las propiedades al duenho
        for (Casilla propiedad : this.propiedades) {
            propiedad.setDuenho(duenho);
            duenho.anhadirPropiedad(propiedad);
        }
        this.propiedades.clear();

        //Le damos el dinero que le quedaba
        duenho.sumarFortuna(this.fortuna);
        this.fortuna = 0;

        //hay que eliminar al jugador
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Jugador jugador = (Jugador) o;
        return Objects.equals(nombre, jugador.nombre);
    }
}

