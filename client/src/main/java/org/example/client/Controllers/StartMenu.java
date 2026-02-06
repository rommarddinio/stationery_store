package org.example.client.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.example.client.Models.Entities.Role;
import org.example.client.Utility.ClientSocket;

import java.io.IOException;

public class StartMenu {

    private Stage stage;
    private Scene scene;
    private Parent root;

    public void switchToLogin (ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("loginMenu.fxml"));
        root = loader.load();
        LoginMenu loginMenu = loader.getController();
        Button button = (Button) event.getSource();
        ClientSocket.getUser().setRole(new Role(button.getText()));
        loginMenu.hideRegisterButton(ClientSocket.getUser().getRole().getValue());
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
