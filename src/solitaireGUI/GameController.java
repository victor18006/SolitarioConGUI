package solitaireGUI;

import DeckOfCards.CartaInglesa;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import solitaire.SolitaireGame;
import solitaire.TableauDeck;
import java.lang.reflect.Field;

public class GameController {
    private SelectionManager selectionManager;
    private SolitaireGame game;
    private SolitaireView view;
    private TextArea messageArea;
    private TextField commandInput;
    private String pendingOperation = null;
    private int pendingSourceTableau = -1;

    public GameController(SolitaireGame game, SolitaireView view) {
        this.game = game;
        this.view = view;
        this.selectionManager = new SelectionManager(this);
    }

    public void setMessageArea(TextArea messageArea) {
        this.messageArea = messageArea;
    }

    public void setCommandInput(TextField commandInput) {
        this.commandInput = commandInput;
    }

    public void handleMenuSelection(char selection) {
        switch (selection) {
            case 'A':
                handleWasteToFoundation();
                break;
            case 'B':
                handleDrawCard();
                break;
            case 'C':
                handleReloadDrawPile();
                break;
            case 'D':
                showMessage("¿Qué tableau? (1-7) para mover a Foundation", false);
                pendingOperation = "FOUNDATION";
                break;
            case 'E':
                showMessage("¿Qué tableau ORIGEN? (1-7) para mover a otro tableau", false);
                pendingOperation = "TABLEAU_SOURCE";
                break;
            case 'F':
                showMessage("¿Qué tableau? (1-7) para mover desde Waste", false);
                pendingOperation = "WASTE_TO_TABLEAU";
                break;
            case 'Q':
                handleExit();
                break;
            default:
                showMessage("Opción no válida. Use A-F o Q", true);
        }
    }

    public void handleNumberInput(int number) {
        if (pendingOperation != null) {
            switch (pendingOperation) {
                case "FOUNDATION":
                    handleTableauToFoundation(number);
                    pendingOperation = null;
                    break;

                case "TABLEAU_SOURCE":
                    pendingSourceTableau = number;
                    showMessage("¿Qué tableau DESTINO? (1-7)", false);
                    pendingOperation = "TABLEAU_DEST";
                    break;

                case "TABLEAU_DEST":
                    handleTableauToTableau(pendingSourceTableau, number);
                    pendingSourceTableau = -1;
                    pendingOperation = null;
                    break;

                case "WASTE_TO_TABLEAU":
                    handleWasteToTableau(number);
                    pendingOperation = null;
                    break;
            }
        } else {
            showMessage("Primero seleccione una operación (A-F)", true);
        }
    }

    public void handleWasteToFoundation() {
        try {
            if (game.moveWasteToFoundation()) {
                showMessage("Carta movida de Waste a Foundation", false);
                view.updateView();
                checkGameCompletion();
            } else {
                showMessage("No se puede mover de Waste a Foundation", true);
            }
        } catch (Exception e) {
            showMessage("Error al mover: " + e.getMessage(), true);
        }
    }

    public void handleDrawCard() {
        try {
            if (game.getDrawPile().hayCartas()) {
                game.drawCards();
                view.updateView();
                //showMessage("Cartas robadas", false);
                showMessage("", false);

                // Mostrar cuántas cartas quedan usando reflexión
                Field cartasField = game.getDrawPile().getClass().getDeclaredField("cartas");
                cartasField.setAccessible(true);

                @SuppressWarnings("unchecked")
                solitaireGUI.Pila<CartaInglesa> drawCartas =
                        (solitaireGUI.Pila<CartaInglesa>) cartasField.get(game.getDrawPile());

                showMessage("", false);

            } else if (game.getWastePile().hayCartas()) {
                showMessage("Mazo vacío. Use 'C' para recargar con el Waste", true);
            } else {
                showMessage("No hay más cartas", true);
            }
        } catch (Exception e) {
            showMessage("Error al robar cartas: " + e.getMessage(), true);
        }
    }

    public void handleReloadDrawPile() {
        try {
            // Verificar si el draw pile está vacío usando el método disponible
            if (game.getDrawPile().hayCartas()) {
                showMessage("Solo puede recargar cuando el mazo de robar está completamente vacío", true);
                return;
            }

            if (game.getWastePile().hayCartas()) {
                // Usar el método que ya existe en SolitaireGame
                game.reloadDrawPile();
                showMessage("Mazo recargado con cartas del Waste", false);
                view.updateView();
            } else {
                showMessage("No hay cartas en el Waste para recargar", true);
            }
        } catch (Exception e) {
            showMessage("Error al recargar: " + e.getMessage(), true);
        }
    }

    public void handleTableauToFoundation(int tableauNumber) {
        try {
            if (tableauNumber < 1 || tableauNumber > 7) {
                showMessage("Tableau debe ser entre 1-7", true);
                return;
            }

            if (game.moveTableauToFoundation(tableauNumber)) {
                showMessage("Carta movida de Tableau " + tableauNumber + " a Foundation", false);
                view.updateView();
                checkGameCompletion();
            } else {
                showMessage("No se puede mover de Tableau " + tableauNumber + " a Foundation", true);
            }
        } catch (Exception e) {
            showMessage("Error al mover: " + e.getMessage(), true);
        }
    }

    public void handleWasteToTableau(int tableauNumber) {
        try {
            if (tableauNumber < 1 || tableauNumber > 7) {
                showMessage("Tableau debe ser entre 1-7", true);
                return;
            }

            if (game.moveWasteToTableau(tableauNumber)) {
                showMessage("Carta movida de Waste a Tableau " + tableauNumber, false);
                view.updateView();
                checkGameCompletion();
            } else {
                showMessage("No se puede mover de Waste a Tableau " + tableauNumber, true);
            }
        } catch (Exception e) {
            showMessage("Error al mover: " + e.getMessage(), true);
        }
    }

    public void handleTableauToTableau(int sourceTableau, int destTableau) {
        try {
            if (sourceTableau < 1 || sourceTableau > 7 || destTableau < 1 || destTableau > 7) {
                showMessage("Tableau debe ser entre 1-7", true);
                return;
            }

            if (sourceTableau == destTableau) {
                showMessage("No se puede mover al mismo Tableau", true);
                return;
            }

            TableauDeck source = game.getTableau().get(sourceTableau - 1);
            TableauDeck dest = game.getTableau().get(destTableau - 1);

            if (source.isEmpty()) {
                showMessage("Tableau " + sourceTableau + " está vacío", true);
                return;
            }

            // Obtener la primera carta visible del bloque a mover
            CartaInglesa primeraCartaVisible = findFirstFaceUpCard(source);
            if (primeraCartaVisible == null) {
                showMessage("No hay cartas visibles para mover", true);
                return;
            }

            // Determinar qué valor debe tener la primera carta del bloque
            int valorRequerido;
            if (dest.isEmpty()) {
                valorRequerido = 13; // Solo reyes en tableaus vacíos
            } else {
                CartaInglesa ultimaDestino = dest.getUltimaCarta();
                valorRequerido = ultimaDestino.getValor() - 1;
            }

            // Encontrar la carta que inicia el bloque con el valor requerido
            CartaInglesa cartaInicioBloque = source.viewCardStartingAt(valorRequerido);

            if (cartaInicioBloque != null && dest.sePuedeAgregarCarta(cartaInicioBloque)) {
                // Mover el bloque completo de cartas
                Pila<CartaInglesa> cartasMovidas = source.removeStartingAt(valorRequerido);

                // DEBUG: Mostrar qué cartas se están moviendo
                System.out.println("Cartas a mover: " + cartasMovidas);
                System.out.println("Destino antes: " + dest.getCards());

                if (dest.agregarBloqueDeCartas(cartasMovidas)) {
                    System.out.println("Movimiento exitoso!");

                    // Voltear la nueva carta superior en el tableau de origen
                    if (!source.isEmpty()) {
                        CartaInglesa nuevaCartaSuperior = source.getUltimaCarta();
                        if (nuevaCartaSuperior != null && !nuevaCartaSuperior.isFaceup()) {
                            nuevaCartaSuperior.makeFaceUp();
                        }
                    }

                    showMessage("Bloque movido de Tableau " + sourceTableau + " a Tableau " + destTableau, false);
                    view.updateView();
                } else {
                    System.out.println("Falló agregarBloqueDeCartas, revirtiendo...");

                    // CORRECCIÓN: Usar push() en lugar de addAll()
                    while (!cartasMovidas.pila_vacia()) {
                        source.getCards().push(cartasMovidas.pop());
                    }

                    showMessage("No se pudo completar el movimiento", true);
                }
            } else {
                showMessage("Movimiento no válido. Revise colores y valores", true);
            }

        } catch (Exception e) {
            showMessage("Error al mover entre tableaus: " + e.getMessage(), true);
            e.printStackTrace(); // Para ver el error completo
        }
    }

    // Método auxiliar para encontrar la primera carta visible en un tableau
    private CartaInglesa findFirstFaceUpCard(TableauDeck tableau) {
        for (CartaInglesa carta : tableau.getCards()) {
            if (carta.isFaceup()) {
                return carta;
            }
        }
        return null;
    }

    private boolean isValidTableauMove(CartaInglesa carta, TableauDeck destino) {
        try {
            if (destino.isEmpty()) {
                return carta.getValor() == 13; // Solo Reyes en tableaus vacíos
            } else {
                CartaInglesa ultimaDestino = destino.getUltimaCarta();
                // Usar el método sePuedeAgregarCarta() de TableauDeck
                // que ya tiene la lógica correcta implementada
                return destino.sePuedeAgregarCarta(carta);
            }
        } catch (Exception e) {
            return false;
        }
    }

    private void removeLastCardFromTableau(TableauDeck tableau) {
        try {
            Field cartasField = TableauDeck.class.getDeclaredField("cartas");
            cartasField.setAccessible(true);

            @SuppressWarnings("unchecked")
            Pila<CartaInglesa> cartas = (Pila<CartaInglesa>) cartasField.get(tableau);

            if (!cartas.pila_vacia()) {
                cartas.pop();

                // Voltear la nueva última carta si existe
                if (!cartas.pila_vacia()) {
                    CartaInglesa nuevaUltima = cartas.get(cartas.size() - 1);
                    if (!nuevaUltima.isFaceup()) {
                        nuevaUltima.makeFaceUp();
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error removiendo carta: " + e.getMessage());
        }
    }

    public void handleWasteClick() {
        if (game.getWastePile().hayCartas()) {
            CartaInglesa wasteCard = game.getWastePile().verCarta();
            showMessage("Carta en Waste: " + wasteCard, false);
        } else {
            showMessage("Waste vacío", true);
        }
    }

    public void handleTableauDoubleClick(int tableauIndex) {
        try {
            if (tableauIndex < 0 || tableauIndex >= 7) {
                showMessage("Índice de tableau inválido", true);
                return;
            }

            if (game.moveTableauToFoundation(tableauIndex + 1)) {
                showMessage("Carta movida de Tableau " + (tableauIndex + 1) + " a Foundation", false);
                view.updateView();
                checkGameCompletion();
            } else {
                showMessage("No se puede mover de Tableau " + (tableauIndex + 1) + " a Foundation", true);
            }
        } catch (Exception e) {
            showMessage("Error al mover carta: " + e.getMessage(), true);
        }
    }

    // En GameController.java - agregar este método
    public boolean isCardInWaste(CartaInglesa carta) {
        if (game.getWastePile().hayCartas()) {
            CartaInglesa wasteCard = game.getWastePile().verCarta();
            return wasteCard.equals(carta);
        }
        return false;
    }

    private boolean isCardInTableau(CartaInglesa carta) {
        return findTableauIndex(carta) != -1;
    }

    private int findTableauIndex(CartaInglesa carta) {
        for (int i = 0; i < 7; i++) {
            TableauDeck tableau = game.getTableau().get(i);
            if (!tableau.isEmpty() && tableau.getUltimaCarta().equals(carta)) {
                return i;
            }
        }
        return -1;
    }

    public void tryMoveCard(CartaInglesa carta, PileType destinationType, int destinationIndex) {
        if (carta == null) {
            showMessage("No hay carta seleccionada", true);
            return;
        }

        boolean moveSuccess = false;
        String message = "";

        try {
            switch (destinationType) {
                case TABLEAU:
                    if (isCardInWaste(carta)) {
                        moveSuccess = game.moveWasteToTableau(destinationIndex + 1);
                        message = moveSuccess ? "Carta movida al Tableau " + (destinationIndex + 1) :
                                "No se puede mover al Tableau " + (destinationIndex + 1);
                    } else {
                        message = "Solo se pueden mover cartas desde el Waste a Tableaus";
                    }
                    break;

                case FOUNDATION:
                    if (isCardInWaste(carta)) {
                        moveSuccess = game.moveWasteToFoundation();
                        message = moveSuccess ? "Carta movida a Foundation" :
                                "No se puede mover a Foundation";
                    } else if (isCardInTableau(carta)) {
                        int sourceIndex = findTableauIndex(carta);
                        moveSuccess = game.moveTableauToFoundation(sourceIndex + 1);
                        message = moveSuccess ? "Carta movida a Foundation" :
                                "No se puede mover a Foundation";
                    }
                    break;

                default:
                    message = "Destino no válido";
            }

            if (moveSuccess) {
                showMessage("" + message, false);
                view.updateView();
                checkGameCompletion();
            } else {
                showMessage("" + message, true);
            }

        } catch (Exception e) {
            showMessage("Error al mover la carta: " + e.getMessage(), true);
        }
    }

    public void handleAutoMove() {
        boolean moved = false;
        showMessage("Buscando movimiento automático", false);

        if (game.getWastePile().hayCartas() && game.moveWasteToFoundation()) {
            showMessage("Auto-move: Waste → Foundation", false);
            moved = true;
        }

        if (!moved) {
            for (int i = 0; i < 7; i++) {
                if (game.moveTableauToFoundation(i + 1)) {
                    showMessage("Auto-move: Tableau " + (i + 1) + " → Foundation", false);
                    moved = true;
                    break;
                }
            }
        }

        if (moved) {
            view.updateView();
            checkGameCompletion();
        } else {
            showMessage("No hay movimientos automáticos disponibles", true);
        }
    }

    public void handleReset() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Reiniciar juego");
        alert.setHeaderText("¿Estás seguro de que quieres reiniciar?");
        alert.setContentText("Se perderá el progreso actual.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    game = new SolitaireGame();
                    view.recreateView(game);
                    showMessage("Juego reiniciado exitosamente", false);
                } catch (Exception e) {
                    showMessage("Error al reiniciar el juego", true);
                }
            }
        });
    }

    public void handleExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Salir del juego");
        alert.setHeaderText("¿Estás seguro de que quieres salir?");
        alert.setContentText("Se perderá el progreso actual.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                System.exit(0);
            }
        });
    }

    public void checkGameCompletion() {
        if (game.isGameOver()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("¡Felicidades!");
            alert.setHeaderText("¡Has ganado el juego!");
            alert.setContentText("Has completado exitosamente el solitario.");
            alert.showAndWait();
        }
    }

    public void showMessage(String message, boolean isError) {
        if (messageArea != null) {
            String formattedMessage = isError ? "" + message : "" + message;
            messageArea.appendText(formattedMessage + "\n");
            messageArea.setScrollTop(Double.MAX_VALUE);
        }
    }

    public SelectionManager getSelectionManager() {
        return selectionManager;
    }

    public SolitaireGame getGame() {
        return game;
    }

    // En GameController.java - modificar el método seleccionarCarta
    public void seleccionarCarta(CartaInglesa carta, String origen) {
        if (carta != null && carta.isFaceup()) {
            selectionManager.clearSelection();

            // Crear una CardView temporal para la selección
            CardView cardView = new CardView(carta);
            selectionManager.selectCard(cardView);

            // Mensaje especial para Waste
            if (origen.equals("Waste")) {
                showMessage("Carta de Waste seleccionada, ahora elige destino", false);
            } else {
                //showMessage("" + origen, false);
                showMessage(origen + " seleccionado como origen. Ahora elige destino.", false);
            }
        } else {
            showMessage("No se puede seleccionar esta carta", true);
        }
    }
}