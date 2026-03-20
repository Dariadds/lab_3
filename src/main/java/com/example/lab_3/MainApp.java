package com.example.lab_3;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/lab_3/slideshow.fxml"));
        Scene scene = new Scene(loader.load(), 650, 800);

        primaryStage.setTitle("Просмотр изображений - Лабораторная работа 3");
        primaryStage.setScene(scene);
        primaryStage.show();
        scene.getRoot().requestFocus();
        System.out.println("Рабочая директория: " + System.getProperty("user.dir"));
    }

    public static void main(String[] args) {
        launch(args);
    }
}