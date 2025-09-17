package solitaire;

import DeckOfCards.CartaInglesa;
import solitaireGUI.Pila;

/**
 * Modela el montículo donde se colocan las cartas
 * que se extraen de Draw pile.
 *
 * @author (Cecilia Curlango Rosas)
 * @version (2025-2)
 */
public class WastePile {
    private Pila<CartaInglesa> cartas;

    public WastePile() {
        cartas = new Pila<>();
    }

    public void addCartas(Pila<CartaInglesa> nuevas) {
        cartas.addAll(nuevas);
    }

    public Pila<CartaInglesa> emptyPile() {
        Pila<CartaInglesa> pile = new Pila<>();
        if (!cartas.pila_vacia()) {
            pile.addAll(cartas);
            cartas = new Pila<>();
        }
        return pile;
    }

    /**
     * Obtener la última carta sin removerla.
     * @return Carta que está encima. Si está vacía, es null.
     */
    public CartaInglesa verCarta() {
        CartaInglesa regresar = null;
        if (!cartas.pila_vacia()) {
            regresar = cartas.peek();
        }
        return regresar;
    }
    public CartaInglesa getCarta() {
        CartaInglesa regresar = null;
        if (!cartas.pila_vacia()) {
            regresar = cartas.pop();
        }
        return regresar;
    }

    @Override
    public String toString() {
        StringBuilder stb = new StringBuilder();
        if (cartas.pila_vacia()) {
            stb.append("---");
        } else {
            CartaInglesa regresar = cartas.peek();
            regresar.makeFaceUp();
            stb.append(regresar.toString());
        }
        return stb.toString();
    }

    public boolean hayCartas() {
        return !cartas.pila_vacia();
    }

    public int sizeCartas() {
        return cartas.size();
    }
}