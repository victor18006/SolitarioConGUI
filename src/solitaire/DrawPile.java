package solitaire;

import DeckOfCards.CartaInglesa;
import solitaireGUI.Pila;

/**
 * Modela un mazo de cartas de solitario.
 * @author Cecilia Curlango
 * @version 2025
 */
public class DrawPile {
    private Pila<CartaInglesa> cartas;
    private int cuantasCartasSeEntregan = 3;

    public DrawPile() {
        DeckOfCards.Mazo mazo = new DeckOfCards.Mazo();
        // Convertir el ArrayList a Pila
        cartas = new Pila<>();
        for (CartaInglesa carta : mazo.getCartas()) {
            cartas.push(carta);
        }
        setCuantasCartasSeEntregan(3);
    }


    /**
     * Establece cuantas cartas se sacan cada vez.
     * Puede ser 1 o 3 normalmente.
     * @param cuantasCartasSeEntregan
     */
    public void setCuantasCartasSeEntregan(int cuantasCartasSeEntregan) {
        this.cuantasCartasSeEntregan = cuantasCartasSeEntregan;
    }

    /**
     * Regresa la cantidad de cartas que se sacan cada vez.
     * @return cantidad de cartas que se entregan
     */
    public int getCuantasCartasSeEntregan() {
        return cuantasCartasSeEntregan;
    }

    /**
     * Retirar una cantidad de cartas. Este método se utiliza al inicio
     * de una partida para cargar las cartas de los tableaus.
     * Si se tratan de remover más cartas de las que hay,
     * se provocará un error.
     * @param cantidad de cartas que se quieren a retirar
     * @return cartas retiradas
     */
    public Pila<CartaInglesa> getCartas(int cantidad) {
        Pila<CartaInglesa> retiradas = new Pila<>();
        for (int i = 0; i < cantidad; i++) {
            retiradas.push(cartas.pop());
        }
        return retiradas;
    }

    /**
     * Retira y entrega las cartas del monton. La cantidad que retira
     * depende de cuántas cartas quedan en el montón y serán hasta el máximo
     * que se configuró inicialmente.
     * @return Cartas retiradas.
     */
    public Pila<CartaInglesa> retirarCartas() {
        Pila<CartaInglesa> retiradas = new Pila<>();
        int maximoARetirar = cartas.size() < cuantasCartasSeEntregan ? cartas.size() : cuantasCartasSeEntregan;

        for (int i = 0; i < maximoARetirar; i++) {
            CartaInglesa retirada = cartas.remove(0);
            retirada.makeFaceUp();
            retiradas.push(retirada);
        }
        return retiradas;
    }

    /**
     * Indica si aún quedan cartas para entregar.
     * @return true si hay cartas, false si no.
     */
    public boolean hayCartas() {
        return cartas.size() > 0;
    }

    public CartaInglesa verCarta() {
        CartaInglesa regresar = null;
        if (!cartas.pila_vacia()) {
            regresar = cartas.peek();
        }
        return regresar;
    }
    /**
     * Agrega las cartas recibidas al monton y las voltea
     * para que no se vean las caras.
     * @param cartasAgregar cartas que se agregan
     */
    public void recargar(Pila<CartaInglesa> cartasAgregar) {
        // Primero, invertir el orden de las cartas para que queden en el orden correcto
        Pila<CartaInglesa> cartasInvertidas = new Pila<>();
        Pila<CartaInglesa> temp = new Pila<>();

        // Transferir a pila temporal (ya están invertidas por la naturaleza LIFO)
        while (!cartasAgregar.pila_vacia()) {
            temp.push(cartasAgregar.pop());
        }

        // Transferir de vuelta para restaurar el orden original
        while (!temp.pila_vacia()) {
            CartaInglesa carta = temp.pop();
            carta.makeFaceDown();
            cartasInvertidas.push(carta);
        }

        cartas = cartasInvertidas;
    }

    @Override
    public String toString() {
        if (cartas.pila_vacia()) {
            return "-E-";
        }
        return "@";
    }


    public Pila<CartaInglesa> emptyPile() {
        Pila<CartaInglesa> todasLasCartas = new Pila<>();
        while (!cartas.pila_vacia()) {
            todasLasCartas.push(cartas.pop());
        }
        return todasLasCartas;
    }

    public void addCartas(Pila<CartaInglesa> nuevasCartas) {
        while (!nuevasCartas.pila_vacia()) {
            cartas.push(nuevasCartas.pop());
        }
    }
}