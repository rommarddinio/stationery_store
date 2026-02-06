package org.example.client.Controllers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.client.Enums.RequestType;
import org.example.client.Enums.ResponseStatus;
import org.example.client.Models.Entities.*;
import org.example.client.Models.TCP.Request;
import org.example.client.Models.TCP.Response;
import org.example.client.Serializer.GsonConfig;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class CartMenu implements Initializable {
    private final Gson gson = GsonConfig.getGson();
    @FXML
    private VBox cartContainer;
    @FXML
    private ScrollPane scrollPane;
    @FXML
    private Label totalPrice;

    private Stage stage;
    private Scene scene;
    private Parent root;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        scrollPane.setContent(cartContainer);
        scrollPane.setFitToWidth(true);
        fillCart();
    }

    public void fillCart() {
        try {
            List<Cart> cartList = getUserCart();
            for(Cart cart: cartList) {
                addProductToCart(cart);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        calculatePrice();
    }

    public List<Cart> getUserCart() throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_USER_CART);
        requestModel.setRequestMessage(gson.toJson(ClientSocket.getUser()));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        Type type = new TypeToken<List<Cart>>(){}.getType();
        return gson.fromJson(responseModel.getResponseData(), type);
    }

    public void addProductToCart(Cart cart) throws IOException {
        Product product = cart.getId().getProduct();
        AnchorPane productCard = new AnchorPane();
        productCard.setUserData(cart);
        productCard.setPrefSize(1000, 150);
        productCard.setStyle("-fx-background-color: #f4f4f4; -fx-background-radius: 10;");

        ImageView imageView = new ImageView();
        try {
            Image image = new Image(new FileInputStream(product.getPhotoPath()));
            imageView.setImage(image);
        } catch (FileNotFoundException e) {
            imageView.setImage(null);
        }
        imageView.setFitWidth(100);
        imageView.setFitHeight(100);
        imageView.setLayoutX(10);
        imageView.setLayoutY(25);

        Label nameLabel = new Label(product.getName());
        nameLabel.setLayoutX(120);
        nameLabel.setLayoutY(10);
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label categoryLabel = new Label("Категория: " + (product.getCategory() != null ? product.getCategory().getValue() : "N/A"));
        categoryLabel.setLayoutX(120);
        categoryLabel.setLayoutY(40);

        Label fabricLabel = new Label("Производитель: " + (product.getFabric() != null ? product.getFabric().getName() : "N/A"));
        fabricLabel.setLayoutX(120);
        fabricLabel.setLayoutY(60);

        Label priceLabel = new Label(String.format("Цена: %.2f руб.", product.getPrice()));
        priceLabel.setLayoutX(120);
        priceLabel.setLayoutY(80);
        priceLabel.setStyle("-fx-text-fill: #4CAF50;");

        Label amountLabel = new Label(cart.getQuantity().toString());
        amountLabel.setLayoutX(500);
        amountLabel.setLayoutY(55);
        amountLabel.setStyle("-fx-text-fill: #333;");

        Button minusButton = new Button("-");
        minusButton.setLayoutX(450);
        minusButton.setLayoutY(50);
        minusButton.setStyle("-fx-background-color: orange; -fx-text-fill: white;");
        if (Integer.parseInt(amountLabel.getText()) <= 1) {
            minusButton.setDisable(true);
        }
        minusButton.setOnAction(event -> {
            decreaseQuantity(amountLabel);
            minusButton.setDisable(Integer.parseInt(amountLabel.getText()) == 1);
        });

        Button plusButton = new Button("+");
        plusButton.setLayoutX(530);
        plusButton.setLayoutY(50);
        plusButton.setStyle("-fx-background-color: orange; -fx-text-fill: white;");
        plusButton.setOnAction(event -> {
            increaseQuantity(amountLabel);
            if (Integer.parseInt(amountLabel.getText()) > 1) {
                minusButton.setDisable(false);
            }
        });

        Button removeButton = new Button("Удалить");
        removeButton.setLayoutX(880);
        removeButton.setLayoutY(55);
        removeButton.setStyle("-fx-background-color: #e53935; -fx-text-fill: white;");
        removeButton.setUserData(cart);
        removeButton.setOnAction(event -> {
            try {
                deleteProductFromCart(event);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        productCard.getChildren().addAll(imageView, nameLabel, categoryLabel, fabricLabel, priceLabel,
                amountLabel, plusButton, minusButton, removeButton);

        cartContainer.getChildren().add(productCard);
    }

    public void deleteProductFromCart(ActionEvent event) throws IOException {
        Button button = (Button) event.getSource();
        Cart cartToDelete = (Cart) button.getUserData();
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.DELETE_PRODUCT_FROM_CART);
        requestModel.setRequestMessage(gson.toJson(cartToDelete));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        ClientSocket.getInstance().getIn().readLine();
        AnchorPane cardToRemove = (AnchorPane) button.getParent();
        cartContainer.getChildren().remove(cardToRemove);
        calculatePrice();
    }

    public void switchToMainMenu(ActionEvent event) throws IOException {
        try {
            updateCart();
        } catch (IOException e) {
            AlertUtil.showError("Ошибка сервера. Попробуйте позже.");
            return;
        }
        root = FXMLLoader.load(getClass().getResource("mainMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void switchToAccountMenu(ActionEvent event) throws IOException {
        try {
            updateCart();
        } catch (IOException e) {
            AlertUtil.showError("Ошибка сервера. Попробуйте позже.");
            return;
        }
        root = FXMLLoader.load(getClass().getResource("accountMenu.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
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

    public void calculatePrice() {
        double price = 0.0;
        List<Node> cards = cartContainer.getChildren();
        for (Node node: cards) {
            AnchorPane card = (AnchorPane) node;
            Cart cart = (Cart) card.getUserData();
            price+=cart.getId().getProduct().getPrice() * cart.getQuantity();
        }
        totalPrice.setText(String.format(Locale.US, "%.2f",price));
    }

    public void commitOrder(ActionEvent event) {
        try {
            updateCart();
            if (ClientSocket.getUser().getCardDetails() == null || ClientSocket.getUser().getCardDetails().isEmpty()) {
                AlertUtil.showWarning("Способ оплаты не настроен. Добавьте реквизиты в настройках пользователя.");
                return;
            }
            Request requestModel = new Request();
            requestModel.setRequestType(RequestType.CREATE_ORDER);
            requestModel.setRequestMessage(gson.toJson(ClientSocket.getUser()));
            ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
            ClientSocket.getInstance().getOut().flush();
            String answer = ClientSocket.getInstance().getIn().readLine();
            Response responseModel = gson.fromJson(answer, Response.class);
            if (responseModel.getResponseStatus() == ResponseStatus.ERROR) {
                AlertUtil.showWarning(responseModel.getResponseMessage());
                return;
            } else {
                AlertUtil.showInformation(responseModel.getResponseMessage());
                clearCart();
            }
            ClientSocket.getUser().setAmountOfRansom(ClientSocket.getUser().getAmountOfRansom()+Double.parseDouble(totalPrice.getText()));
            calculatePrice();
        } catch (IOException e) {
            AlertUtil.showError("Ошибка сервера. Попробуйте позже.");
        }
    }

    public void clearCart() throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.CLEAR_CART);
        requestModel.setRequestMessage(gson.toJson(ClientSocket.getUser()));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        ClientSocket.getInstance().getIn().readLine();
        cartContainer.getChildren().clear();
    }

    public void decreaseQuantity(Label amountLabel) {
        int amount = Integer.parseInt(amountLabel.getText());
        amount--;
        amountLabel.setText(Integer.toString(amount));
        AnchorPane parent = (AnchorPane) amountLabel.getParent();
        Cart cart = (Cart) parent.getUserData();
        cart.setQuantity(amount);
        parent.setUserData(cart);
        calculatePrice();
    }

    public void increaseQuantity(Label amountLabel) {
        int amount = Integer.parseInt(amountLabel.getText());
        amount++;
        amountLabel.setText(Integer.toString(amount));
        AnchorPane parent = (AnchorPane) amountLabel.getParent();
        Cart cart = (Cart) parent.getUserData();
        cart.setQuantity(amount);
        parent.setUserData(cart);
        calculatePrice();
    }

    public void updateCart() throws IOException {
        List<Node> nodes = cartContainer.getChildren();
        List<Cart> carts = new ArrayList<>();
        for (Node node: nodes) {
            Cart cart = (Cart) node.getUserData();
            carts.add(cart);
        }
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.UPDATE_ALL_CART);
        Type dataType = new TypeToken<List<Cart>>(){}.getType();
        requestModel.setRequestMessage(gson.toJson(carts, dataType));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        ClientSocket.getInstance().getIn().readLine();
    }
}
