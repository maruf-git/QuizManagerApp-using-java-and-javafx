package com.example.quizmanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * QuizManager Manger Application
 */
public class QuizApp extends Application {


    @Override
    public void start(Stage stage) throws IOException {
        // loading login fxml
        FXMLLoader fxmlLoader = new FXMLLoader(QuizApp.class.getResource("login.fxml"));


        Scene scene = new Scene(fxmlLoader.load(), 600, 600);

        stage.setTitle("QuizManager - Login");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
