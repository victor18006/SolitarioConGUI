package solitaireGUI;

import DeckOfCards.CartaInglesa;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import solitaire.FoundationDeck;
import solitaire.SolitaireGame;
import solitaire.TableauDeck;

public class SolitaireView extends BorderPane {
    private SolitaireGame game;
    private GameController controller;
    private HBox topArea;
    private HBox tableauArea;
    private HBox foundationsBox;
    private TextArea messageArea;
    private TextField commandInput;

    // Variables para seguimiento de selección
    private Integer selectedTableauSource = null;
    private Integer selectedFoundationSource = null;

    public SolitaireView(SolitaireGame game) {
        this.game = game;
        this.controller = new GameController(game, this);
        initializeUI();
    }

    public void recreateView(SolitaireGame newGame) {
        this.game = newGame;
        initializeUI();
    }

    public void updateView() {
        initializeUI();
    }

    private void initializeUI() {
        getChildren().clear();
        VBox controlPanel = createControlPanel();
        VBox gamePanel = createGamePanel();
        setLeft(controlPanel);
        setCenter(gamePanel);

        if (commandInput != null) {
            commandInput.requestFocus();
        }
    }

    private VBox createControlPanel() {
        VBox controlPanel = new VBox(10);
        controlPanel.setPadding(new Insets(10));
        controlPanel.setPrefWidth(400);
        controlPanel.setStyle("-fx-background-color: #2f913c");

        Label title = new Label("SOLITARIO - MENÚ DE JUEGO");
        title.setFont(Font.font("Arial", 16));
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        messageArea = new TextArea();
        messageArea.setEditable(false);
        messageArea.setWrapText(true);
        messageArea.setPrefHeight(200);
        messageArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12px;");

        Label menuTitle = new Label("OPCIONES DE JUEGO:");
        menuTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");

        TextArea menuOptions = new TextArea();
        menuOptions.setEditable(false);
        menuOptions.setWrapText(true);
        menuOptions.setPrefHeight(180);
        menuOptions.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-background-color: #ecf0f1;");
        menuOptions.setText(
                "A) Waste Pile to Foundation\n" +
                        "B) Draw Cards\n" +
                        "C) Reload Draw Pile\n" +
                        "D) Move Tableau to Foundation\n" +
                        "E) Move Tableau to Tableau\n" +
                        "F) Move Waste Pile to Tableau\n" +
                        "U) Undo - Deshacer último movimiento\n" +
                        "Q) Salir\n\n" +
                        "Que operación quieres hacer?"
        );

        Label inputLabel = new Label("INGRESA TU ELECCIÓN:");
            inputLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");

        HBox inputBox = new HBox(5);
        commandInput = new TextField();
        commandInput.setPromptText("Escribe A, B, C, D, E, F, U o Q");
        commandInput.setStyle("-fx-font-size: 14px;");

        commandInput.setOnAction(e -> handleUserInput());

        Button executeBtn = new Button("Ejecutar");
        executeBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        executeBtn.setOnAction(e -> handleUserInput());

        inputBox.getChildren().addAll(commandInput, executeBtn);
        HBox.setHgrow(commandInput, javafx.scene.layout.Priority.ALWAYS);

        Label extraLabel = new Label("CONTROL EXTRA:");
        extraLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");

        HBox extraButtons = new HBox(5);
        /*Button undoBtn = new Button("Undo");
        undoBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white;");
        undoBtn.setOnAction(e -> controller.handleUndo());*/
        //Button autoBtn = new Button("Auto-Move");
        //autoBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        //autoBtn.setOnAction(e -> controller.handleAutoMove());*/

        Button resetBtn = new Button("Reiniciar");
        resetBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        resetBtn.setOnAction(e -> controller.handleReset());

        //extraButtons.getChildren().addAll(autoBtn, resetBtn);
        extraButtons.getChildren().addAll(resetBtn);

        controller.setMessageArea(messageArea);
        controller.setCommandInput(commandInput);

        controlPanel.getChildren().addAll(
                title, messageArea, menuTitle, menuOptions,
                inputLabel, inputBox, extraLabel, extraButtons
        );

        return controlPanel;
    }

    private void handleUserInput() {
        if (commandInput == null) return;

        String input = commandInput.getText().trim().toUpperCase();
        commandInput.clear();

        if (input.isEmpty()) {
            commandInput.requestFocus();
            return;
        }

        if (input.length() == 1 && Character.isLetter(input.charAt(0))) {
            controller.handleMenuSelection(input.charAt(0));
        } else if (input.matches("\\d+")) {
            try {
                int number = Integer.parseInt(input);
                controller.handleNumberInput(number);
            } catch (NumberFormatException e) {
                messageArea.appendText("Número inválido\n");
            }
        } else {
            messageArea.appendText("Entrada no válida. Use A-F, Q o números 1-7\n");
        }

        commandInput.requestFocus();
    }

    private VBox createGamePanel() {
        VBox gamePanel = new VBox(10);
        gamePanel.setPadding(new Insets(10));
        gamePanel.setStyle("-fx-background-color: #2f913c; -fx-border-radius: 10; -fx-padding: 15;");

        // Área superior (Draw, Waste, Foundations) CON BOTONES
        VBox topAreaWithButtons = new VBox(10);

        // Contenedor principal para botones superiores
        HBox topButtonsContainer = new HBox(30);
        topButtonsContainer.setAlignment(Pos.TOP_LEFT);
        topButtonsContainer.setPadding(new Insets(0, 0, 10, 0));

        // Botones para Draw/Waste (3 botones) - CENTRADOS
        VBox drawWasteBox = new VBox(5);
        drawWasteBox.setAlignment(Pos.CENTER);

        HBox drawWasteButtons = new HBox(5);
        drawWasteButtons.setAlignment(Pos.CENTER);

        /*Button drawButton = new Button("Robar\nCartas");
        drawButton.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 10px; -fx-pref-width: 70px; -fx-pref-height: 40px;");
        drawButton.setOnAction(e -> controller.handleDrawCard());*/

        /*Button undoButton = new Button("Undo");
        undoButton.setStyle("-fx-background-color: #2AD5E8; -fx-text-fill: white; -fx-font-size: 10px; -fx-pref-width: 60px; -fx-pref-height: 40px;");
        undoButton.setOnAction(e -> {
            System.out.println("Número unDo que se hizo: " + controller.undoStack.peek() + " Size: " + controller.undoStack.size());
            undoButton.setDisable(true);
            controller.handleUndo();
            System.out.println("Número unDo: " + controller.undoStack.peek() + " Size: " + controller.undoStack.size());
            // Rehabilitar después de un breve delay (100ms)
            /*new Thread(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
                Platform.runLater(() -> undoButton.setDisable(false));
            }).start();*/
        /*});*/

        Button reloadButton = new Button("Voltear Mazo");
        reloadButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 10px; -fx-pref-width: 100px; -fx-pref-height: 40px;");
        reloadButton.setOnAction(e -> controller.handleReloadDrawPile());

        Button selectWasteButton = new Button("Seleccionar Waste");
        selectWasteButton.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 10px; -fx-pref-width: 100px; -fx-pref-height: 40px;");
        selectWasteButton.setOnAction(e -> {
            if (game.getWastePile().hayCartas()) {
                CartaInglesa wasteCard = game.getWastePile().verCarta();
                controller.seleccionarCarta(wasteCard, "Waste");
                selectedTableauSource = null;
                selectedFoundationSource = null;
            } else {
                controller.showMessage("No hay cartas en el Waste", true);
            }
        });

        //drawWasteButtons.getChildren().addAll(drawButton, reloadButton, selectWasteButton);
        drawWasteButtons.getChildren().addAll(reloadButton, selectWasteButton);
        drawWasteBox.getChildren().addAll(new Label("CONTROLES PRINCIPALES"), drawWasteButtons);

        // Botones para Foundations (4 botones) - CENTRADOS
        VBox foundationBox = new VBox(5);
        foundationBox.setAlignment(Pos.CENTER);

        HBox foundationButtons = new HBox(50);
        foundationButtons.setAlignment(Pos.TOP_RIGHT);
        for (int i = 0; i < 1; i++) {
            Button foundationBtn = new Button("Move to Foundation");
            foundationBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-pref-width: 150px; -fx-pref-height: 35px;");
            final int foundationIndex = i;
            foundationBtn.setOnAction(e -> {
                FoundationDeck foundationDeck = getFoundationThroughReflection().get(foundationIndex);
                if (!foundationDeck.estaVacio()) {
                    CardView selectedCard = controller.getSelectionManager().getSelectedCard();
                    if (selectedCard != null) {
                        controller.tryMoveCard(selectedCard.getCarta(), PileType.FOUNDATION, foundationIndex);
                        controller.getSelectionManager().clearSelection();
                        selectedTableauSource = null;
                        selectedFoundationSource = null;
                    } else {
                        controller.showMessage("Selecciona una carta primero", true);
                    }
                } else {
                    CardView selectedCard = controller.getSelectionManager().getSelectedCard();
                    if (selectedCard != null) {
                        controller.tryMoveCard(selectedCard.getCarta(), PileType.FOUNDATION, foundationIndex);
                        controller.getSelectionManager().clearSelection();
                        selectedTableauSource = null;
                        selectedFoundationSource = null;
                    } else {
                        controller.showMessage("Selecciona una carta primero", true);
                    }
                }
            });
            foundationButtons.getChildren().add(foundationBtn);
        }

// Agregar botón Undo en la sección de Foundations
        Button undoButton = new Button("Undo");
        undoButton.setStyle("-fx-background-color: #2AD5E8; -fx-text-fill: white; -fx-font-size: 12px; -fx-pref-width: 60px; -fx-pref-height: 35px;");
        undoButton.setOnAction(e -> {
            System.out.println("Número unDo que se hizo: " + controller.undoStack.peek() + " Size: " + controller.undoStack.size());
            undoButton.setDisable(true);
            controller.handleUndo();
            System.out.println("Número unDo: " + controller.undoStack.peek() + " Size: " + controller.undoStack.size());
        });

        foundationButtons.getChildren().add(undoButton);

        foundationBox.getChildren().addAll(new Label("FOUNDATIONS & UNDO"), foundationButtons);

        topButtonsContainer.getChildren().addAll(drawWasteBox, foundationBox);

        // Área de cartas superior - MEJOR ALINEADA
        topArea = new HBox(30);
        topArea.setAlignment(Pos.CENTER_LEFT);
        topArea.setPadding(new Insets(10));
        topArea.setStyle("-fx-background-color: #2f913c; -fx-padding: 15; -fx-border-radius: 8;");

        DrawPileView drawPileView = new DrawPileView(game.getDrawPile());
        drawPileView.setOnMouseClicked(e -> controller.handleDrawCard());

        WastePileView wastePileView = new WastePileView(game.getWastePile());
        wastePileView.setOnMouseClicked(e -> {
            if (game.getWastePile().hayCartas()) {
                CartaInglesa wasteCard = game.getWastePile().verCarta();
                controller.seleccionarCarta(wasteCard, "Waste");
                selectedTableauSource = null;
                selectedFoundationSource = null;
            }
        });

        foundationsBox = new HBox(20);
        foundationsBox.setAlignment(Pos.CENTER);
        for (int i = 0; i < 4; i++) {
            FoundationPileView foundationView = new FoundationPileView(getFoundationThroughReflection().get(i));
            final int foundationIndex = i;
            foundationView.setOnMouseClicked(e -> {
                FoundationDeck foundationDeck = getFoundationThroughReflection().get(foundationIndex);
                if (!foundationDeck.estaVacio()) {
                    CartaInglesa foundationCard = foundationDeck.getUltimaCarta();
                    controller.seleccionarCarta(foundationCard, "Foundation " + (foundationIndex + 1));
                    selectedFoundationSource = foundationIndex;
                    selectedTableauSource = null;
                }
            });
            foundationsBox.getChildren().add(foundationView);
        }

        topArea.getChildren().addAll(drawPileView, wastePileView, foundationsBox);
        topAreaWithButtons.getChildren().addAll(topButtonsContainer, topArea);

        // Área de tableaus CON BOTONES - MEJOR ALINEADA
        VBox tableauAreaWithButtons = new VBox(0);

        // Botones para Tableaus (7 botones) - CENTRADOS
        VBox tableauButtonsBox = new VBox(5);
        tableauButtonsBox.setAlignment(Pos.TOP_LEFT);
        tableauButtonsBox.setPadding(new Insets(0, 0, 0, 35)); // Aquí mueva la posición de los botones

        HBox tableauButtons = new HBox(60);
        tableauButtons.setAlignment(Pos.TOP_LEFT);
        for (int i = 0; i < 7; i++) {
            Button tableauBtn = new Button("T" + (i + 1));
            tableauBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 12px; -fx-pref-width: 45px; -fx-pref-height: 35px;");
            final int tableauIndex = i;
            tableauBtn.setOnAction(e -> {
                CardView selectedCard = controller.getSelectionManager().getSelectedCard();
                if (selectedCard != null && controller.isCardInWaste(selectedCard.getCarta())) {
                    //System.out.println("TALVEZ");
                    controller.handleWasteToTableau(tableauIndex + 1);
                    controller.getSelectionManager().clearSelection();
                    selectedTableauSource = null;
                    selectedFoundationSource = null;
                } else if (selectedTableauSource != null && selectedTableauSource != tableauIndex) {
                    controller.handleTableauToTableau(selectedTableauSource + 1, tableauIndex + 1);
                    selectedTableauSource = null;
                    controller.getSelectionManager().clearSelection();
                } else {
                    TableauDeck tableauDeck = game.getTableau().get(tableauIndex);
                    if (!tableauDeck.isEmpty()) {
                        CartaInglesa topCard = tableauDeck.getUltimaCarta();
                        if (topCard.isFaceup()) {
                            controller.seleccionarCarta(topCard, "Tableau " + (tableauIndex + 1));
                            selectedTableauSource = tableauIndex;
                            selectedFoundationSource = null;
                            //System.out.println("TALVEZDSDS45 " + topCard + "" + tableauIndex);

                            //controller.showMessage("Tableau " + (tableauIndex + 1) + " seleccionado como origen. Ahora elige destino.", false);
                        }
                    } else {
                        controller.showMessage("Tableau vacío, no se puede seleccionar como origen", true);
                    }
                }
            });
            tableauButtons.getChildren().add(tableauBtn);
        }
        tableauButtonsBox.getChildren().addAll(new Label("TABLEAUS"), tableauButtons);

        // Aquí establezco la posición de las cartas - Área de tableaus
        tableauArea = new HBox(20);
        tableauArea.setAlignment(Pos.TOP_LEFT);
        tableauArea.setPadding(new Insets(15));
        tableauArea.setStyle("-fx-background-color: #2f913c; -fx-padding: 15; -fx-border-radius: 8;");

        for (int i = 0; i < 7; i++) {
            TableauPileView tableauView = new TableauPileView(game.getTableau().get(i));
            final int index = i;
            tableauView.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2) {
                    controller.handleTableauToFoundation(index + 1);
                } else if (e.getClickCount() == 1) {
                    TableauDeck tableauDeck = game.getTableau().get(index);
                    if (!tableauDeck.isEmpty()) {
                        CartaInglesa topCard = tableauDeck.getUltimaCarta();
                        if (topCard.isFaceup()) {
                            controller.seleccionarCarta(topCard, "Tableau " + (index + 1));
                            selectedTableauSource = index;
                            selectedFoundationSource = null;
                            controller.showMessage("Tableau " + (index + 1) + " seleccionado como origen. Ahora elige destino.", false);
                        }
                    }
                }
            });
            tableauArea.getChildren().add(tableauView);
        }

        // Botón para cancelar selección - CENTRADO
        HBox cancelButtonContainer = new HBox();
        cancelButtonContainer.setAlignment(Pos.CENTER);
        cancelButtonContainer.setPadding(new Insets(10, 0, 0, 0));

        Button cancelTableauSelection = new Button("Cancelar Selección");
        cancelTableauSelection.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-pref-width: 120px; -fx-pref-height: 30px;");
        cancelTableauSelection.setOnAction(e -> {
            selectedTableauSource = null;
            selectedFoundationSource = null;
            controller.getSelectionManager().clearSelection();
            controller.showMessage("Selección de Tableau cancelada", false);
        });

        cancelButtonContainer.getChildren().add(cancelTableauSelection);

        tableauAreaWithButtons.getChildren().addAll(tableauButtonsBox, tableauArea, cancelButtonContainer);
        gamePanel.getChildren().addAll(topAreaWithButtons, tableauAreaWithButtons);

        return gamePanel;
    }

    private solitaireGUI.Pila<solitaire.FoundationDeck> getFoundationThroughReflection() {
        try {
            java.lang.reflect.Field foundationField = solitaire.SolitaireGame.class.getDeclaredField("foundation");
            foundationField.setAccessible(true);
            @SuppressWarnings("unchecked")
            solitaireGUI.Pila<solitaire.FoundationDeck> foundations =
                    (solitaireGUI.Pila<solitaire.FoundationDeck>) foundationField.get(game);
            return foundations;
        } catch (Exception e) {
            solitaireGUI.Pila<solitaire.FoundationDeck> fallbackFoundations = new solitaireGUI.Pila<>();
            for (DeckOfCards.Palo palo : DeckOfCards.Palo.values()) {
                fallbackFoundations.push(new solitaire.FoundationDeck(palo));
            }
            return fallbackFoundations;
        }
    }

    public GameController getController() {
        return controller;
    }

    public Integer getSelectedTableauSource() {
        return selectedTableauSource;
    }
}