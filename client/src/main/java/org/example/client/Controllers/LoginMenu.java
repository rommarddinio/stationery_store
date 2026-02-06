package org.example.client.Controllers;
import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.*;
import lombok.*;
import org.example.client.Exceptions.ServerUnavailableException;
import org.example.client.Models.Entities.Status;
import org.example.client.Models.Entities.User;
import org.example.client.Models.TCP.Request;
import org.example.client.Enums.RequestType;
import org.example.client.Models.TCP.Response;
import org.example.client.Enums.ResponseStatus;
import org.example.client.Serializer.GsonConfig;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;


import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

@NoArgsConstructor
public class LoginMenu implements Initializable {
    private final Gson gson = GsonConfig.getGson();
    @FXML
    private TextField loginField;
    @FXML
    private TextField passwordField;
    @FXML
    private Button registerButton;
    private Stage stage;
    private Scene scene;
    private Parent root;

    public void switchToMainMenu(ActionEvent event)  {
        User user = new User();
        user.setLogin(loginField.getText());
        user.setPassword(passwordField.getText());
        user.setRole(ClientSocket.getUser().getRole());
        Request requestModel = new Request();
        requestModel.setRequestMessage(gson.toJson(user));
        requestModel.setRequestType(RequestType.LOGIN);
        try {
            if (ClientSocket.getInstance().getOut() == null || ClientSocket.getInstance().getIn() == null) {
                throw new ServerUnavailableException();
            }
            ClientSocket.getInstance().getOut().println(new Gson().toJson(requestModel));
            ClientSocket.getInstance().getOut().flush();
            String answer = ClientSocket.getInstance().getIn().readLine();

            Response responseModel = gson.fromJson(answer, Response.class);
            if (responseModel.getResponseStatus() != ResponseStatus.OK) {
                AlertUtil.showError(responseModel.getResponseMessage());
            } else {
                User foundUser = gson.fromJson(responseModel.getResponseData(), User.class);
                if (foundUser.getStatus().getValue().equals("Удалён")) {
                    AlertUtil.showConfirmationAlert("Вы хотите активировать аккаунт вновь?",() ->{
                        try {
                            foundUser.setStatus(new Status("Активен"));
                            updateUser(foundUser);
                            switchToMainMenu(event);
                        } catch (IOException e) {
                            AlertUtil.showError("Ошибка сервера. Попробуйте позже.");
                        }});
                    return;
                }
                ClientSocket.setUser(foundUser);
                FXMLLoader loader;
                if (ClientSocket.getUser().getRole().getValue().equals("Покупатель")) {
                    loader = new FXMLLoader(getClass().getResource("mainMenu.fxml"));
                } else {
                    loader = new FXMLLoader(getClass().getResource("adminMenu.fxml"));
                }
                root = loader.load();
                stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                scene = new Scene(root);
                stage.setScene(scene);
                stage.centerOnScreen();
                stage.show();
            }
        } catch (ServerUnavailableException e) {
            AlertUtil.showError(e.getMessage());
        } catch (IOException e) {
            AlertUtil.showServerInterruptError();
        }
    }

    public void switchToRegister(ActionEvent event)  {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("registerMenu.fxml"));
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

    public void switchToStart(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("startMenu.fxml"));
        root = loader.load();
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void hideRegisterButton(String role) {
        if (role.equals("Администратор")) {
            registerButton.setVisible(false);
        }
    }

    public void updateUser(User user) throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.UPDATE_USER);
        requestModel.setRequestMessage(new Gson().toJson(user));
        ClientSocket.getInstance().getOut().println(new Gson().toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = new Gson().fromJson(answer, Response.class);
        AlertUtil.showInformation(responseModel.getResponseMessage());
        ClientSocket.setUser(user);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Platform.runLater(() -> registerButton.requestFocus());
    }
}