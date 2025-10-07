package partida;


import java.util.Random;

public class Dado {
    //El dado solo tiene un atributo en nuestro caso: su valor.
    private int valor;

    //Metodo para simular lanzamiento de un dado: devolverá un valor aleatorio entre 1 y 6.
    public int hacerTirada() {
        // pilar dos numeros aleatorios entre 1 y 6, permitir meter los números directamente
        Random rand = new Random();

        //next int da un entero entre 0 y el argumento-1. 6+1 para que llegue al 6 y 6+1+1 para que llegue al siete porque no puede sacar 0
        int n = rand.nextInt(6+1+1) + 1;
        return n;

    }

}
