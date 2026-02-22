package com.spa.monkeytyper;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("main-view.fxml"));
// доделать раскладку + изменение размера + фулл сайз + рандом для яз + баганая открывашка
        Scene scene = new Scene(loader.load(), 1000, 500);
        stage.setTitle("Typing Trainer");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        scene.getRoot().requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}