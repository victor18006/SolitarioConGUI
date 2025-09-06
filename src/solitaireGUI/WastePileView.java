package solitaireGUI;
// WastePileView.java
import solitaire.WastePile;

public class WastePileView extends PileView {
    private WastePile wastePile;

    public WastePileView(WastePile wastePile) {
        this.wastePile = wastePile;
        updateView();
        setupEventHandlers();
    }

    @Override
    public void updateView() {
        cardsContainer.getChildren().clear();

        if (wastePile.hayCartas()) {
            CardView cardView = new CardView(wastePile.verCarta());
            cardsContainer.getChildren().add(cardView);
        }
    }

    private void setupEventHandlers() {
        setOnMouseClicked(event -> {
            // Lógica para waste pile
            System.out.println("Waste pile clicked");
        });
    }
}