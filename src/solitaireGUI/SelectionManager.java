package solitaireGUI;

public class SelectionManager {
    private Pila<CardView> selectedCards = new Pila<>();
    private GameController controller;

    public SelectionManager(GameController controller) {
        this.controller = controller;
    }

    public void selectCard(CardView card) {
        clearSelection();
        selectedCards.push(card);
        card.setSelected(true);
    }

    public void clearSelection() {
        while (!selectedCards.pila_vacia()) {
            CardView card = selectedCards.pop();
            card.setSelected(false);
        }
    }

    public boolean hasSelection() {
        return !selectedCards.pila_vacia();
    }

    public CardView getSelectedCard() {
        return selectedCards.pila_vacia() ? null : selectedCards.peek();
    }

    public void tryMoveSelectedCardTo(PileType pileType, int pileIndex) {
        if (hasSelection()) {
            CardView card = getSelectedCard();
            System.out.println("Intentando mover " + card.getCarta() + " a " + pileType + " " + pileIndex);
            controller.tryMoveCard(card.getCarta(), pileType, pileIndex);
            clearSelection();
        }
    }
}