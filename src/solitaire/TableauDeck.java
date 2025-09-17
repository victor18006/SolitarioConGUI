package solitaire;

import DeckOfCards.CartaInglesa;
import solitaireGUI.Pila;

/**
 * Modela un montículo donde se ponen las cartas
 * de por valor, alternando el color.
 *
 * @author Cecilia M. Curlango
 * @version 2025
 */
public class TableauDeck {
    Pila<CartaInglesa> cartas = new Pila<>();
    private int numberUpDown;
    private int startIndexUndo;

    /**
     * Carga las cartas iniciales y voltea la última.
     *
     * @param cartas iniciales
     */
    public void inicializar(Pila<CartaInglesa> cartas) {
        this.cartas = cartas;
        // voltear la última carta recibida
        CartaInglesa ultima = cartas.peek();
        ultima.makeFaceUp();
        numberUpDown = 0;
        startIndexUndo = 0;
    }

    /**
     * Remove cards starting from the one with a specified value.
     *
     * @param value of starting card to remove
     * @return removed cards or empty ArrayList if it is not possible to remove.
     */
    public Pila<CartaInglesa> removeStartingAt(int value) {
        Pila<CartaInglesa> removed = new Pila<>();

        // Encontrar el índice de la carta con el valor específico
        int startIndex = -1;
        for (int i = 0; i < cartas.size(); i++) {
            CartaInglesa carta = cartas.get(i);
            if (carta.isFaceup() && carta.getValor() == value) {
                startIndex = i;
                break;
            }
        }
        startIndexUndo = cartas.size()-startIndex;

        if (startIndex == -1) {
            throw new RuntimeException("No se encontró carta con valor " + value);
        }

        // Remover todas las cartas desde startIndex hasta el final
        // (esto incluye el bloque completo de cartas visibles)
        for (int i = cartas.size() - 1; i >= startIndex; i--) {
            removed.push(cartas.remove(i));
        }

        // Invertir la pila para mantener el orden correcto
        Pila<CartaInglesa> correctOrder = new Pila<>();
        while (!removed.pila_vacia()) {
            correctOrder.push(removed.pop());
        }

        return correctOrder;
    }

    public CartaInglesa viewCardStartingAt(int value) {
        CartaInglesa cartaConElValorDeseado = null;
        for (CartaInglesa next : cartas) {
            if (next.isFaceup()) {
                if (next.getValor() <= value) {
                    cartaConElValorDeseado = next;
                    break;
                }
            }
        }
        return cartaConElValorDeseado;
    }

    /**
     * Agrega una carta volteada al montículo. Sólo la agrega si:
     * A) es la siguiente carta en la secuencia
     * B) está vacio y la carta es un Rey
     *
     * @param carta que se intenta almancenar
     * @return true si se pudo guardar la carta, false si no
     */
    public boolean agregarCarta(CartaInglesa carta) {
        boolean agregado = false;

        if (sePuedeAgregarCarta(carta)) {
            carta.makeFaceUp();
            cartas.push(carta);
            agregado = true;
        }
        return agregado;
    }

    /**
     * Obtener la última carta del montículo sin removerla
     *
     * @return la carta que está al final, null si estaba vacio
     */
    CartaInglesa verUltimaCarta() {
        CartaInglesa ultimaCarta = null;
        if (!cartas.pila_vacia()) {
            ultimaCarta = cartas.peek();
        }
        return ultimaCarta;
    }

    /**
     * Remover la última carta del montículo.
     *
     * @return la carta que removió, null si estaba vacio
     */
    /*CartaInglesa removerUltimaCarta() {
        CartaInglesa ultimaCarta = null;
        if (!cartas.pila_vacia()) {
            ultimaCarta = cartas.pop();
            if (!cartas.pila_vacia()) {
                // voltea la siguiente carta del tableau
                cartas.peek().makeFaceUp();
                numberUpDown = 1;
            }else{
                numberUpDown = 2;
            }
        }
        return ultimaCarta;
    }*/
    CartaInglesa removerUltimaCarta() {
        CartaInglesa ultimaCarta = null;
        if (!cartas.pila_vacia()) {
            ultimaCarta = cartas.pop();
            if (!cartas.pila_vacia()) {
                CartaInglesa nuevaUltima = cartas.peek();
                // SOLO voltear si está boca abajo
                if (!nuevaUltima.isFaceup()) {
                    nuevaUltima.makeFaceUp();
                    numberUpDown = 1;  // Sí se volteó
                    System.out.println("CARTA 1 UP 2 DOWN  " + numberUpDown);
                } else {
                    numberUpDown = 2;  // No se volteó (ya estaba boca arriba)
                    System.out.println("CARTA 1 UP 2 DOWN  " + numberUpDown);
                }
            } else {
                numberUpDown = 2;  // Tableau quedó vacío
            }
        }
        return ultimaCarta;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        if (cartas.pila_vacia()) {
            builder.append("---");
        } else {
            for (CartaInglesa carta : cartas) {
                builder.append(carta.toString());
            }
        }
        return builder.toString();
    }

    /**
     * Agrega un bloque de cartas al Tableau si la primera carta de las cartas recibidas
     * es de color alterno a la última carta del tableau y también es la siguiente.
     *
     * @param cartasRecibidas
     * @return true si se pudo agregar el bloque, false si no
     */
    //Método usando solo pilas para agregar bloque de cartas :)
    public boolean agregarBloqueDeCartas(Pila<CartaInglesa> cartasRecibidas) {
        if (cartasRecibidas.pila_vacia()) return false;

        // 1. Validar solo la primera carta (la base)
        Pila<CartaInglesa> temp = new Pila<>();
        CartaInglesa cartaBase = null;

        // Transferir a temp y obtener la carta base
        while (!cartasRecibidas.pila_vacia()) {
            CartaInglesa carta = cartasRecibidas.pop();
            temp.push(carta);
            cartaBase = carta; // La última carta será la base
        }

        // Validar carta base con el destino
        if (cartaBase == null || !sePuedeAgregarCarta(cartaBase)) {
            // Restaurar
            while (!temp.pila_vacia()) {
                cartasRecibidas.push(temp.pop());
            }
            return false;
        }

        // 2. Si la base es válida, agregar TODO el bloque
        while (!temp.pila_vacia()) {
            cartas.push(temp.pop());
        }
        return true;
    }

    /**
     * Indica si está vacío  el Tableau
     *
     * @return true si no tiene cartas restantes, false si tiene cartas.
     */
    public boolean isEmpty() {
        return cartas.pila_vacia();
    }

    /**
     * Verifica si la carta que recibe puede ser la siguiente del tableau actual.
     *
     * @param cartaInicialDePrueba
     * @return true si puede ser la siguiente, false si no
     */
    public boolean sePuedeAgregarCarta(CartaInglesa cartaInicialDePrueba) {
        boolean resultado = false;
        if (!cartas.pila_vacia()) {
            CartaInglesa ultima = cartas.peek();
            if (!ultima.getColor().equals(cartaInicialDePrueba.getColor())) {
                if (ultima.getValor() == cartaInicialDePrueba.getValor() + 1) {
                    resultado = true;
                }
            }
        } else {
            // Está vacio el tableau, solo se puede agregar la cara si es rey
            if (cartaInicialDePrueba.getValor() == 13) {
                resultado = true;
            }
        }
        return resultado;
    }

    /**
     * Obtiene la última carta del Tableau sin removerla.
     * @return última carta, null si no hay cartas
     */
    public CartaInglesa getUltimaCarta() {
        CartaInglesa ultimaCarta = null;
        if (!cartas.pila_vacia()) {
            ultimaCarta = cartas.peek();
        }
        return ultimaCarta;
    }

    public Pila<CartaInglesa> getCards() {
        return cartas;
    }

    public CartaInglesa getUltimaCartaUndo(){
        return removerUltimaCarta();
    }

    public int sizeCartas() {
        return cartas.size();
    }

    public boolean agregarCartaUndo(CartaInglesa carta) {
        // Sin validaciones, simplemente agrega la carta
        carta.makeFaceUp();
        cartas.push(carta);
        return true;
    }

    public int getNumberUpDown(){
        return numberUpDown;
    }

    public CartaInglesa getVerUltimaCartaUndo() {
        return verUltimaCarta();
    }

    public int getStartIndexUndo() {
        return startIndexUndo;
    }
}