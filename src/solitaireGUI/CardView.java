package solitaireGUI;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import DeckOfCards.CartaInglesa;
import DeckOfCards.Palo;

public class CardView extends StackPane {
    private CartaInglesa carta;
    private boolean selected = false;
    private Rectangle selectionBorder;
    private double mouseX, mouseY;
    private double oldX, oldY;
    private boolean isDraggable;

    // Dimensiones de la carta (3/4 del tamaño original de 80x120)
    private static double CARD_WIDTH = 80;   // 80 * 0.5 = 40
    private static double CARD_HEIGHT = 120;  // 120 * 0.5 = 60

    // Factor de aumento para el texto
    private static double TEXT_SCALE_FACTOR = 1.5;

    public CardView(CartaInglesa carta) {
        this.carta = carta;
        this.isDraggable = carta.isFaceup();
        initializeCard();
        setupEventHandlers();
    }

    /**
     * Método para establecer los tamaños de la carta
     */
    public static void setCardSize(double width, double height) {
        CARD_WIDTH = width;
        CARD_HEIGHT = height;
    }

    private void initializeCard() {
        setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0.75, 0.75);");

        // Borde de selección (proporcional al tamaño de la carta)
        selectionBorder = new Rectangle(CARD_WIDTH + 2, CARD_HEIGHT + 2, Color.TRANSPARENT);
        selectionBorder.setStroke(Color.GOLD);
        selectionBorder.setStrokeWidth(CARD_WIDTH / 30); // Proporcional al ancho
        selectionBorder.setArcWidth(CARD_WIDTH * 0.15);  // 12% del ancho
        selectionBorder.setArcHeight(CARD_HEIGHT * 0.10); // 10% del alto
        selectionBorder.setVisible(false);

        // Parte trasera de la carta (volteada)
        Rectangle cardBack = new Rectangle(CARD_WIDTH, CARD_HEIGHT, Color.DARKBLUE);
        cardBack.setArcWidth(CARD_WIDTH * 0.125);  // 12.5% del ancho
        cardBack.setArcHeight(CARD_HEIGHT * 0.083); // 8.3% del alto
        cardBack.setStroke(Color.BLACK);

        // Parte frontal de la carta
        Rectangle frontRect = new Rectangle(CARD_WIDTH - 2, CARD_HEIGHT - 2, Color.WHITE);
        frontRect.setArcWidth(CARD_WIDTH * 0.125);  // 12.5% del ancho
        frontRect.setArcHeight(CARD_HEIGHT * 0.083); // 8.3% del alto
        frontRect.setStroke(Color.BLACK);

        // Texto principal de la carta (centrado)
        Text mainCardText = new Text(getCardText());
        double baseFontSize = CARD_HEIGHT * 0.1167; // Tamaño base proporcional
        double enlargedFontSize = baseFontSize * TEXT_SCALE_FACTOR; // 50% más grande
        mainCardText.setFont(Font.font("Arial", FontWeight.BOLD, enlargedFontSize));

        // Texto en la esquina superior izquierda (más pequeño)
        Text cornerCardText = new Text(getCardText());
        double cornerFontSize = baseFontSize * 0.7; // 70% del tamaño base
        cornerCardText.setFont(Font.font("Arial", FontWeight.BOLD, cornerFontSize));

        // Posicionar el texto de la esquina
        cornerCardText.setTranslateX(-CARD_WIDTH * 0.35); // Mover a la izquierda
        cornerCardText.setTranslateY(-CARD_HEIGHT * 0.35); // Mover hacia arriba

        // Establecer color según el palo
        Color textColor;
        if (carta.getPalo() == Palo.CORAZON || carta.getPalo() == Palo.DIAMANTE) {
            textColor = Color.RED;
        } else {
            textColor = Color.BLACK;
        }

        mainCardText.setFill(textColor);
        cornerCardText.setFill(textColor);

        // Mostrar la cara correcta
        if (carta.isFaceup()) {
            getChildren().addAll(frontRect, mainCardText, cornerCardText, selectionBorder);
        } else {
            getChildren().addAll(cardBack, selectionBorder);
        }
    }

    private void setupEventHandlers() {
        // Evento para seleccionar carta
        setOnMouseClicked(e -> {
            if (carta.isFaceup()) {
                toggleSelection();
                e.consume();
            }
        });

        // Drag and drop básico
        if (isDraggable) {
            setOnMousePressed(e -> {
                mouseX = e.getSceneX();
                mouseY = e.getSceneY();
                oldX = getLayoutX();
                oldY = getLayoutY();
                toFront();
            });

            setOnMouseDragged(e -> {
                double deltaX = e.getSceneX() - mouseX;
                double deltaY = e.getSceneY() - mouseY;
                relocate(oldX + deltaX, oldY + deltaY);
            });

            setOnMouseReleased(e -> {
                relocate(oldX, oldY);
            });
        }
    }

    private String getCardText() {
        String valueStr;
        switch (carta.getValor()) {
            case 11: valueStr = "J"; break;
            case 12: valueStr = "Q"; break;
            case 13: valueStr = "K"; break;
            case 14: valueStr = "A"; break;
            default: valueStr = String.valueOf(carta.getValor());
        }

        String suitStr;
        switch (carta.getPalo()) {
            case TREBOL: suitStr = "♣"; break;
            case DIAMANTE: suitStr = "♦"; break;
            case CORAZON: suitStr = "♥"; break;
            case PICA: suitStr = "♠"; break;
            default: suitStr = "";
        }

        return valueStr + suitStr;
    }

    public void toggleSelection() {
        //selected = !selected;
        //selectionBorder.setVisible(selected);
        //selectionBorder.setStroke(selected ? Color.GOLD : Color.TRANSPARENT);
    }

    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) {
        this.selected = selected;
        selectionBorder.setVisible(selected);
        selectionBorder.setStroke(selected ? Color.GOLD : Color.TRANSPARENT);
    }
    public CartaInglesa getCarta() { return carta; }
    public void setDraggable(boolean draggable) { this.isDraggable = draggable; }

    // Métodos para obtener las dimensiones
    public static double getCardWidth() { return CARD_WIDTH; }
    public static double getCardHeight() { return CARD_HEIGHT; }

    /**
     * Método para obtener la relación de aspecto de la carta
     * @return relación ancho/alto
     */
    public static double getAspectRatio() {
        return CARD_WIDTH / CARD_HEIGHT;
    }

    /**
     * Método para establecer el factor de escala del texto
     * @param factor factor de escala (1.0 = 100%, 1.5 = 150%, etc.)
     */
    public static void setTextScaleFactor(double factor) {
        TEXT_SCALE_FACTOR = factor;
    }

    /**
     * Método para obtener el factor de escala actual del texto
     * @return factor de escala actual
     */
    public static double getTextScaleFactor() {
        return TEXT_SCALE_FACTOR;
    }
}