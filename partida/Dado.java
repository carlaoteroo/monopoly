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
    }

    private int clamp(int min, int value, int max){
        if(value < min){
            return min;
        }
        else if(value > max){
            return max;
        }
        return value;
    }

    //Forzar valor del dado
    public void forzarValor(int i){
        this.valor = clamp(1, i, 6);
    }

    public int getValor() {
        return valor;
    }
}
