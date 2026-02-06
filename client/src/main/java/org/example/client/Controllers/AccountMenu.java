package org.example.client.Controllers;

import com.google.gson.Gson;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import org.example.client.Enums.RequestType;
import org.example.client.Enums.ResponseStatus;
import org.example.client.Models.Entities.Status;
import org.example.client.Models.TCP.Request;
import org.example.client.Models.TCP.Response;
import org.example.client.Serializer.GsonConfig;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class AccountMenu implements Initializable {
    private final Gson gson = GsonConfig.getGson();
    @FXML
    private Label userName;
    @FXML
    private Rectangle darkRectangle;
    @FXML
    private AnchorPane settings;
    @FXML
    private TextField card;
    private Stage stage;
    private Scene scene;
    private Parent root;

    public void exitAccount(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("startMenu.fxml"));
        root = loader.load();
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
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

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        userName.setText(ClientSocket.getUser().getLogin());
    }

    public void switchToMainMenu(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("mainMenu.fxml"));
        root = loader.load();
        MainMenu mainMenu = loader.getController();
        try {
            mainMenu.getProducts();
        } catch (IOException e) {
            AlertUtil.showServerInterruptError();
            return;
        }
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void switchToOrderList(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("orderList.fxml"));
        root = loader.load();
        OrderList orderList = loader.getController();
        if (orderList.setOrderContainer(ClientSocket.getUser())) {
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        }
    }

    public void switchToEditProfileMenu(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("editProfileMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void showSettings(ActionEvent event) {
        card.setText(ClientSocket.getUser().getCardDetails());
        darkRectangle.setVisible(true);
        settings.setVisible(true);
    }

    public void closeSettings(ActionEvent event) {
        darkRectangle.setVisible(false);
        settings.setVisible(false);
    }

    public void addCardDetails(ActionEvent event) {
        String cardText = card.getText().replaceAll("\\s+", "");
        if (!cardText.matches("\\d+")) {
            AlertUtil.showError("Некорректный номер карты!");
            return;
        }
        String prevCard = ClientSocket.getUser().getCardDetails();
        ClientSocket.getUser().setCardDetails(cardText);
        try {
            Request requestModel = new Request();
            requestModel.setRequestType(RequestType.ADD_CARD_DETAILS);
            requestModel.setRequestMessage(gson.toJson(ClientSocket.getUser()));
            ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
            ClientSocket.getInstance().getOut().flush();
            String answer = ClientSocket.getInstance().getIn().readLine();
            Response responseModel = gson.fromJson(answer, Response.class);
            if (responseModel.getResponseStatus() != ResponseStatus.OK) {
                AlertUtil.showError(responseModel.getResponseMessage());
                ClientSocket.getUser().setCardDetails(prevCard);
            } else AlertUtil.showInformation(responseModel.getResponseMessage());
        } catch (IOException e) {
            AlertUtil.showServerInterruptError();
        }
    }

    public void switchToDiscountMenu(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("discountMenu.fxml"));
        root = loader.load();
        DiscountMenu discountMenu = loader.getController();
        if (discountMenu.fillTableView()) {
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        }
    }

    public void deactivateAccount(ActionEvent event) {
        AlertUtil.showConfirmationAlert("Вы действительно хотите деактивировать аккаунт?", () -> {
            try {
                ClientSocket.getUser().setStatus(new Status("Удалён"));
                Request requestModel = new Request();
                requestModel.setRequestType(RequestType.UPDATE_USER);
                requestModel.setRequestMessage(gson.toJson(ClientSocket.getUser()));
                ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
                ClientSocket.getInstance().getOut().flush();
                ClientSocket.getInstance().getIn().readLine();
                exitAccount(event);
            } catch (IOException e) {
                AlertUtil.showServerInterruptError();
            }
        });
    }
}
