package org.example.client.Controllers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.client.Enums.RequestType;
import org.example.client.Models.Entities.Category;
import org.example.client.Models.Entities.Fabric;
import org.example.client.Models.Entities.Product;
import org.example.client.Models.TCP.Request;
import org.example.client.Models.TCP.Response;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URL;
import java.util.*;

public class SearchMenu implements Initializable {

    @FXML
    private VBox productsContainer;
    @FXML
    private ChoiceBox<Category> categoryChoice;
    @FXML
    private ChoiceBox<Fabric> fabricChoice;
    @FXML
    private TextField minPrice;
    @FXML
    private TextField maxPrice;
    @FXML
    private CheckBox straightOrder;
    @FXML
    private CheckBox reverseOrder;
    @FXML
    private TextField searchField;

    private Stage stage;
    private Scene scene;
    private Parent root;

    private final List<AnchorPane> currentRow = new ArrayList<>();

    public void setProductsContainer() throws IOException {
        productsContainer.getChildren().clear();
        List<Product> products= getFilteredProducts();
        for (Product product: products) {
            addProductCard(product);
        }
        flushRemainingCards();
    }

    public void setSearchField(String value) throws IOException {
        searchField.setText(value);
        setProductsContainer();
    }

    public void setCategoryField(String value) throws IOException {
        categoryChoice.setItems(FXCollections.observableArrayList(getCategories()));
        for (Category cat : categoryChoice.getItems()) {
            if (cat.getValue().equals(value)) {
                categoryChoice.setValue(cat);
                break;
            }
        }
        setProductsContainer();
    }

    public List<Product> getFilteredProducts () throws IOException {
        Map<String, Object> filters = getStringObjectMap();
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.FILTER_PRODUCTS);
        requestModel.setRequestMessage(new Gson().toJson(filters));
        ClientSocket.getInstance().getOut().println(new Gson().toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Type type = new TypeToken<List<Product>>(){}.getType();
        Response responseModel = new Gson().fromJson(answer, Response.class);
        return new Gson().fromJson(responseModel.getResponseData(), type);
    }

    private Map<String, Object> getStringObjectMap() {
        Map<String, Object> filters = new HashMap<>();
        if (categoryChoice.getValue() != null) {
            filters.put("category", categoryChoice.getValue().getValue());
        }
        if (fabricChoice.getValue() != null) {
            filters.put("fabric", fabricChoice.getValue().getName());
        }
        if (!minPrice.getText().isEmpty()) {
            filters.put("minPrice", Double.parseDouble(minPrice.getText()));
        }
        if (!maxPrice.getText().isEmpty()) {
            filters.put("maxPrice", Double.parseDouble(maxPrice.getText()));
        }
        if (searchField.getText() != null && !searchField.getText().isEmpty()) {
            filters.put("search", searchField.getText());
        }
        if (straightOrder.isSelected()) {
            filters.put("sortOrder", "asc");
        } else if (reverseOrder.isSelected()) {
            filters.put("sortOrder", "desc");
        }
        return filters;
    }

    public void addProductCard(Product product) {
        AnchorPane card = new AnchorPane();
        card.setPrefSize(200, 250);
        card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #ccc; -fx-border-radius: 2; -fx-background-radius: 2;");

        ImageView imageView = new ImageView();
        try {
            imageView.setImage(new Image(new File(product.getPhotoPath()).toURI().toString()));
        } catch (Exception e) {
            imageView.setImage(null);
        }
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(140);
        imageView.setFitHeight(140);
        imageView.setLayoutX(10);
        imageView.setLayoutY(10);

        Label nameLabel = new Label(product.getName());
        nameLabel.setLayoutX(10);
        nameLabel.setLayoutY(150);
        nameLabel.setWrapText(true);
        nameLabel.setPrefWidth(180);
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        Button viewButton = getButton(product);
        card.getChildren().addAll(imageView, nameLabel, viewButton);
        currentRow.add(card);

        if (currentRow.size() == 3) {
            HBox row = new HBox();
            row.setPrefSize(600, 250);
            row.setAlignment(Pos.CENTER);
            row.getChildren().addAll(currentRow);
            productsContainer.getChildren().add(row);
            currentRow.clear();
        }
    }

    private Button getButton(Product product) {
        Button viewButton = new Button("Посмотреть");
        viewButton.setUserData(product);
        viewButton.setLayoutX(0);
        viewButton.setLayoutY(190);
        viewButton.setPrefWidth(200);
        viewButton.setStyle("-fx-background-color:  oldlace; -fx-text-fill: black; -fx-border-color:  rgb(245, 142, 83);" +
                "-fx-font-family: 'Century Gothic';");

        viewButton.setOnAction(e -> {
            try {
                openItemPage(e);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });
        return viewButton;
    }

    public void flushRemainingCards() {
        if (!currentRow.isEmpty()) {
            HBox row = new HBox();
            row.setPrefSize(600, 250);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getChildren().addAll(currentRow);
            productsContainer.getChildren().add(row);
            currentRow.clear();
        }
    }

    public void switchToMainMenu(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("mainMenu.fxml"));
        root = loader.load();
        MainMenu mainMenu = loader.getController();
        try {
            mainMenu.getProducts();
        } catch (IOException e) {
            AlertUtil.showError("Ошибка сервера. Попробуйте позже");
            return;
        }
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void openItemPage(ActionEvent event) throws IOException {
        Button button = (Button) event.getSource();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("productPage.fxml"));
        root = loader.load();
        ProductPage productPageController = loader.getController();
        Product product = (Product) button.getUserData();
        productPageController.setId(product.getProductId());
        if(productPageController.showProduct()) {
            productPageController.setBackButton();
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        }
    }

    public void openAccountMenu(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("accountMenu.fxml"));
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

    public List<Category> getCategories() throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_CATEGORIES);
        ClientSocket.getInstance().getOut().println(new Gson().toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = new Gson().fromJson(answer, Response.class);
        Type type = new TypeToken<List<Category>>(){}.getType();
        return new Gson().fromJson(responseModel.getResponseData(), type);
    }

    public List<Fabric> getFabrics() throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_FABRICS);
        ClientSocket.getInstance().getOut().println(new Gson().toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = new Gson().fromJson(answer, Response.class);
        Type type = new TypeToken<List<Fabric>>(){}.getType();
        return new Gson().fromJson(responseModel.getResponseData(), type);
    }

    public void addFilters(ActionEvent event) throws IOException {
        setProductsContainer();
    }

    public void clearFilters(ActionEvent event) throws IOException {
        maxPrice.clear();
        minPrice.clear();
        straightOrder.setSelected(false);
        reverseOrder.setSelected(false);
        categoryChoice.setValue(null);
        fabricChoice.setValue(null);
        searchField.setText("");
        setProductsContainer();
    }

    public void switchToCartMenu(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("cartMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            categoryChoice.setItems(FXCollections.observableArrayList(getCategories()));
            fabricChoice.setItems(FXCollections.observableArrayList(getFabrics()));
            straightOrder.setOnAction(e -> {
                if (straightOrder.isSelected()) {
                    reverseOrder.setSelected(false);
                }
            });

            reverseOrder.setOnAction(e -> {
                if (reverseOrder.isSelected()) {
                    straightOrder.setSelected(false);
                }
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }



}
