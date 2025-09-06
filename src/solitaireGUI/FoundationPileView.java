package solitaireGUI;

import javafx.scene.paint.Color;
import solitaire.FoundationDeck;

public class FoundationPileView extends PileView {
    private FoundationDeck foundationDeck;

    public FoundationPileView(FoundationDeck foundationDeck) {
        this.foundationDeck = foundationDeck;
        updateView();
        setupEventHandlers();
    }

    @Override
    public void updateView() {
        cardsContainer.getChildren().clear();

        if (foundationDeck.estaVacio()) {
            emptyPileIndicator.setFill(Color.TRANSPARENT);
        } else {
            CardView cardView = new CardView(foundationDeck.getUltimaCarta());
            cardsContainer.getChildren().add(cardView);
        }
    }

    private void setupEventHandlers() {
        setOnMouseClicked(event -> {
            // Lógica para manejar clics en foundation
            System.out.println("Foundation clicked");
        });
    }
}