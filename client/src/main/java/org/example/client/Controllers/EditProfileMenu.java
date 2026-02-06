package org.example.client.Controllers;

import com.google.gson.Gson;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.client.DTO.Pair;
import org.example.client.Enums.RequestType;
import org.example.client.Enums.ResponseStatus;
import org.example.client.Models.Entities.User;
import org.example.client.Models.TCP.Request;
import org.example.client.Models.TCP.Response;
import org.example.client.Serializer.GsonConfig;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class EditProfileMenu implements Initializable {
    private final Gson gson = GsonConfig.getGson();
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
    private PasswordField passwordField;
    @FXML
    private PasswordField newPasswordField;

    private Stage stage;
    private Scene scene;
    private Parent root;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setWindow(ClientSocket.getUser());
    }

    public void setWindow(User user) {
        firstnameField.setText(user.getFirstName());
        lastnameField.setText(user.getLastName());
        mailField.setText(user.getMail());
        phoneField.setText(user.getPhone());
        loginField.setText(user.getLogin());
    }

    public void updateUser(ActionEvent event) {
        try {
            User user = ClientSocket.getUser().clone();
            if(!passwordField.getText().isEmpty() && !newPasswordField.getText().isEmpty()) {
                User updatedPassword = ClientSocket.getUser().clone();
                updatedPassword.setPassword(passwordField.getText());
                if (!updatePassword(updatedPassword, newPasswordField.getText())) return;
            }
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
            User userSend = ClientSocket.getUser();
            userSend.setFirstName(firstnameField.getText());
            userSend.setLastName(lastnameField.getText());
            userSend.setMail(mailField.getText());
            userSend.setPhone(phoneField.getText());
            userSend.setLogin(loginField.getText());
            Request requestModel = new Request();
            requestModel.setRequestType(RequestType.UPDATE_USER);
            requestModel.setRequestMessage(gson.toJson(userSend));
            ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
            ClientSocket.getInstance().getOut().flush();
            String answer = ClientSocket.getInstance().getIn().readLine();
            Response responseModel = gson.fromJson(answer, Response.class);
            if (responseModel.getResponseStatus() != ResponseStatus.OK) {
                AlertUtil.showError(responseModel.getResponseMessage());
                ClientSocket.setUser(user);
            } else AlertUtil.showInformation(responseModel.getResponseMessage());
        } catch (IOException e) {
            AlertUtil.showServerInterruptError();
        }
    }

    public boolean updatePassword(User user, String newPassword) throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.UPDATE_PASSWORD);
        requestModel.setRequestMessage(gson.toJson(new Pair<>(user, newPassword)));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        if (responseModel.getResponseStatus() != ResponseStatus.OK) {
            AlertUtil.showError(responseModel.getResponseMessage());
            return false;
        } else {
            AlertUtil.showInformation(responseModel.getResponseMessage());
            User updatedUser = gson.fromJson(responseModel.getResponseData(), User.class);
            ClientSocket.getUser().setPassword(updatedUser.getPassword());
            return true;
        }
    }

    public void switchToAccountMenu(ActionEvent event) throws IOException {
        if (ClientSocket.getUser().getRole().getValue().equals("Администратор")) {
            root = FXMLLoader.load(getClass().getResource("adminMenu.fxml"));
        } else root = FXMLLoader.load(getClass().getResource("accountMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
