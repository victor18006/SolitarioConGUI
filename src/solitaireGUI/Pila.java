package solitaireGUI;

import java.util.Iterator;

public class Pila<T> implements Iterable<T>{
    private T[] pila;
    private int tope;

    public Pila(){
        this.tope=-1;
        this.pila=(T[]) new Object[5000];
    }

    public Pila(int max){
        this.tope=-1;
        this.pila=(T[]) new Object[max];
    }

    public void push(T dato){
        if(pila_llena()) System.out.println("\nDesbordamiento\n");
        else {
            tope++;
            pila[tope]=dato;
        }
    }

    public T pop(){
        T dato=null;
        if(pila_vacia()) System.out.println("\nSubesbordamiento\n");
        else {
            dato=pila[tope];
            tope--;
        }
        return dato;
    }

    //Método peek() - Mira el elemento superior sin removerlo
    public T peek() {
        if(pila_vacia()) {
            System.out.println("\nPila vacía - no hay elemento para ver\n");
            return null;
        }
        return pila[tope];
    }

    public boolean pila_llena(){
        if(tope==pila.length-1) return true;
        else{
            return false;
        }
    }

    public boolean pila_vacia(){
        if(tope==-1) return true;
        else{
            return false;
        }
    }

    public int size() {
        return tope + 1;
    }

    // Implementación del iterador
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private int indice = 0;

            @Override
            public boolean hasNext() {
                return indice <= tope;
            }

            @Override
            public T next() {
                return pila[indice++];
            }
        };
    }

    public void addAll(Iterable<T> elementos) {
        for (T elemento : elementos) {
            this.push(elemento);
        }
    }

    public T get(int index) {
        if (index < 0 || index > tope) {
            throw new IndexOutOfBoundsException("Índice fuera de rango: " + index);
        }
        return pila[index];
    }

    public T remove(int index) {
        if (index < 0 || index >= size()) {
            throw new IndexOutOfBoundsException("Índice fuera de rango: " + index);
        }

        Pila<T> temp = new Pila<>();
        T elementoRemovido = null;
        int posicionActual = size() - 1; // El tope es la posición más alta

        // Sacar elementos hasta llegar al índice deseado
        while (posicionActual > index) {
            temp.push(this.pop());
            posicionActual--;
        }

        // Remover el elemento en el índice
        elementoRemovido = this.pop();

        // Devolver los elementos temporales a la pila original
        while (!temp.pila_vacia()) {
            this.push(temp.pop());
        }

        return elementoRemovido;
    }

    /**
     * Método remove(0) específico para remover del fondo
     */
    public T removeFromBottom() {
        return remove(0);
    }
}