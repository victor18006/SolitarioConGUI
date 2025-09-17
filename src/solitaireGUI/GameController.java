package solitaireGUI;

import DeckOfCards.CartaInglesa;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import solitaire.FoundationDeck;
import solitaire.SolitaireGame;
import solitaire.TableauDeck;
import java.lang.reflect.Field;
import java.util.Stack;

public class GameController {
    private SelectionManager selectionManager;
    private SolitaireGame game;
    private SolitaireView view;
    private TextArea messageArea;
    private TextField commandInput;
    private String pendingOperation = null;
    private int pendingSourceTableau = -1;
    // Pila para almacenar las acciones de undo usando tu clase Pila
    protected Pila<Integer> undoStack = new Pila<>();
    private Pila<Integer> numeroTableauWT = new Pila<>();
    private Pila<Integer> numeroTableauWaste = new Pila<>();
    private Pila<Integer> tableauOrigenUndoTableauFoundation = new Pila<>();
    private Pila<Integer> tableauTableauUndoOrigen = new Pila<>();
    private Pila<Integer> tableauTableauUndoDestino = new Pila<>();
    private Pila<Integer> cantidadCartasWaste = new Pila<>();
    private Pila<Integer> tableauTableauTT = new Pila<>();
    private Pila<Integer> cantidadCartasTableauTableau = new Pila<>();
    private Pila<Integer> undoTableauFoundationF = new Pila<>();
    private int numeroCartasWaste;
    private Pila<CartaInglesa> cartaWF = new Pila<>();
    private Pila<CartaInglesa> cartaTT = new Pila<>();
    private Pila<CartaInglesa> cartaTF = new Pila<>();
    private Pila<Integer> numberFoundationWT = new Pila<>();
    private CartaInglesa maybeCardWT;
    private Pila<CartaInglesa> cartaWT = new Pila<>();
    private Pila<CartaInglesa> cartaTTM = new Pila<>();
    private Stack<Pila<CartaInglesa>> bloquesTableauMovidos = new Stack<>();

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
            case 'U': // Nueva opción para undo
                handleUndo();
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
                //undoStack.push(2); // 2 = wasteFoundation
                System.out.println("7879749846546454654 No entra aqui");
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
                int cartasEnWasteAntes = game.getWastePile().sizeCartas();
                game.drawCards();
                view.updateView();
                //showMessage("Cartas robadas", false);
                showMessage("", false);

                int cartasMovidas = game.getWastePile().sizeCartas() - cartasEnWasteAntes;
                undoStack.push(1); // 1 = drawCard

                System.out.println(cartasEnWasteAntes + " : " + cartasMovidas);
                cantidadCartasWaste.push(cartasMovidas); // Guardar cuántas cartas se robaron

                // Mostrar cuántas cartas quedan usando reflexión
                Field cartasField = game.getDrawPile().getClass().getDeclaredField("cartas");
                cartasField.setAccessible(true);

                @SuppressWarnings("unchecked")
                Pila<CartaInglesa> drawCartas =
                        (Pila<CartaInglesa>) cartasField.get(game.getDrawPile());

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
                numeroCartasWaste = game.getWastePile().sizeCartas();
                // Usar el método que ya existe en SolitaireGame
                game.reloadDrawPile();
                showMessage("Mazo recargado con cartas del Waste", false);
                undoStack.push(6);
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
                System.out.println("sdjkasndhjksa");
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
                undoStack.push(3); // 3 = wasteTableau
                System.out.println("AQUI ENTRA AL MOVER WASTE TO TABLEAU  :) ");
                numeroTableauWT.push(tableauNumber); //Lugar destino
                System.out.println("CARTA QUE SE MOVIO AHORA EN PILA  :) " + cartaWT.peek());

                //TAL VEZ HACER -1 DESTINO TABLEAU
                System.out.println("DESTINO TABLEAU :)  " + numeroTableauWT.peek());
                //Carta copia

                //System.out.println(tableauNumber);
                checkGameCompletion();
            } else {
                System.out.println("Carta borrada de pila:  " + cartaWT.pop());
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

                if (dest.agregarBloqueDeCartas(cartasMovidas)) {
                    // Guardar información para undo
                    undoStack.push(4); // 4 = tableauTableau
                    tableauTableauUndoOrigen.push(sourceTableau - 1); // Guardar índice origen (0-based)
                    tableauTableauUndoDestino.push(destTableau - 1);   // Guardar índice destino (0-based)
                    cantidadCartasTableauTableau.push(source.getStartIndexUndo());   // Guardar cantidad de cartas movidas
                    System.out.println("Cantidad cartas movida: " + cantidadCartasTableauTableau.peek());

                    // --- Crear y guardar copia del bloque movido (en el mismo orden) ---
                    Pila<CartaInglesa> copia = new Pila<>();
                    Pila<CartaInglesa> aux = new Pila<>();
                    // invertimos temporalmente para reconstruir copia en el mismo orden original
                    while (!cartasMovidas.pila_vacia()) {
                        aux.push(cartasMovidas.pop());
                    }
                    while (!aux.pila_vacia()) {
                        CartaInglesa c = aux.pop();
                        copia.push(c);           // copia guarda en orden original
                        cartasMovidas.push(c);   // restauramos cartasMovidas para consistencia (si es necesario)
                    }
                    bloquesTableauMovidos.push(copia);

                    // Voltear la nueva carta superior en el tableau de origen
                    if (!source.isEmpty()) {
                        CartaInglesa nuevaCartaSuperior = source.getUltimaCarta();
                        if (nuevaCartaSuperior != null && !nuevaCartaSuperior.isFaceup()) {
                            nuevaCartaSuperior.makeFaceUp();
                            tableauTableauTT.push(1);
                        }else{
                            tableauTableauTT.push(2);
                        }
                        System.out.println("Aquí se muestra peek TT: " + tableauTableauTT.peek() + " size: " + tableauTableauTT.size());
                    }else{
                        tableauTableauTT.push(2);
                        System.out.println("VACIO Aquí se muestra peek TT: " + tableauTableauTT.peek() + " size: " + tableauTableauTT.size());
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

    /*private boolean isValidTableauMove(CartaInglesa carta, TableauDeck destino) {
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
    }*/

    /*private void removeLastCardFromTableau(TableauDeck tableau) {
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
                        System.out.println("aqui se voltea tableau foundation");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error removiendo carta: " + e.getMessage());
        }
    }*/

    /*public void handleWasteClick() {
        if (game.getWastePile().hayCartas()) {
            CartaInglesa wasteCard = game.getWastePile().verCarta();
            showMessage("Carta en Waste: " + wasteCard, false);
        } else {
            showMessage("Waste vacío", true);
        }
    }*/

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
                        if(moveSuccess){
                            System.out.println("Carta a mover WASTE-TABLEAU: " + carta);
                        }


                        message = moveSuccess ? "Carta movida al Tableau " + (destinationIndex + 1) :
                                "No se puede mover al Tableau " + (destinationIndex + 1);
                    } else {
                        message = "Solo se pueden mover cartas desde el Waste a Tableaus";
                    }
                    break;

                case FOUNDATION:
                    if (isCardInWaste(carta)) {
                        moveSuccess = game.moveWasteToFoundation();
                        if (moveSuccess) {
                            undoStack.push(2);
                            numberFoundationWT.push(game.getLastFoundationIndex());
                            System.out.println("AQUI SE GUARDO NUMERO F (WASTLE TABLEAU) WASTE-FOUNDATION " + numberFoundationWT.peek());
                            cartaWF.push(carta);
                            System.out.println("AQUI SE GUARDO CARTA F (WASTLE TABLEAU) WASTE-FOUNDATION " + cartaWF.peek());



                            //numeroTableauWaste.push(game.getLastFoundationIndex());
                            //FoundationDeck foundationUndoW = game.getLastFoundationUpdated();
                            //CartaInglesa cartaWTF = foundationUndoW.getUltimaCarta();
                            //cartaWF.push(cartaWTF);
                            //System.out.println("     o  g  ff   " + numeroTableauWaste.peek());
                            //System.out.println("Aqui entra Waste To Foundation");
                        }
                        message = moveSuccess ? "Carta movida a Foundation" :
                                "No se puede mover a Foundation";
                        getSelectionManager().clearSelection();
                        view.updateView();
                    } else if (isCardInTableau(carta)) {
                        int sourceIndex = findTableauIndex(carta);
                        System.out.println(sourceIndex + " sourceIndex");

                        // Intentamos mover
                        moveSuccess = game.moveTableauToFoundation(sourceIndex + 1);

                        if (!moveSuccess) {
                            message = "No se puede mover a Foundation";
                        } else {
                            message = "Carta movida a Foundation";
                            tableauOrigenUndoTableauFoundation.push(sourceIndex);
                            undoStack.push(5);
                            undoTableauFoundationF.push(game.getNumberGC());
                            System.out.println("CARTA 1 UP 2 DOWN  " + undoTableauFoundationF.peek());
                            numberFoundationWT.push(game.getLastFoundationIndex());
                            System.out.println("AQUI SE GUARDO NUMERO F (WASTLE TABLEAU) TABLEAU-FOUNDATION " + numberFoundationWT.peek());
                            //FoundationDeck foundationUndo = game.getLastFoundationUpdated();
                            //CartaInglesa cartaTTF = foundationUndo.getUltimaCarta();
                            cartaTF.push(carta);
                            System.out.println("AQUI SE GUARDO CARTA F (WASTLE TABLEAU) TABLEAU-FOUNDATION " + cartaTF.peek());
                            //System.out.println("     o  g  ff   " + undoTableauFoundationF.peek());
                            System.out.println("Número F:   " + numberFoundationWT.peek());
                        }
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
                    clearUndoStack(); // Limpiar pila de undo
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
            cartaWT.push(carta); //Almacenamiento temporal, permanente si se puede mover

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

    // Método para manejar el undo
    protected void handleUndo() {
        if (undoStack.pila_vacia()) {
            showMessage("No hay movimientos para deshacer", true);
            return;
        }

        int actionTag = undoStack.pop();
        performUndo(actionTag);
    }

    // Switch case para diferentes acciones de undo
    private void performUndo(int actionTag) {
        switch (actionTag) {
            case 1: // voltearMazo
                undoVoltearMazo();
                break;

            case 2: // wasteFoundation
                undoWasteFoundation();
                break;

            case 3: // wasteTableau
                undoWasteTableau();
                break;

            case 4: // tableauTableau
                undoTableauTableau();
                break;

            case 5: // tableauTableau
                undoTableauFoundation();
                break;
            case 6: // mazoCompletoWaste
                undoMazoCompletoWaste();
                break;
            default:
                showMessage("Acción de undo no reconocida: " + actionTag, true);
        }

        view.updateView();
    }

    private void undoVoltearMazo() {
        int cartasARevertir = cantidadCartasWaste.pop();

        // 1. Sacar TODAS las cartas actuales del draw pile
        Pila<CartaInglesa> cartasActualesDraw = game.getDrawPile().emptyPile();

        // 2. Sacar las cartas del waste que vamos a revertir
        Pila<CartaInglesa> cartasParaRevertir = new Pila<>();
        for (int i = 0; i < cartasARevertir; i++) {
            if (game.getWastePile().hayCartas()) {
                CartaInglesa carta = game.getWastePile().getCarta();
                carta.makeFaceDown();  // Voltear boca abajo
                cartasParaRevertir.push(carta);
            }
        }

        // 3. Combinar: primero las cartas revertidas, luego las actuales
        Pila<CartaInglesa> nuevasCartasDraw = new Pila<>();

        // Agregar las cartas revertidas (deben quedar al FONDO del draw)
        while (!cartasParaRevertir.pila_vacia()) {
            nuevasCartasDraw.push(cartasParaRevertir.pop());
        }

        // Agregar las cartas que ya estaban en el draw
        while (!cartasActualesDraw.pila_vacia()) {
            nuevasCartasDraw.push(cartasActualesDraw.pop());
        }

        // 4. Recargar el draw pile con las nuevas cartas
        game.getDrawPile().recargar(nuevasCartasDraw);

        view.updateView();

        showMessage("Deshaciendo: se devolvieron " + cartasARevertir + " cartas al mazo", false);
    }

    //Método para deshacer Waste Foundation
    private void undoWasteFoundation() {
        FoundationDeck foundationF = game.getFoundation(numberFoundationWT.pop());
        CartaInglesa cartaBorradaF = foundationF.getUltimaCartaFoundationUndo();
        System.out.println(cartaBorradaF + " CARTA FOUNDATION BORRADA");
        System.out.println(cartaWF.peek() + " CARTA FOUNDATION PARA WASTE");
        CartaInglesa cartaUWF = cartaWF.pop();
        System.out.println(cartaUWF + " CARTA FOUNDATION PARA WASTE QUE SE REGRESA");

        // Agregar la carta al waste pile
        Pila<CartaInglesa> temp = new Pila<>();
        temp.push(cartaUWF);
        game.getWastePile().addCartas(temp);
        view.updateView();
        showMessage("Deshaciendo: waste a foundation", false);
    }

    //Método para deshacer Waste Tableau
    private void undoWasteTableau() {
        //cartaWT
        TableauDeck tableau = game.getTableau().get(numeroTableauWT.pop() - 1);
        CartaInglesa carta = tableau.getUltimaCartaUndo();
        System.out.println(carta + " CARTA (WASTE-TABLEAU) TABLEAU BORRADA");
        CartaInglesa cartaUWT = cartaWT.peek();
        System.out.println(cartaUWT + " CARTA (WASTE-TABLEAU) TABLEAU AGREGADA");
        // Agregar la carta al waste pile
        Pila<CartaInglesa> temp = new Pila<>();
        temp.push(carta);
        game.getWastePile().addCartas(temp);
        view.updateView();
    }

    private void undoTableauTableau() {
        try {
            int origen = tableauTableauUndoOrigen.pop();
            int destino = tableauTableauUndoDestino.pop();
            int cartasMovidas = cantidadCartasTableauTableau.pop();

            TableauDeck tableauOrigen = game.getTableau().get(origen);
            TableauDeck tableauDestino = game.getTableau().get(destino);

            System.out.println("Deshaciendo: Tableau " + (destino+1) + " -> Tableau " + (origen+1) +
                    " (" + cartasMovidas + " cartas)");

            // 1. GUARDAR EL ESTADO ACTUAL DE LA ÚLTIMA CARTA DEL ORIGEN ANTES DEL UNDO
            CartaInglesa ultimaCartaAntesDelUndo = null;
            if (!tableauOrigen.isEmpty()) {
                ultimaCartaAntesDelUndo = tableauOrigen.getUltimaCarta();
            }

            // 2. Extraer desde destino las cartas que se movieron
            Pila<CartaInglesa> cartasExtraidas = new Pila<>();
            for (int i = 0; i < cartasMovidas; i++) {
                if (!tableauDestino.isEmpty()) {
                    CartaInglesa carta = tableauDestino.getUltimaCartaUndo();
                    if (carta != null) {
                        cartasExtraidas.push(carta);
                    }
                }
            }

            // 4. Agregar las cartas al origen
            while (!cartasExtraidas.pila_vacia()) {
                CartaInglesa carta = cartasExtraidas.pop();
                tableauOrigen.agregarCartaUndo(carta);
            }

            // 5. MANEJAR EL VOLTEO CORRECTAMENTE
            int estadoVolteo = tableauTableauTT.pop();
            if (estadoVolteo == 1) {
                // La lógica correcta: después de restaurar las cartas,
                // debemos voltear boca abajo la carta que estaba visible ANTES del movimiento original

                // Buscar la carta que debe ser volteada (la que estaba en la posición donde se agregaron las cartas)
                if (ultimaCartaAntesDelUndo != null && ultimaCartaAntesDelUndo.isFaceup()) {
                    // Esta era la carta visible antes del movimiento, debe volver a estar boca abajo
                    ultimaCartaAntesDelUndo.makeFaceDown();
                    System.out.println("Volteando carta anterior boca abajo: " + ultimaCartaAntesDelUndo);
                }

                // Asegurar que la última carta restaurada esté boca arriba
                CartaInglesa ultimaCartaRestaurada = tableauOrigen.getUltimaCarta();
                if (ultimaCartaRestaurada != null && !ultimaCartaRestaurada.isFaceup()) {
                    ultimaCartaRestaurada.makeFaceUp();
                    System.out.println("Asegurando última carta restaurada boca arriba: " + ultimaCartaRestaurada);
                }
            }

            // 6. Asegurar que la última carta del destino esté boca arriba
            if (!tableauDestino.isEmpty()) {
                CartaInglesa ultimaCartaDestino = tableauDestino.getUltimaCarta();
                if (ultimaCartaDestino != null && !ultimaCartaDestino.isFaceup()) {
                    ultimaCartaDestino.makeFaceUp();
                }
            }
            view.updateView();
            showMessage("Deshaciendo: Tableau " + (destino+1) + " -> Tableau " + (origen+1), false);

        } catch (Exception e) {
            showMessage("Error en undo tableau->tableau: " + e.getMessage(), true);
            e.printStackTrace();
        }
    }

    // Método para limpiar la pila de undo (CORREGIDO)
    public void clearUndoStack() {
        while (!undoStack.pila_vacia()) {
            undoStack.pop();
        }
    }

    private void undoTableauFoundation() {
        System.out.println(tableauOrigenUndoTableauFoundation.peek() + " ORIGEN TABLEAU");
        FoundationDeck foundationF = game.getFoundation(numberFoundationWT.pop());
        CartaInglesa cartaBorradaF = foundationF.getUltimaCartaFoundationUndo();
        System.out.println(cartaBorradaF + " CARTA FOUNDATION BORRADA");
        System.out.println(cartaTF.peek() + " CARTA FOUNDATION PARA TABLEAU");
        TableauDeck tableau = game.getTableau().get(tableauOrigenUndoTableauFoundation.pop());
        int valorTF = undoTableauFoundationF.pop();
        CartaInglesa cartaUTF = cartaTF.pop();
        System.out.println(cartaUTF + " CARTA FOUNDATION PARA TABLEAU QUE SE REGRESA");
        if (cartaUTF != null) {
            if(valorTF == 1){
                CartaInglesa cartaF = tableau.getVerUltimaCartaUndo();
                System.out.println(cartaF + " CARTA F FOUNDATION");
                cartaF.makeFaceDown();
                System.out.println("si entra");
            } else if (valorTF == 2) {
                System.out.println("si entra al 2");
            }
            tableau.agregarCartaUndo(cartaUTF);

            //System.out.println("Carta " + carta + " regresada a Tableau " + (tableauOrigenUndoTableauFoundation.peek() + 1));
        }
        view.updateView();
        showMessage("Deshaciendo: tableau a Foundation", false);
    }

    public void undoMazoCompletoWaste() {
        // Esto moverá todas las cartas de vuelta al waste
        for (int i = 0; i < numeroCartasWaste; i++) {
            if (game.getDrawPile().hayCartas()) {
                // Robar una carta (esto la mueve automáticamente al waste)
                game.drawCards();
            }
        }
        view.updateView();
        showMessage("Deshaciendo: se devolvieron cartas al waste", false);
    }
}