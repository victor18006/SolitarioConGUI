package solitaireGUI;

import DeckOfCards.CartaInglesa;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import solitaire.TableauDeck;

public class TableauPileView extends VBox {
    private TableauDeck tableauDeck;
    private Rectangle emptyPileIndicator;

    public TableauPileView(TableauDeck tableauDeck) {
        this.tableauDeck = tableauDeck;
        initializePile();
        updateView();
        setupEventHandlers();
    }

    //Aquí controla donde va la pila de cartas
    private void initializePile() {
        setSpacing(-100); // REDUCIDO la superposición
        //setPadding(new javafx.geometry.Insets(5));
        setPrefSize(70, 300); // REDUCIDO el ancho y alto
        //setStyle("-fx-border-color: #ddd; -fx-border-radius: 6px; -fx-background-color: #2f913c;");
        setStyle("-fx-background-color: #2f913c");

        // Indicador de pila vacía - REDUCIDO
        emptyPileIndicator = new Rectangle(80, 120, Color.TRANSPARENT);
        emptyPileIndicator.setStroke(Color.valueOf("#5eab68"));
        emptyPileIndicator.getStrokeDashArray().addAll(10.0, 5.0);
        emptyPileIndicator.setArcWidth(8);
        emptyPileIndicator.setArcHeight(8);
        emptyPileIndicator.setVisible(false);

        getChildren().add(emptyPileIndicator);
    }

    public void updateView() {
        getChildren().removeIf(node -> node instanceof CardView);

        if (tableauDeck.isEmpty()) {
            emptyPileIndicator.setVisible(true);
        } else {
            emptyPileIndicator.setVisible(false);
            for (CartaInglesa carta : tableauDeck.getCards()) {
                CardView cardView = new CardView(carta);
                getChildren().add(cardView);
            }
        }
    }

    private void setupEventHandlers() {
        setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                // Encontrar el índice de este tableau
                int tableauIndex = findTableauIndex();
                if (tableauIndex != -1) {
                    SolitaireView parentView = findParentSolitaireView();
                    if (parentView != null) {
                        parentView.getController().handleTableauDoubleClick(tableauIndex);
                    }
                }
            }
        });
    }

    private int findTableauIndex() {
        // Buscar este tableau en la lista de tableaus del juego
        SolitaireView parentView = findParentSolitaireView();
        if (parentView != null) {
            for (int i = 0; i < 7; i++) {
                if (parentView.getController().getGame().getTableau().get(i) == this.tableauDeck) {
                    return i;
                }
            }
        }
        return -1;
    }

    private SolitaireView findParentSolitaireView() {
        // Buscar la SolitaireView padre en la jerarquía de nodos
        javafx.scene.Node parent = getParent();
        while (parent != null && !(parent instanceof SolitaireView)) {
            parent = parent.getParent();
        }
        return (SolitaireView) parent;
    }

    public TableauDeck getTableauDeck() {
        return tableauDeck;
    }
}