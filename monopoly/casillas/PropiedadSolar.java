package monopoly.casillas;

import monopoly.edificios.*;
import monopoly.Valor;
import partida.Jugador;

import java.util.ArrayList;
import java.util.Iterator;

public class PropiedadSolar extends CasillaPropiedad {
    private boolean hipotecada; //Para saber si la casilla ha sido hipotecada
    private float hipoteca;
    private Grupo grupo; //Grupo al que pertenece el solar
    private ArrayList<Edificio> edificios;
    public static final String[] niveles = {"Propiedad", "Casa", "Hotel", "Piscina", "Pista de deporte"};
    private float[] precios_compra;         //longitud 4 para los precios de casa, hotel, piscina, pista de deporte
    private float[] precios_alquiler;       //longitud 5 para los precios de compra, casa, hotel, piscina, pista de deporte
    private int nivel;                      // para saber si es casa, hotel....
    private int numCasas;

    //Constructor específico para solares
    public PropiedadSolar(String nombre, int posicion, float valor, Jugador duenho) {
        super(nombre, posicion, valor, duenho);
        this.edificios = new ArrayList<>();
        this.nivel = 0;
        this.numCasas = 0;
        this.hipotecada = false;
        this.hipoteca = valor / 2;
        this.precios_compra = Valor.PRECIOS_COMPRA[posicion / 10];
    }

    public boolean getHipotecada() {
        return this.hipotecada;
    }

    public void setHipoteca(float hipoteca) {
        this.hipoteca = hipoteca;
    }

    public Grupo getGrupo() {
        return grupo;
    }

    public void setGrupo(Grupo grupo) {
        this.grupo = grupo;
    }

    public void setNivel(int valor) {
        this.nivel = valor;
    }

    public int getNivel() {
        return this.nivel;
    }


    //Nivel: 0-Casa, 1-Hotel, 2-Piscina, 3-Deporte
    public float obtenerPrecioCompra(int nivel) {

        return this.precios_compra[nivel];
    }

    //Nivel: 0-Normal, 1-Casa, 2-Hotel, 3-Piscina, 4-Deporte
    public float obtenerPrecioAlquiler(int nivel) {

        return this.precios_alquiler[nivel];
    }

    public int getNumCasas() {
        return this.numCasas;
    }

    public ArrayList<Edificio> getEdificios() {
        return edificios;
    }

    public void hipotecarCasilla(){
        if(hipotecada){
            System.out.println("Esta casilla ya está hipotecada.");
            return;
        }

        if (this.nivel > 0 || this.numCasas > 0 || !edificios.isEmpty()) {
            System.out.println("No puedes hipotecar esta propiedad porque tiene edificios. Véndelos si quieres hipotecarla.");
            return;
        }

        getDuenho().sumarFortuna(this.hipoteca);
        this.hipotecada = true;
        System.out.println(getDuenho().getNombre() + " recibe " + this.hipoteca + "€ por la hipoteca de " + this.getNombre() + ". No puede recibir alquileres ni edificar en el grupo " + this.grupo.getColorGrupo() + ".");
    }

    public void deshipotecarCasilla(){
        if(!hipotecada){
            System.out.println("Esta casilla no está hipotecada.");
            return;
        }

        if (getDuenho().getFortuna() < hipoteca){
            System.out.println("No tienes suficiente dinero para deshipotecar esta propiedad, necesitas: " + hipoteca);
            return;
        }

        getDuenho().sumarFortuna(-hipoteca);
        this.hipotecada = false;
        System.out.println(getDuenho().getNombre() + " paga " + this.hipoteca + "€ y adquiere de vuelta " + this.getNombre() + ". Ahora puede recibir alquileres");
    }

    public void anhadirPreciosAlquiler(float alquiler, float casa, float hotel, float piscina, float pista) {
        this.precios_alquiler = new float[]{alquiler, casa, hotel, piscina, pista};
    }

    //Para imprimir los precios de alquiler y compra
    public String obtenerPreciosComoString() {
        return "Valor: " + this.getValor() + ",\nAlquiler: " + this.precios_alquiler[0] + ",\n" +
                "Precio casa: " + this.precios_compra[0] + ",\nPrecio hotel: " + this.precios_alquiler[1] + ",\nPrecio piscina: " + this.precios_compra[2] + ",\nPrecio pista de deportes: " + this.precios_compra[3] + ",\n" +
                "Alquiler casa: " + this.precios_alquiler[1] + ",\nAlquiler hotel: " + this.precios_alquiler[2] + ",\nAlquiler piscina: " + this.precios_alquiler[3] + ",\nAlquiler pista de deportes: " + this.precios_alquiler[4] + "\n";
    }

    public void venderEdificios(String edificio, Jugador j, int cantidad) {
        int restantes = cantidad; //Edificios que faltan por vender
        int vendidos = 0; //Edificios vendidos

        if (cantidad > 1 && !edificio.equalsIgnoreCase("casas")) {
            System.out.println("Solo puedes vender 1 " + edificio);
            restantes = 1;
        }

        switch (edificio) {
            case "casas":
                if (nivel == 0 && numCasas > 0) {
                    Iterator<Edificio> iterator = edificios.iterator(); //Iterator para recorrer la lista edificios de forma segura (porque vamos a borrar al iterar)
                    while (iterator.hasNext()) { //Mientras el iterator tenga siguiente (haya más edificios en la lista)
                        Edificio e = iterator.next();
                        if (e instanceof Casa) {
                            j.sumarFortuna(e.getPrecio_compra());
                            iterator.remove(); //Se borra ese edificio de la lista edificios
                            numCasas--;
                            restantes--;
                            vendidos++;

                            if (restantes == 0) {
                                break;
                            }
                            if (numCasas == 0) {
                                break;
                            }
                        }
                    }
                    System.out.println("El jugador vende " + vendidos + " casas y obtiene " + vendidos * precios_compra[0] + "$");
                    this.numCasas = 0;
                    return;
                }

                System.out.println("El jugador no tiene casas que vender en " + this.getNombre());
                break;
            case "hotel":
                Iterator<Edificio> iterator = edificios.iterator();
                if (nivel == 1) {
                    while (iterator.hasNext()) { //Mientras el iterator tenga siguiente (haya más edificios en la lista)
                        Edificio e = iterator.next();
                        if (e instanceof Hotel) {
                            j.sumarFortuna(e.getPrecio_compra());
                            iterator.remove(); //Se borra ese edificio de la lista edificios
                            break;
                        }

                        System.out.println("El jugador vende 1 hotel y obtiene " + precios_compra[1] + "$");
                        this.nivel = 0;
                        this.numCasas = 0;
                        return;
                    }
                }

                System.out.println("El jugador no tiene hoteles que vender en " + this.getNombre());
                break;
            case "piscina":
                if (nivel == 2) {
                    Iterator<Edificio> iteratorPiscina = edificios.iterator();
                    while (iteratorPiscina.hasNext()) { //Mientras el iterator tenga siguiente (haya más edificios en la lista)
                        Edificio e = iteratorPiscina.next();
                        if (e instanceof Piscina) {
                            j.sumarFortuna(e.getPrecio_compra());
                            iteratorPiscina.remove(); //Se borra ese edificio de la lista edificios
                            break;
                        }
                    }

                    System.out.println("El jugador vende 1 piscina y obtiene " + precios_compra[2] + "$");
                    this.nivel = 0;
                    this.numCasas = 0;
                    return;
                }

                System.out.println("El jugador no tiene piscinas que vender en " + this.getNombre());
            case "pista_deporte":
                if (nivel == 3) {
                    Iterator<Edificio> iteratorPista = edificios.iterator();
                    while (iteratorPista.hasNext()) { //Mientras el iterator tenga siguiente (haya más edificios en la lista)
                        Edificio e = iteratorPista.next();
                        if (e instanceof PistaDeporte) {
                            j.sumarFortuna(e.getPrecio_compra());
                            iteratorPista.remove(); //Se borra ese edificio de la lista edificios
                            break;
                        }
                    }

                    System.out.println("El jugador vende 1 pista de deporte y obtiene " + precios_compra[3] + "$");
                    this.nivel = 0;
                    this.numCasas = 0;
                    return;
                }

                System.out.println("El jugador no tiene pistas de deporte que vender en " + this.getNombre());
            default:
                System.out.println("Edificio incorrecto, usa: 'casas', 'hotel', 'piscina' o 'pista_deporte'");
        }
    }

    public void edificarEdificios(String edificio, Jugador j) {
        if (this.grupo == null) {
            System.out.println("Esta casilla no tiene grupo por lo que no se puede edificar en ella");
            return;
        }

        if (!this.grupo.esDuenhoGrupo(j)) {
            System.out.println("El jugador no puede edificar aquí pues no posee el grupo.");
            return;
        }

        switch (edificio) {
            case "casa":
                if (this.nivel == 0 && this.numCasas < 4) {
                    if (j.getFortuna() < precios_compra[0]) {
                        System.out.println("El jugador no tiene suficiente dinero para adquirir una casa");
                        return;
                    }

                    j.sumarFortuna(precios_compra[0] * -1);
                    j.sumarGastos(precios_compra[0]);
                    this.edificios.add(new Casa(this, precios_compra[0], precios_alquiler[1]));
                    numCasas++;
                    System.out.println("Se ha construido una casa en " + this.getNombre() + " ahora hay: " + numCasas);
                    j.modificarEstadistica(Valor.dineroInvertido, precios_compra[0]);
                    return;
                }
                System.out.println("No se pueden construir mas casas en " + this.getNombre() + " porque ya hay 4.");
                break;
            case "hotel":
                if (this.nivel == 0 && this.numCasas == 4) {
                    if (j.getFortuna() < precios_compra[1]) {
                        System.out.println("El jugador no tiene suficiente dinero para adquirir un hotel");
                        return;
                    }
                    j.sumarFortuna(precios_compra[1] * -1);
                    j.sumarGastos(precios_compra[1]);
                    this.edificios.add(new Hotel( this, precios_compra[1], precios_alquiler[2]));

                    //Al crear hotel borramos las casas
                    edificios.removeIf(e -> e instanceof Casa);
                    nivel = 1;
                    numCasas = 0;
                    System.out.println("Se ha construido un hotel en " + this.getNombre());

                    j.modificarEstadistica(Valor.dineroInvertido, precios_compra[1]);
                    return;
                }
                System.out.println("No se puede construir un hotel en " + this.getNombre() + " porque no hay 4 casas.");
                break;
            case "piscina":
                if (this.nivel == 1) {
                    if (j.getFortuna() < precios_compra[2]) {
                        System.out.println("El jugador no tiene suficiente dinero para adquirir una piscina");
                        return;
                    }
                    j.sumarFortuna(precios_compra[2] * -1);
                    j.sumarGastos(precios_compra[2]);
                    this.edificios.add(new Piscina( this, precios_compra[2], precios_alquiler[3]));

                    nivel = 2;
                    System.out.println("Se ha construido una piscina en " + this.getNombre());
                    j.modificarEstadistica(Valor.dineroInvertido, precios_compra[2]);
                    return;
                }
                System.out.println("No se puede construir una piscina en " + this.getNombre() + " porque no hay un hotel.");
                break;
            case "pista_deporte":
                if (nivel == 4) {
                    if (j.getFortuna() < precios_compra[3]) {
                        System.out.println("El jugador no tiene suficiente dinero para adquirir una pista de deporte");
                        return;
                    }

                    j.sumarFortuna(precios_compra[3] * -1);
                    j.sumarGastos(precios_compra[3]);
                    this.edificios.add(new PistaDeporte(this, precios_compra[3], precios_alquiler[4]));

                    nivel = 3;
                    System.out.println("Se ha construido una pista de deporte en " + this.getNombre());
                    j.modificarEstadistica(Valor.dineroInvertido, precios_compra[3]);
                    return;
                }
                System.out.println("No se puede construir una pista de deporte en " + this.getNombre() + " porque no hay una piscina.");
                break;
            default:
                System.out.println("Edificio incorrecto, usa: 'casa', 'hotel', 'piscina' o 'pista_deporte'");
        }
    }

    public String obtenerEdificiosString() {
        StringBuilder sb = new StringBuilder();
        StringBuilder sbCasas = new StringBuilder();
        StringBuilder sbHoteles = new StringBuilder();
        StringBuilder sbPiscinas = new StringBuilder();
        StringBuilder sbPistas = new StringBuilder();

        sbCasas.append("[");
        sbHoteles.append("[");
        sbPiscinas.append("[");
        sbPistas.append("[");

        boolean primeraCasa = true;
        for (Edificio e : edificios) {
            if (e instanceof Casa) {
                if (!primeraCasa) sbCasas.append(", ");
                sbCasas.append(e.toString());
                primeraCasa = false;
            } else if (e instanceof Hotel) {
                sbHoteles.append(e.toString());
            } else if (e instanceof Piscina) {
                sbPiscinas.append(e.toString());
            } else if (e instanceof PistaDeporte) {
                sbPistas.append(e.toString());
            }
        }

        sbCasas.append("]");
        sbHoteles.append("]");
        sbPiscinas.append("]");
        sbPistas.append("]");

        //Si no hay edificios de un tipo, se imprime "-"
        String hotelesStr = sbHoteles.toString().equals("[]") ? "-" : sbHoteles.toString();
        String casasStr = sbCasas.toString().equals("[]") ? "-" : sbCasas.toString();
        String piscinasStr = sbPiscinas.toString().equals("[]") ? "-" : sbPiscinas.toString();
        String pistasStr = sbPistas.toString().equals("[]") ? "-" : sbPistas.toString();

        sb.append("{\nPropiedad: ").append(getNombre()).append(",\n")
                .append("casas: ").append(casasStr).append(",\n")
                .append("hoteles: ").append(hotelesStr).append(",\n")
                .append("piscinas: ").append(piscinasStr).append(",\n")
                .append("pistasDeDeporte: ").append(pistasStr).append(",\n")
                .append("alquiler: ").append(getValor()).append("\n}");

        return sb.toString();
    }

    //Implementar métodos abstractos
    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada) {
        //Si la casilla tiene dueño y no es el jugador actual ni la banca
        if (getDuenho() != null && !this.getDuenho().equals(actual) && !this.getDuenho().equals(banca)) {

            if (hipotecada) { //Si está hipotecada, no se paga alquiler
                return true;
            }

            //Calcular alquiler base + edificios
            float alquiler = this.precios_alquiler[0];
            for (Edificio e : this.edificios) {
                alquiler += e.getPrecio_alquiler();
            }

            //Verificar si puede pagar
            if (actual.getFortuna() >= alquiler) {
                //PAGAR ALQUILER
                actual.sumarFortuna(-alquiler);
                this.getDuenho().sumarFortuna(alquiler);
                this.sumarRentabilidad(alquiler);
                System.out.println(actual.getNombre() + " paga " + alquiler + " a " + this.getDuenho().getNombre());

                //Estadísticas
                actual.modificarEstadistica(Valor.pagoDeAlquileres, alquiler);
                getDuenho().modificarEstadistica(Valor.cobroDeAlquileres, alquiler);
                return true;
            } else {
                //NO PUEDE PAGAR -> crear pago pendiente
                System.out.println(actual.getNombre() + " no puede pagar el alquiler de " + this.getNombre());
                System.out.println("Prueba a hipotecar o vender edificios. Recuerda que puedes usar el comando 'bancarrota' para declararte en bancarrota y abandonar la partida.");
                actual.anhadirPagoPendiente(new Jugador.PagoPendiente(
                        this.getDuenho(),
                        alquiler,
                        Valor.cobroDeAlquileres,
                        Valor.pagoDeAlquileres
                ));
                return false;
            }
        }
        return true;
    }

    @Override
    public String infoCasilla() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n")
                .append("tipo: solar,\n")
                .append("grupo: ").append(grupo != null ? grupo.getColorGrupo() : "Sin grupo").append(",\n")
                .append("propietario: ").append(getDuenho() != null ? getDuenho().getNombre() : "Banca").append(",\n")
                .append("hipotecada: ").append(hipotecada).append(",\n")
                .append("valor hipoteca: ").append(hipoteca).append(",\n")
                .append(obtenerPreciosComoString())
                .append("}");
        return sb.toString();
    }
}
