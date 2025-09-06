//package solitaireGUI;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import solitaire.SolitaireGame;

public class SolitaireGUI extends Application {
    private SolitaireGame game;
    private solitaireGUI.SolitaireView view;
    private solitaireGUI.GameController controller;

    @Override
    public void start(Stage primaryStage) {
        game = new SolitaireGame();
        view = new solitaireGUI.SolitaireView(game);
        controller = view.getController();

        Scene scene = new Scene(view, 1200, 600);
        primaryStage.setTitle("Solitaire - ¡Haz clic en las cartas!");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}