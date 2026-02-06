package org.example.client.Controllers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;


import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URL;
import javafx.util.Duration;
import org.example.client.Models.Entities.Product;
import org.example.client.Models.TCP.Request;
import org.example.client.Enums.RequestType;
import org.example.client.Models.TCP.Response;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;

import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class MainMenu implements Initializable {
    @FXML
    private StackPane stackPane;
    @FXML
    private ImageView currentImageView, nextImageView;
    @FXML
    private HBox paper, write, school, office;
    @FXML
    private TextField searchField;
    @FXML
    private AnchorPane bar;
    @FXML
    private Rectangle darkRectangle;
    @FXML
    private AnchorPane promptSearch;
    private Stage stage;
    private Scene scene;
    private Parent root;
    private int currentIndex = 0;
    private final List<Image> banners = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        banners.add(new Image("org/example/client/images/6368861624.png"));
        banners.add(new Image("org/example/client/images/6368862394.jpg"));
        currentImageView.setImage(banners.get(currentIndex));
        int nextIndex = (currentIndex + 1) % banners.size();
        nextImageView.setImage(banners.get(nextIndex));
        nextImageView.setTranslateX(0);
        ImageView temp = currentImageView;
        currentImageView = nextImageView;
        nextImageView = temp;
        nextIndex = (nextIndex + 1) % banners.size();
        nextImageView.setImage(banners.get(nextIndex));
        nextImageView.setTranslateX(stackPane.getWidth());
        Timeline bannerTimeline = new Timeline(new KeyFrame(Duration.seconds(5), e -> {
            switchBannerImage(true);
        }));
        bannerTimeline.setCycleCount(Animation.INDEFINITE);
        bannerTimeline.play();
        try {
            addButtons(getProducts());
        } catch (IOException e) {
            AlertUtil.showError("Ошибка сервера. Попробуйте позже.");
        }

    }

    public List<Product> getProducts() throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_PRODUCTS_MAIN);
        ClientSocket.getInstance().getOut().println(new Gson().toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Type productListType = new TypeToken<List<Product>>(){}.getType();
        Response responseModel = new Gson().fromJson(answer, Response.class);
        return new Gson().fromJson(responseModel.getResponseData(), productListType);
    }

    public void addButtons(List<Product> products)  {
        for (Product product: products) {
            Button button = getButton(product);
            if (product.getCategory().getValue().equals("Письменные принадлежности")) {
                write.getChildren().add(button);
            }
            if (product.getCategory().getValue().equals("Бумажная продукция")) {
                paper.getChildren().add(button);
            }
            if (product.getCategory().getValue().equals("Офис")) {
                office.getChildren().add(button);
            }
            if (product.getCategory().getValue().equals("Школа")) {
                school.getChildren().add(button);
            }
        }
    }

    private Button getButton(Product product) {
        Button button = new Button(product.getName());
        button.setId(String.valueOf(product.getProductId()));
        button.setWrapText(true);
        button.setStyle("-fx-background-color: white; " +
                "-fx-pref-width: 200px; " +
                "-fx-pref-height: 140px; " +
                "-fx-alignment: center-left; " +
                "-fx-font-size: 12px; " +
                "-fx-font-weight: bold;");
        File file = new File(product.getPhotoPath());
        String url = file.toURI().toString();
        Image image = new Image(url);
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(100);
        imageView.setFitHeight(100);
        imageView.setPreserveRatio(true);
        button.setGraphic(imageView);
        button.setOnAction(event -> {
            try {
                openProductPage(event);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        button.setOnMouseEntered(event -> {
            switchColor(event);
            backColor(event);
        });
        button.setUserData(product);
        return button;
    }

    public void switchBannerImage (boolean swipeLeft) {
        double bannerWidth = stackPane.getWidth();
        double startX = swipeLeft ? bannerWidth : -bannerWidth;
        double endX = swipeLeft ? -bannerWidth : bannerWidth;
        if (swipeLeft) {
            currentIndex = (currentIndex + 1) % banners.size();
        } else {
            currentIndex = (currentIndex - 1 + banners.size()) % banners.size();
        }
        TranslateTransition currentTransition = new TranslateTransition(Duration.millis(500),
                currentImageView);
        currentTransition.setFromX(0);
        currentTransition.setToX(endX);
        TranslateTransition nextTransition = new TranslateTransition(Duration.millis(500),
                nextImageView);
        nextTransition.setFromX(startX);
        nextTransition.setToX(0);
        ImageView temp = currentImageView;
        currentImageView = nextImageView;
        nextImageView = temp;
        nextImageView.setTranslateX(0);
        currentTransition.play();
        nextTransition.play();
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

    public void showSearchMenu(MouseEvent event) {
        darkRectangle.setVisible(true);
        promptSearch.setVisible(true);
    }

    public void exitSearchBar(MouseEvent event) {
        searchField.deselect();
        darkRectangle.setVisible(false);
        promptSearch.setVisible(false);
        bar.requestFocus();
    }

    public void openProductPage(ActionEvent event) throws IOException {
        Button button = (Button) event.getSource();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("productPage.fxml"));
        root = loader.load();
        ProductPage productPageController = loader.getController();
        Product product = (Product) button.getUserData();
        productPageController.setId(product.getProductId());
        if(productPageController.showProduct()) {
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        }
    }

    public void switchToAccountMenu(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("accountMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void switchToCartMenu(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("cartMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void setSearch(ActionEvent event) throws IOException{
        Button button = (Button) event.getSource();
        searchField.setText(button.getText());
        switchToSearchMenu(event);
    }

    public void switchToSearchMenu (ActionEvent event) throws IOException {
        Button button = (Button) event.getSource();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("searchMenu.fxml"));
        root = loader.load();
        SearchMenu searchMenuController = loader.getController();
        if (!searchField.getText().isEmpty()) {
            searchMenuController.setSearchField(searchField.getText());
        } else searchMenuController.setCategoryField(button.getText());
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
