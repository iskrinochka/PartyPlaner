package org.example.partyseatingplannerfx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Die FXML-Datei beschreibt die Oberfläche.
        // Wichtig: Der Pfad MUSS mit einem / beginnen.
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/partyseatingplannerfx/seating-view.fxml"));

        // Die Szene bekommt die geladene Oberfläche und eine Startgröße.
        Scene scene = new Scene(loader.load(), 850, 700);

        // Die CSS-Datei macht das Design der App.
        scene.getStylesheets().add(getClass().getResource("/org/example/partyseatingplannerfx/style.css").toExternalForm());

        // Fenster-Titel setzen und App anzeigen.
        primaryStage.setTitle("Party Seating Planner - ALDA Projekt");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        // Startet die JavaFX-Anwendung.
        launch(args);
    }
}
