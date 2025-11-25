package monopoly;

import partida.*;
import java.util.ArrayList;


class Grupo {

    //Atributos
    private ArrayList<CasillaAntiguaBORRAR> miembros; //Casillas miembros del grupo.
    private String colorGrupo; //Color del grupo
    private int numCasillas; //Número de casillas del grupo.

    //
    // colores: marron(1,2), azul(3,4,5), morado(6,7,8), beis(9-11), rojo(12-14), amarillo(15-17), verde(18-20), violeta(21,22)
    //Constructor vacío.
    public Grupo() {
    }

    /*Constructor para cuando el grupo está formado por DOS CASILLAS:
    * Requiere como parámetros las dos casillas miembro y el color del grupo.
     */
    public Grupo(CasillaAntiguaBORRAR cas1, CasillaAntiguaBORRAR cas2, String colorGrupo) {
        this.miembros = new ArrayList<>();
        this.colorGrupo = colorGrupo;
        this.miembros.add(cas1);
        this.miembros.add(cas2);
        cas1.setGrupo(this);
        cas2.setGrupo(this);
        this.numCasillas = 2;
    }

    /*Constructor para cuando el grupo está formado por TRES CASILLAS:
    * Requiere como parámetros las tres casillas miembro y el color del grupo.
     */
    public Grupo(CasillaAntiguaBORRAR cas1, CasillaAntiguaBORRAR cas2, CasillaAntiguaBORRAR cas3, String colorGrupo) {
        this.miembros = new ArrayList<>();
        this.colorGrupo = colorGrupo;
        this.miembros.add(cas1);
        this.miembros.add(cas2);
        this.miembros.add(cas3);
        cas1.setGrupo(this);
        cas2.setGrupo(this);
        cas3.setGrupo(this);
        this.numCasillas = 3;
    }

    public String getColorGrupo() {
        return colorGrupo;
    }

    public ArrayList<CasillaAntiguaBORRAR> getMiembros() {
        return miembros;
    }


    /* Método que añade una casilla al array de casillas miembro de un grupo.
    * Parámetro: casilla que se quiere añadir.
     */
    public void anhadirCasilla(CasillaAntiguaBORRAR miembro) {
    if(!this.miembros.contains(miembro))
        this.miembros.add(miembro);
    }

    /*Método que comprueba si el jugador pasado tiene en su haber todas las casillas del grupo:
    * Parámetro: jugador que se quiere evaluar.
    * Valor devuelto: true si es dueño de todas las casillas del grupo, false en otro caso.
     */
    public boolean esDuenhoGrupo(Jugador jugador) {
        boolean resultado = true;
        for(CasillaAntiguaBORRAR casilla : miembros) {
            resultado &= (casilla.getDuenho() == jugador) && !casilla.getHipotecada(); // si la casilla esta hipotecada no cuenta y no se puede edificar en ese grupo
        }
        return resultado;
    }

}
