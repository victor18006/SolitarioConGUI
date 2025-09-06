package solitaireGUI;

// DrawPileView.java
import solitaire.DrawPile;

public class DrawPileView extends PileView {
    private DrawPile drawPile;

    public DrawPileView(DrawPile drawPile) {
        this.drawPile = drawPile;
        updateView();
        setupEventHandlers();
    }

    @Override
    public void updateView() {
        cardsContainer.getChildren().clear();

        if (drawPile.hayCartas()) {
            // Mostrar carta volteada
            CardView cardView = new CardView(drawPile.verCarta());
            cardsContainer.getChildren().add(cardView);
        }
    }

    private void setupEventHandlers() {
        setOnMouseClicked(event -> {
            // Lógica para robar cartas
            System.out.println("Draw pile clicked");
        });
    }
}