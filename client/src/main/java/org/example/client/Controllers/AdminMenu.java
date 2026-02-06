package org.example.client.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.client.Utility.ClientSocket;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ResourceBundle;

public class AdminMenu implements Initializable {

    @FXML
    private Label userName;
    private Stage stage;
    private Scene scene;
    private Parent root;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        userName.setText(ClientSocket.getUser().getLogin());
    }

    public void switchColor(MouseEvent event) {
        Button button = (Button)event.getSource();
        ColorAdjust darkenEffect = new ColorAdjust();
        darkenEffect.setBrightness(-0.1);
        button.setEffect(darkenEffect);
    }

    public void backColor(MouseEvent event) {
        Button button = (Button) event.getSource();
        button.setEffect(null);
    }

    public void exitAccount(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("startMenu.fxml"));
        root = loader.load();
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void switchToProductList(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("adminProductList.fxml"));
        root = loader.load();
        AdminProductList adminProductList = loader.getController();
        if (adminProductList.fillTableView()) {
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        }
    }

    public void switchToUserList(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("adminUsersList.fxml"));
        root = loader.load();
        AdminUsersList adminUserList = loader.getController();
        if (adminUserList.fillTableView()) {
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        }
    }

    public void switchToStatistics(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("adminStatistics.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void switchToEditProfileMenu(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("editProfileMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
