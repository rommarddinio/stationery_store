package org.example.client.Controllers;

import com.google.gson.Gson;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.client.Models.Entities.User;
import org.example.client.Models.TCP.Request;
import org.example.client.Enums.RequestType;
import org.example.client.Models.TCP.Response;
import org.example.client.Enums.ResponseStatus;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;
import javafx.event.ActionEvent;

import java.io.IOException;

public class RegisterMenu {
    @FXML
    private TextField firstnameField;
    @FXML
    private TextField lastnameField;
    @FXML
    private TextField mailField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField loginField;
    @FXML
    private TextField passwordField;

    private Stage stage;
    private Scene scene;
    private Parent root;

    public void registerButton(ActionEvent event) {
        if (firstnameField.getText().isEmpty()) {
            AlertUtil.showWarning("Пожалуйста, введите имя.");
            return;
        }
        if (lastnameField.getText().isEmpty()) {
            AlertUtil.showWarning("Пожалуйста, введите фамилию.");
            return;
        }
        if (mailField.getText().isEmpty()) {
            AlertUtil.showWarning("Пожалуйста, введите email.");
            return;
        }
        if (!mailField.getText().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            AlertUtil.showWarning("Некорректный формат email.");
            return;
        }
        if (phoneField.getText().isEmpty()) {
            AlertUtil.showWarning("Пожалуйста, введите номер телефона.");
            return;
        }
        if (!phoneField.getText().matches("^\\+?\\d{10,15}$")) {
            AlertUtil.showWarning("Некорректный номер телефона.");
            return;
        }
        if (loginField.getText().isEmpty()) {
            AlertUtil.showWarning("Пожалуйста, введите логин.");
            return;
        }
        if (passwordField.getText().isEmpty()) {
            AlertUtil.showWarning("Пожалуйста, введите пароль.");
            return;
        }
        try {
            User user = new User();
            user.setFirstName(firstnameField.getText());
            user.setLastName(lastnameField.getText());
            user.setMail(mailField.getText());
            user.setPhone(phoneField.getText());
            user.setLogin(loginField.getText());
            user.setPassword(passwordField.getText());

            Request requestModel = new Request();
            requestModel.setRequestMessage(new Gson().toJson(user));
            requestModel.setRequestType(RequestType.REGISTER);

            ClientSocket.getInstance().getOut().println(new Gson().toJson(requestModel));
            ClientSocket.getInstance().getOut().flush();

            String answer = ClientSocket.getInstance().getIn().readLine();
            Response responseModel = new Gson().fromJson(answer, Response.class);
            if (responseModel.getResponseStatus() != ResponseStatus.OK) {
                AlertUtil.showError(responseModel.getResponseMessage());
            } else {
                AlertUtil.showInformation(responseModel.getResponseMessage());
                ClientSocket.setUser(new Gson().fromJson(responseModel.getResponseData(), User.class));
                FXMLLoader loader = new FXMLLoader(getClass().getResource("mainMenu.fxml"));
                root = loader.load();
                stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                scene = new Scene(root);
                stage.setScene(scene);
                stage.centerOnScreen();
                stage.show();
            }
        } catch (IOException e) {
            AlertUtil.showError("Ошибка сервера. Попробуйте позже.");
        }
    }

    public void switchToLogin(ActionEvent event)  {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("loginMenu.fxml"));
        try {
            root = loader.load();
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            AlertUtil.showError(e.getMessage());
        }
    }

}
