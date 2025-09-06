package solitaireGUI;

import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;

public abstract class PileView extends StackPane {
    protected VBox cardsContainer;
    protected Rectangle emptyPileIndicator;

    public PileView() {
        setPrefSize(80, 120); // REDUCIDO de 80x120 a 60x90
        initializePile();
    }

    private void initializePile() {
        cardsContainer = new VBox();
        cardsContainer.setSpacing(-15); // REDUCIDO el espaciado

        emptyPileIndicator = new Rectangle(80, 120, Color.TRANSPARENT); // REDUCIDO
        emptyPileIndicator.setStroke(Color.valueOf("#5eab68"));
        //emptyPileIndicator.getStrokeDashArray().addAll(10.0, 5.0);
        emptyPileIndicator.setArcWidth(8);
        emptyPileIndicator.setArcHeight(8);

        getChildren().addAll(emptyPileIndicator, cardsContainer);
    }

    public abstract void updateView();
}