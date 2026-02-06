package org.example.client;

import javafx.application.Platform;
import org.example.client.Utility.ClientSocket;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.*;

import java.io.IOException;


public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        ClientSocket.getInstance().getSocket();
        Parent root = FXMLLoader.load(getClass().getResource("/org/example/client/Controllers/startMenu.fxml"));
        Scene scene = new Scene(root, 500, 600, Color.BLUE);
        Image icon = new Image("org/example/client/images/icon.png");
        stage.setResizable(false);
        stage.getIcons().add(icon);
        stage.setTitle("Noted!");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}