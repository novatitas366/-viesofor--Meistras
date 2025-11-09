package com.trafficgrid;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    private GameController gameController;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("TrafficGrid - Traffic Light Control Game");

        Canvas canvas = new Canvas(Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);

        gameController = new GameController(canvas, scene);
        gameController.start();


        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    @Override
    public void stop() {
        if (gameController != null) {
            gameController.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
