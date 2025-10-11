package partida;


import java.util.Random;

public class Dado {
    //El dado solo tiene un atributo en nuestro caso: su valor.
    private int valor; //valor actual del dado
    private Random rand = new Random();

    public Dado(){
        rand = new Random();
        valor = 1; //valor inicial
    }

    //Tirada aleatoria
    public int hacerTirada() {
        this.valor = rand.nextInt(6)+1; //entero entre 1 y 6

        return this.valor;

        /*// pilar dos numeros aleatorios entre 1 y 6, permitir meter los números directamente
        Random rand = new Random();

        //next int da un entero entre 0 y el argumento-1. 6+1 para que llegue al 6 y 6+1+1 para que llegue al siete porque no puede sacar 0
        int n = rand.nextInt(6+1+1) + 1;
        return n;*/

    }

    //Forzar valor del dado
    public void forzarValor(int i){
        if (i<1 || i>6){
            System.out.println("Inválido");
        }
        this.valor = i;
    }

    public int  getValor() {
        return valor;
    }
}
