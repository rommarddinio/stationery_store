package org.example.client.Controllers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import org.example.client.Models.Entities.Status;
import org.example.client.Models.Entities.User;
import org.example.client.Models.TCP.Request;
import org.example.client.Enums.RequestType;
import org.example.client.Models.TCP.Response;
import org.example.client.Serializer.GsonConfig;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class AdminUsersList {
    private final Gson gson = GsonConfig.getGson();
    @FXML
    private TableView<User> tableView;
    @FXML
    private TableColumn<User, Integer> id;
    @FXML
    private TableColumn<User, String> login;
    @FXML
    private TableColumn<User, String> firstname;
    @FXML
    private TableColumn<User, String> lastname;
    @FXML
    private TableColumn<User, String> phone;
    @FXML
    private TableColumn<User, String> mail;
    @FXML
    private TableColumn<User, String> status;
    @FXML
    private TableColumn<User, Void> action;
    @FXML
    private ChoiceBox<Status> statusChoiceBox;
    @FXML
    private AnchorPane statusWindow;
    @FXML
    private Rectangle darkRectangle;

    private User currentUser;

    private Stage stage;
    private Scene scene;
    private Parent root;

    public boolean fillTableView() {
        try {
            List<User> customers = getCustomers();
            ObservableList<User> observableProductList = FXCollections.observableArrayList(customers);
            setTableView();
            tableView.setItems(observableProductList);
            return true;
        } catch (IOException e) {
            AlertUtil.showError("Ошибка сервера. Попробуйте позже");
            return false;
        }
    }

    public void openStatusWindow(ActionEvent event) throws IOException {
        try {
            setStatuses();
            statusWindow.setVisible(true);
            darkRectangle.setVisible(true);
        } catch (IOException e) {
            AlertUtil.showError("Ошибка сервера. Попробуйте позже.");
        }
    }

    public void closeStatusWindow(ActionEvent event) {
        statusWindow.setVisible(false);
        darkRectangle.setVisible(false);
        currentUser = null;
    }

    public void updateStatus(ActionEvent event)  {
        currentUser.setStatus(statusChoiceBox.getValue());
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.UPDATE_USER);
        requestModel.setRequestMessage(gson.toJson(currentUser));
        try {
            ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
            ClientSocket.getInstance().getOut().flush();
            ClientSocket.getInstance().getIn().readLine();
            fillTableView();
        } catch (IOException e) {
            AlertUtil.showError("Ошибка сервера. Попробуйте позже.");
        }
    }

    public void setStatuses() throws IOException {
        ObservableList<Status> statuses = FXCollections.observableArrayList(getStatuses());
        statuses.remove(2);
        statusChoiceBox.setItems(statuses);
    }

    public List<Status> getStatuses() throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_STATUSES);
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        Type statusList = new TypeToken<List<Status>>(){}.getType();
        return gson.fromJson(responseModel.getResponseData(), statusList);
    }

    public void setTableView() {
        tableView.setPlaceholder(new Label("Нет пользователей для отображения"));
        id.setCellValueFactory(new PropertyValueFactory<>("shopUserId"));
        login.setCellValueFactory(new PropertyValueFactory<>("login"));
        firstname.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastname.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        phone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        mail.setCellValueFactory(new PropertyValueFactory<>("mail"));
        status.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getStatus() != null ? cellData.getValue().getStatus().getValue() : "—"
                )
        );
        action.setCellFactory(col -> new TableCell<>() {
            private final Button editButton = new Button("Статус");
            private final Button orderButton = new Button("Заказы");
            private final HBox hBox = new HBox(3, editButton, orderButton);
            {
                hBox.setAlignment(Pos.CENTER);
                editButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
                editButton.setOnAction(event -> {
                    currentUser = getTableView().getItems().get(getIndex());
                    try {
                        openStatusWindow(event);
                    } catch (IOException e) {
                        AlertUtil.showError("Ошибка сервера. Попробуйте позже.");
                    }
                });
                orderButton.setStyle("-fx-background-color: red; -fx-text-fill: white;");
                orderButton.setOnAction(event -> {
                    currentUser = getTableView().getItems().get(getIndex());
                    try {
                        switchToOrderList(event);
                    } catch (IOException e) {
                        AlertUtil.showError("Ошибка сервера. Попробуйте позже.");
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    User currentUser = getTableView().getItems().get(getIndex());
                    editButton.setDisable("Удалён".equals(currentUser.getStatus().getValue()));
                    setGraphic(hBox);
                }
            }
        });
    }

    public List<User> getCustomers() throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_CUSTOMERS);
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        Type type = new TypeToken<List<User>>(){}.getType();
        return gson.fromJson(responseModel.getResponseData(), type);
    }

    public void switchToAccountMenu(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("adminMenu.fxml"));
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
        if (orderList.setOrderContainer(currentUser)) {
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        }
    }

}
