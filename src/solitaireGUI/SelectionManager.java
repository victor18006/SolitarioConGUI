package solitaireGUI;

import java.util.ArrayList;
import java.util.List;

public class SelectionManager {
    private List<CardView> selectedCards = new ArrayList<>();
    private GameController controller;

    public SelectionManager(GameController controller) {
        this.controller = controller;
    }

    public void selectCard(CardView card) {
        clearSelection();
        selectedCards.add(card);
        card.setSelected(true);
    }

    public void clearSelection() {
        for (CardView card : selectedCards) {
            card.setSelected(false);
        }
        selectedCards.clear();
    }

    public boolean hasSelection() {
        return !selectedCards.isEmpty();
    }

    public CardView getSelectedCard() {
        return selectedCards.isEmpty() ? null : selectedCards.get(0);
    }

    public void tryMoveSelectedCardTo(PileType pileType, int pileIndex) {
        if (hasSelection()) {
            CardView card = getSelectedCard();
            System.out.println("Intentando mover " + card.getCarta() + " a " + pileType + " " + pileIndex);
            //CORREGIDO: tryMoveCard en lugar de tryMoveCard
            controller.tryMoveCard(card.getCarta(), pileType, pileIndex);
            clearSelection();
        }
    }
}