package org.example.client.Controllers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import lombok.Setter;
import org.example.client.DTO.Wrapper;
import org.example.client.Enums.ResponseStatus;
import org.example.client.Models.CompositeKeys.UserProductId;
import org.example.client.Models.Entities.*;
import org.example.client.Models.TCP.Request;
import org.example.client.Enums.RequestType;
import org.example.client.Models.TCP.Response;
import org.example.client.Serializer.GsonConfig;
import org.example.client.Utility.*;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class ProductPage {
    private final Gson gson = GsonConfig.getGson();
    @FXML
    private ImageView mainImage;
    @FXML
    private Label mainName;
    @FXML
    private Rectangle darkRectangle;
    @FXML
    private Rectangle darkRectangle2;
    @FXML
    private TextField searchField;
    @FXML
    private AnchorPane bar;
    @FXML
    private Label characteristicsLabel;
    @FXML
    private Button priceHistoryButton;
    @FXML
    private AnchorPane priceHistoryPane;
    @FXML
    private LineChart<String, Number> priceChart;
    @FXML
    private CategoryAxis xAxis;
    @FXML
    private HBox hbox1, hbox2;
    @FXML
    private Button back;
    @Setter
    private Integer id;


    private Stage stage;
    private Scene scene;
    private Parent root;

    public Wrapper<Product, Characteristic> getProduct() throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_PRODUCT);
        requestModel.setRequestMessage(gson.toJson(id));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        if (responseModel.getResponseStatus() == ResponseStatus.ERROR) {
            AlertUtil.showError(responseModel.getResponseMessage());
            return null;
        }
        Type type = new TypeToken<Wrapper<Product, Characteristic>>() {}.getType();
        return gson.fromJson(responseModel.getResponseData(), type);
    }

    public void addToCart(ActionEvent event) {
        try {
            Cart cart = new Cart(new UserProductId(ClientSocket.getUser(), getProduct().getEntity()), 1);
            Request requestModel = new Request();
            requestModel.setRequestType(RequestType.UPDATE_CART);
            requestModel.setRequestMessage(gson.toJson(cart));
            ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
            ClientSocket.getInstance().getOut().flush();
            String answer = ClientSocket.getInstance().getIn().readLine();
            Response responseModel = gson.fromJson(answer, Response.class);
            if (responseModel.getResponseStatus() == ResponseStatus.OK) {
                AlertUtil.showInformation(responseModel.getResponseMessage());
            } else AlertUtil.showError(responseModel.getResponseMessage());
        } catch (IOException e) {
            AlertUtil.showServerInterruptError();
        }
    }

    public void setProduct(Wrapper<Product, Characteristic> result) {
        priceHistoryButton.setUserData(result.getEntity());
        File file = new File(result.getEntity().getPhotoPath());
        String url = file.toURI().toString();
        mainImage.setImage(new Image(url));
        mainName.setText(result.getEntity().getName());
        StringBuilder buff = new StringBuilder();
        buff.append("Производитель: ").append(result.getEntity().getFabric().toString()).append("\n");
        buff.append("Цена: ").append(result.getEntity().getPrice()).append("\n");
        List<Characteristic> characteristics = result.getItems();
        for (Characteristic characteristic: characteristics) {
            buff.append(characteristic.toString());
        }
        characteristicsLabel.setText(buff.toString());
    }

    public boolean showProduct() {
        try {
            Wrapper<Product, Characteristic> result = getProduct();
            if (result != null) {
                List<Product> categoryProduct = getCategoryProducts(result.getEntity().getCategory());
                setProduct(result);
                setPriceHistory();
                hbox1.getChildren().clear();
                hbox2.getChildren().clear();
                int countInHBox1 = 0;
                for (Product product : categoryProduct) {
                    if (Objects.equals(product.getProductId(), result.getEntity().getProductId())) {
                        continue;
                    }
                    Node card = addProductCard(product);
                    if (countInHBox1 < 5) {
                        hbox1.getChildren().add(card);
                        countInHBox1++;
                    } else {
                        hbox2.getChildren().add(card);
                    }

                }
                return true;
            } else {
                return false;
            }
        } catch (IOException ex) {
            AlertUtil.showServerInterruptError();
            return false;
        }
    }

    public AnchorPane addProductCard(Product product) {
        AnchorPane card = new AnchorPane();
        card.setPrefSize(197, 250);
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
        return card;
    }

    private Button getButton(Product product) {
        Button viewButton = new Button("Посмотреть");
        viewButton.setOnMouseEntered(this::switchColor);
        viewButton.setOnMouseExited(this::backColor);
        viewButton.setUserData(product);
        viewButton.setLayoutX(0);
        viewButton.setLayoutY(240);
        viewButton.setPrefWidth(197);
        viewButton.setStyle("-fx-background-color:  oldlace; -fx-text-fill: black; -fx-border-color:  rgb(245, 142, 83);" +
                "-fx-font-family: 'Century Gothic';");

        viewButton.setOnAction(e -> {
            try {
                openProductPage(e);
            } catch (IOException ex) {
                AlertUtil.showServerInterruptError();
            }
        });
        return viewButton;
    }

    public void switchToMainMenu(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("mainMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void switchToAccountMenu(ActionEvent event) throws IOException {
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

    public void switchToCartMenu(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("cartMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void showPriceHistory(ActionEvent event) {
        bar.setOnMouseClicked(null);
        darkRectangle.setOnMouseClicked(null);
        darkRectangle2.setVisible(true);
        darkRectangle.setVisible(true);
        priceHistoryPane.setVisible(true);
    }

    public void setPriceHistory() throws IOException {
        priceChart.getData().clear();
        Product product = (Product) priceHistoryButton.getUserData();
        List<PriceHistory> history = getPriceHistory();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Цена");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM");
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(14);

        List<String> categories = new ArrayList<>();
        for (int i = 0; i <= 14; i++) {
            categories.add(startDate.plusDays(i).format(formatter));
        }

        Double initialPrice = product.getPrice();
        boolean hasChange = false;
        boolean usedOldPrice = false;

        if (history != null && !history.isEmpty()) {
            for (PriceHistory record : history) {
                LocalDate date = record.getChangeDate();
                if (!date.isBefore(startDate) && !date.isAfter(today)) {
                    if (!usedOldPrice) {
                        initialPrice = record.getOldPrice();
                        usedOldPrice = true;
                    }
                    hasChange = true;
                }
            }
        }

        String firstDate = startDate.format(formatter);
        series.getData().add(new XYChart.Data<>(firstDate, initialPrice));

        if (hasChange) {
            for (PriceHistory record : history) {
                LocalDate date = record.getChangeDate();
                if (!date.isBefore(startDate) && !date.isAfter(today)) {
                    String formattedDate = date.format(formatter);
                    series.getData().add(new XYChart.Data<>(formattedDate, record.getNewPrice()));
                }
            }
            String lastDate = today.format(formatter);
            XYChart.Data<String, Number> lastPoint = series.getData().get(series.getData().size() - 1);
            if (!lastPoint.getXValue().equals(lastDate)) {
                series.getData().add(new XYChart.Data<>(lastDate, lastPoint.getYValue()));
            }

        } else {
            String lastDate = today.format(formatter);
            series.getData().add(new XYChart.Data<>(lastDate, initialPrice));
        }

        priceChart.getData().add(series);
        xAxis.setCategories(FXCollections.observableArrayList(categories));
        xAxis.setTickLabelRotation(45);
        xAxis.setTickLabelGap(10);
    }

    public void closePriceHistory(ActionEvent event) {
        darkRectangle2.setVisible(false);
        darkRectangle.setVisible(false);
        priceHistoryPane.setVisible(false);
    }

    public List<PriceHistory> getPriceHistory () throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_PRICE_HISTORY);
        requestModel.setRequestMessage(gson.toJson(priceHistoryButton.getUserData()));
            ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
            ClientSocket.getInstance().getOut().flush();
            String answer = ClientSocket.getInstance().getIn().readLine();
            Response responseModel = gson.fromJson(answer, Response.class);
            Type type = new TypeToken<List<PriceHistory>>() {
            }.getType();
            return gson.fromJson(responseModel.getResponseData(), type);
    }

    public List<Product> getCategoryProducts (Category category) throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_CATEGORY_PRODUCT);
        requestModel.setRequestMessage(gson.toJson(category));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        Type type = new TypeToken<List<Product>>() {}.getType();
        return gson.fromJson(responseModel.getResponseData(), type);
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

    public void setBackButton() {
        back.setOnAction(event -> {
            try {
                switchToSearchMenu(event);
            } catch (IOException e) {
                AlertUtil.showServerInterruptError();
            }
        });
    }
    public void switchToSearchMenu (ActionEvent event) throws IOException {
        Button button = (Button) event.getSource();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("searchMenu.fxml"));
        root = loader.load();
        SearchMenu searchMenuController = loader.getController();
        if (!searchField.getText().isEmpty()) {
            searchMenuController.setSearchField(searchField.getText());
        } else searchMenuController.setCategoryField(button.getText());
        searchMenuController.setSearchField(searchField.getText());
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}

