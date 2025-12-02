package monopoly.casillas;

import partida.*;
import java.util.ArrayList;


public class Grupo {

    //Atributos
    private ArrayList<PropiedadSolar> miembros; //PropiedadSolares miembros del grupo.
    private String colorGrupo; //Color del grupo
    private int numPropiedadSolares; //Número de PropiedadSolares del grupo.

    //
    // colores: marron(1,2), azul(3,4,5), morado(6,7,8), beis(9-11), rojo(12-14), amarillo(15-17), verde(18-20), violeta(21,22)
    //Constructor vacío.
    public Grupo() {
    }

    /*Constructor para cuando el grupo está formado por DOS PropiedadSolarS:
    * Requiere como parámetros las dos PropiedadSolares miembro y el color del grupo.
     */
    public Grupo(PropiedadSolar cas1, PropiedadSolar cas2, String colorGrupo) {
        this.miembros = new ArrayList<>();
        this.colorGrupo = colorGrupo;
        this.miembros.add(cas1);
        this.miembros.add(cas2);
        cas1.setGrupo(this);
        cas2.setGrupo(this);
        this.numPropiedadSolares = 2;
    }

    /*Constructor para cuando el grupo está formado por TRES PropiedadSolarS:
    * Requiere como parámetros las tres PropiedadSolares miembro y el color del grupo.
     */
    public Grupo(PropiedadSolar cas1, PropiedadSolar cas2, PropiedadSolar cas3, String colorGrupo) {
        this.miembros = new ArrayList<>();
        this.colorGrupo = colorGrupo;
        this.miembros.add(cas1);
        this.miembros.add(cas2);
        this.miembros.add(cas3);
        cas1.setGrupo(this);
        cas2.setGrupo(this);
        cas3.setGrupo(this);
        this.numPropiedadSolares = 3;
    }

    public String getColorGrupo() {
        return colorGrupo;
    }

    public ArrayList<PropiedadSolar> getMiembros() {
        return miembros;
    }


    /* Método que añade una PropiedadSolar al array de PropiedadSolares miembro de un grupo.
    * Parámetro: PropiedadSolar que se quiere añadir.
     */
    public void anhadirPropiedadSolar(PropiedadSolar miembro) {
    if(!this.miembros.contains(miembro))
        this.miembros.add(miembro);
    }

    /*Método que comprueba si el jugador pasado tiene en su haber todas las PropiedadSolares del grupo:
    * Parámetro: jugador que se quiere evaluar.
    * Valor devuelto: true si es dueño de todas las PropiedadSolares del grupo, false en otro caso.
     */
    public boolean esDuenhoGrupo(Jugador jugador) {
        boolean resultado = true;
        for(PropiedadSolar PropiedadSolar : miembros) {
            resultado &= (PropiedadSolar.getDuenho() == jugador) && !PropiedadSolar.getHipotecada(); //Si la PropiedadSolar está hipotecada no cuenta y no se puede edificar en ese grupo
        }
        return resultado;
    }

}
