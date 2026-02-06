package org.example.client.Controllers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.client.DTO.Wrapper;
import org.example.client.Enums.RequestType;
import org.example.client.Models.Entities.*;
import org.example.client.Models.TCP.Request;
import org.example.client.Models.TCP.Response;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;
import org.example.client.Serializer.GsonConfig;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.*;

public class OrderList {

    private final Gson gson = GsonConfig.getGson();
    @FXML
    private VBox orderContainer;
    @FXML
    private Button back;
    private Stage stage;
    private Scene scene;
    private Parent root;

    public boolean setOrderContainer(User user) {
        try {
            if (ClientSocket.getUser().getRole().getValue().equals("Администратор") && user != null) {
                Label userLabel = new Label("Пользователь: " + user.getLogin());
                userLabel.setStyle("-fx-font-size: 16px; -fx-font-style: italic; -fx-padding: 0 0 10 0;");
                orderContainer.getChildren().add(userLabel);
                back.setVisible(true);
            }
            List<Wrapper<Order, ProductOrder>> wrappers = getOrders(user);
            if(wrappers == null) {
                AlertUtil.showWarning("История заказов пуста!");
                return false;
            }
            Map<Order, List<ProductOrder>> ordersGrouped = new LinkedHashMap<>();

            for (Wrapper<Order, ProductOrder> wrapper : wrappers) {
                ordersGrouped.put(wrapper.getEntity(), wrapper.getItems());
            }
            for (Map.Entry<Order, List<ProductOrder>> entry : ordersGrouped.entrySet()) {
                Order order = entry.getKey();
                List<ProductOrder> products = entry.getValue();

                VBox orderBox = new VBox(10);
                orderBox.setPadding(new Insets(15));
                orderBox.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #aaa; -fx-border-radius: 6; -fx-background-radius: 6;");

                Label dateLabel = new Label("Дата заказа: " + order.getOrderDate());
                Label sumLabel = new Label("Сумма: " + order.getAmountOfMoney() + " руб.");
                dateLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
                sumLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

                VBox header = new VBox(5, dateLabel, sumLabel);
                VBox productList = new VBox(8);
                for (ProductOrder po : products) {
                    Product product = po.getId().getProduct();

                    HBox productLine = new HBox(10);
                    productLine.setAlignment(Pos.CENTER_LEFT);

                    ImageView imageView;
                    try {
                        imageView = new ImageView(new Image(new File(product.getPhotoPath()).toURI().toString()));
                    } catch (Exception e) {
                        imageView = new ImageView();
                    }
                    imageView.setFitWidth(50);
                    imageView.setFitHeight(50);

                    VBox productInfo = new VBox(2);
                    productInfo.getChildren().addAll(
                            new Label("Название: " + product.getName()),
                            new Label("Кол-во: " + po.getAmountOfProduct())
                    );

                    productLine.getChildren().addAll(imageView, productInfo);
                    if (ClientSocket.getUser().getRole().getValue().equals("Покупатель")) {
                        Button detailsButton = new Button("Подробнее");
                        detailsButton.setStyle("-fx-background-color: orange; -fx-text-fill: white;");
                        detailsButton.setUserData(product);
                        detailsButton.setOnAction(event -> {
                            try {
                                openItemPage(event);
                            } catch (IOException e) {
                                AlertUtil.showError("Ошибка сервера. Попробуйте позже.");
                            }
                        });
                        productLine.getChildren().add(detailsButton);
                    }
                    productList.getChildren().add(productLine);
                }

                orderBox.getChildren().addAll(header, productList);
                orderContainer.getChildren().add(orderBox);
            }
            return true;
        } catch (IOException e) {
            AlertUtil.showServerInterruptError();
            return false;
        }
    }

    public List<Wrapper<Order, ProductOrder>> getOrders(User user)  throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_ORDERS);
        if (ClientSocket.getUser().getRole().getValue().equals("Покупатель")) {
            requestModel.setRequestMessage(GsonConfig.getGson().toJson(ClientSocket.getUser()));
        } else requestModel.setRequestMessage(gson.toJson(user));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        Type type = new TypeToken<List<Wrapper<Order, ProductOrder>>>() {}.getType();
        return gson.fromJson(responseModel.getResponseData(), type);
    }

    public void openItemPage(ActionEvent event) throws IOException {
        Button button = (Button) event.getSource();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("productPage.fxml"));
        root = loader.load();
        ProductPage productPageController = loader.getController();
        Product product = (Product) button.getUserData();
        productPageController.setId(product.getProductId());
        if (productPageController.showProduct()) {
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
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
}
