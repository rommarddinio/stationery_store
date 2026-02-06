package org.example.client.Controllers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.beans.property.SimpleObjectProperty;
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
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.client.Enums.ResponseStatus;
import org.example.client.Models.CompositeKeys.CharacteristicId;
import org.example.client.Models.Entities.*;
import org.example.client.Models.TCP.Request;
import org.example.client.Enums.RequestType;
import org.example.client.Models.TCP.Response;
import org.example.client.Serializer.GsonConfig;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;
import org.example.client.DTO.Wrapper;


import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class AdminProductList {
    private final Gson gson = GsonConfig.getGson();
    @FXML
    private TableView<Product> tableView;
    @FXML
    private TableColumn<Product, Integer> id;
    @FXML
    private TableColumn<Product, String> name;
    @FXML
    private TableColumn<Product, String> category;
    @FXML
    private TableColumn<Product, String> fabric;
    @FXML
    private TableColumn<Product, Double> price;
    @FXML
    private TableColumn<Product, Integer> amount;
    @FXML
    private TableColumn<Product, Image> photo;
    @FXML
    private TableColumn<Product, String> deletedStatus;
    @FXML
    private TableColumn<Product, Void> action;
    @FXML
    private TextField nameField;
    @FXML
    private TextField categoryField;
    @FXML
    private TextField fabricField;
    @FXML
    private TextField priceField;
    @FXML
    private TextField amountField;
    @FXML
    private Label productID;
    @FXML
    private ImageView image;
    @FXML
    private AnchorPane updateWindow;
    @FXML
    private Rectangle darkRectangle;
    @FXML
    private TableView<Characteristic> characteristicTable;
    @FXML
    private TableColumn<Characteristic, String> typeColumn;
    @FXML
    private TableColumn<Characteristic, String> valueColumn;
    @FXML
    private Button saveButton;
    @FXML
    private AnchorPane filterWindow;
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
    private Label ID;
    @FXML
    private Button addPhoto;
    @FXML
    private TextField searchField;
    @FXML
    private Label status;
    @FXML
    private AnchorPane priceHistoryPane;
    @FXML
    private LineChart<String, Number> priceChart;
    @FXML
    private CategoryAxis xAxis;

    private Stage stage;
    private Scene scene;
    private Parent root;


    public boolean fillTableView() {
        try {
            List<Product> productList;
            boolean hasFilters =
                    categoryChoice.getValue() != null ||
                            fabricChoice.getValue() != null ||
                            !minPrice.getText().isEmpty() ||
                            !maxPrice.getText().isEmpty() ||
                            straightOrder.isSelected() ||
                            reverseOrder.isSelected() ||
                            (searchField.getText() != null && !searchField.getText().trim().isEmpty());
            if (hasFilters) {
                productList = getFilteredProducts();
            } else {
                productList = getProducts();
            }
            if (productList == null || productList.isEmpty()) {
                return false;
            }
            ObservableList<Product> observableProductList = FXCollections.observableArrayList(productList);
            setTableView();
            tableView.setItems(observableProductList);
            return true;
        } catch (IOException e) {
            AlertUtil.showServerInterruptError();
            return false;
        }
    }

    public List<Product> getFilteredProducts () throws IOException {
        Map<String, Object> filters = getStringObjectMap();
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.FILTER_PRODUCTS);
        requestModel.setRequestMessage(gson.toJson(filters));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Type type = new TypeToken<List<Product>>() {}.getType();
        Response responseModel = gson.fromJson(answer, Response.class);
        return gson.fromJson(responseModel.getResponseData(), type);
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

    public void updateScene(ActionEvent event) {
        fillTableView();
    }

    public void clearFilters(ActionEvent event) {
        maxPrice.clear();
        minPrice.clear();
        straightOrder.setSelected(false);
        reverseOrder.setSelected(false);
        categoryChoice.setItems(FXCollections.observableArrayList());
        fabricChoice.setItems(FXCollections.observableArrayList());
        searchField.setText("");
        fillTableView();
    }

    public void showFilterWindow(ActionEvent event) {
        try {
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
            ObservableList<Category> categories = FXCollections.observableArrayList(getCategories());
            ObservableList<Fabric> fabrics = FXCollections.observableArrayList(getFabrics());
            filterWindow.setVisible(true);
            darkRectangle.setVisible(true);
            categoryChoice.setItems(categories);
            fabricChoice.setItems(fabrics);
        } catch (IOException e) {
            AlertUtil.showServerInterruptError();
        }
    }

    public void closeFilterWindow(ActionEvent event) {
        filterWindow.setVisible(false);
        darkRectangle.setVisible(false);
    }

    public List<Category> getCategories() throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_CATEGORIES);
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        Type type = new TypeToken<List<Category>>() {}.getType();
        return gson.fromJson(responseModel.getResponseData(), type);

    }

    public List<Fabric> getFabrics() throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_FABRICS);
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        Type type = new TypeToken<List<Fabric>>() {}.getType();
        return gson.fromJson(responseModel.getResponseData(), type);
    }


    public void setTableView() {
        tableView.setPlaceholder(new Label("Нет продуктов для отображения"));
        id.setCellValueFactory(new PropertyValueFactory<>("productId"));
        name.setCellValueFactory(new PropertyValueFactory<>("name"));
        price.setCellValueFactory(new PropertyValueFactory<>("price"));
        amount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        category.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getCategory() != null ? cellData.getValue().getCategory().getValue() : "—"
                )
        );
        fabric.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getFabric() != null ? cellData.getValue().getFabric().getName() : "—"
                )
        );
        photo.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(
                        new Image("file:" + cellData.getValue().getPhotoPath(), 50, 50, true, true)
                )
        );
        photo.setCellFactory(col -> new TableCell<>() {
            private final ImageView imageView = new ImageView();
            {
                setAlignment(Pos.CENTER);
                imageView.setFitWidth(50);
                imageView.setFitHeight(50);
                imageView.setPreserveRatio(true);
            }
            @Override
            protected void updateItem(Image item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    imageView.setImage(item);
                    setGraphic(imageView);
                }
            }
        });

        deletedStatus.setCellValueFactory(cellData -> {
            Product product = cellData.getValue();
            return new SimpleStringProperty(product.getIsDeleted() ? "Удалён" : "Активен");
        });

        deletedStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label label = new Label(item);
                    if (item.equals("Удалён")) {
                        label.setStyle("-fx-text-fill: red;");
                    } else {
                        label.setStyle("-fx-text-fill: green;");
                    }
                    setGraphic(label);
                }
            }
        });

        action.setCellFactory(col -> new TableCell<>() {
            private final Button editButton = new Button("✎");
            private final Button deleteButton = new Button("🗑");
            private final Button restoreButton = new Button("⭯");
            private final Button priceHistoryButton = new Button("\uD83D\uDCC8");
            private final HBox hBox = new HBox(3, editButton, deleteButton, restoreButton, priceHistoryButton);

            {
                hBox.setAlignment(Pos.CENTER);

                editButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
                deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                restoreButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                priceHistoryButton.setStyle("-fx-background-color: orange; -fx-text-fill: white;");

                editButton.setOnAction(event -> {
                    Product product = getTableView().getItems().get(getIndex());
                    try {
                        setUpdateWindow(product.getProductId());
                    } catch (IOException e) {
                        AlertUtil.showServerInterruptError();
                    }
                });

                deleteButton.setOnAction(event -> {
                    Product product = getTableView().getItems().get(getIndex());
                    try {
                        deleteProduct(product);
                    } catch (IOException e) {
                        AlertUtil.showServerInterruptError();
                    }
                });

                restoreButton.setOnAction(event -> {
                    Product product = getTableView().getItems().get(getIndex());
                    try {
                        restoreProduct(product);
                    } catch (IOException e) {
                        AlertUtil.showServerInterruptError();
                    }
                });

                priceHistoryButton.setOnAction(event -> {
                    Product product = getTableView().getItems().get(getIndex());
                    try {
                        setPriceHistory(product);
                        showPriceHistory();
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
                    setGraphic(hBox);
                }
            }
        });

    }

    public void setCharacteristicTable(List<Characteristic> characteristics) {
        ObservableList<Characteristic> observableList = FXCollections.observableArrayList(characteristics);
        characteristicTable.setItems(observableList);
        typeColumn.setCellValueFactory(cellData -> {
            CharacteristicType type = cellData.getValue().getId().getType();
            return new SimpleStringProperty(type != null ? type.getValue() : "");
        });
        valueColumn.setCellValueFactory(cellData -> {
            CharacteristicValue value = cellData.getValue().getId().getValue();
            return new SimpleStringProperty(value != null ? value.getValue() : "");
        });

        typeColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        typeColumn.setOnEditCommit(event -> {
            Characteristic c = event.getRowValue();
            c.getId().setType(new CharacteristicType(event.getNewValue()));
        });
        typeColumn.setEditable(true);

        valueColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        valueColumn.setOnEditCommit(event -> {
            Characteristic c = event.getRowValue();
            c.getId().setValue(new CharacteristicValue(event.getNewValue()));
        });
        valueColumn.setEditable(true);

        characteristicTable.setEditable(true);
    }


    public void addCharacteristic(ActionEvent event) {
        CharacteristicType type = new CharacteristicType("");
        CharacteristicValue value = new CharacteristicValue("");
        CharacteristicId id = new CharacteristicId(type, value);
        Characteristic newChar = new Characteristic(id);
        characteristicTable.getItems().add(newChar);
        characteristicTable.refresh();
    }

    public void deleteCharacteristic(ActionEvent event) {
        Characteristic selected = characteristicTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            characteristicTable.getItems().remove(selected);
        }
    }

    public void setUpdateWindow(int id) throws IOException {
        Wrapper<Product, Characteristic> product = getProduct(id);
        saveButton.setOnAction(event -> {
            try {
                updateProduct(event);
            } catch (IOException e) {
                AlertUtil.showServerInterruptError();
            }
        });
        if (product == null) {
            return;
        }
        productID.setVisible(true);
        updateWindow.setVisible(true);
        darkRectangle.setVisible(true);
        nameField.setText(product.getEntity().getName());
        categoryField.setText(product.getEntity().getCategory().getValue());
        fabricField.setText(product.getEntity().getFabric().getName());
        priceField.setText(product.getEntity().getPrice().toString());
        amountField.setText(product.getEntity().getAmount().toString());
        ID.setText(product.getEntity().getProductId().toString());
        if (product.getEntity().getIsDeleted()) {
            status.setText("удален");
        } else status.setText("активен");
        File file = new File(product.getEntity().getPhotoPath());
        String url = file.toURI().toString();
        image.setImage(new Image(url));
        setCharacteristicTable(product.getItems());
    }

    public void updateProduct(ActionEvent event) throws IOException {
        if (nameField.getText().isEmpty()) {
            AlertUtil.showWarning("Название товара не может быть пустым.");
            return;
        }
        if (categoryField.getText().isEmpty()) {
            AlertUtil.showWarning("Категория не может быть пустой.");
            return;
        }
        if (fabricField.getText().isEmpty()) {
            AlertUtil.showWarning("Производитель не может быть пустым.");
            return;
        }
        try {
            int amount = Integer.parseInt(amountField.getText());
            if (amount < 0) {
                AlertUtil.showWarning("Количество не может быть отрицательным.");
                return;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Некорректное значение количества.");
            return;
        }
        try {
            double price = Double.parseDouble(priceField.getText());
            if (price < 0) {
                AlertUtil.showWarning("Цена не может быть отрицательной.");
                return;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Некорректное значение цены.");
            return;
        }
        Product entity = new Product();
        List<Characteristic> items = new ArrayList<>();
        Wrapper<Product, Characteristic> product = new Wrapper<>(entity, items);
        product.getEntity().setName(nameField.getText());
        product.getEntity().setCategory(new Category(categoryField.getText()));
        product.getEntity().setFabric(new Fabric(fabricField.getText()));
        product.getEntity().setAmount(Integer.parseInt(amountField.getText()));
        product.getEntity().setPrice(Double.parseDouble(priceField.getText()));
        product.getEntity().setProductId(Integer.parseInt(ID.getText()));
        String url = image.getImage().getUrl();
        File file = new File(URI.create(url));
        String originalPath = file.getAbsolutePath();
        product.getEntity().setPhotoPath(originalPath);
        product.setItems(characteristicTable.getItems());
        product.getEntity().setIsDeleted(status.getText().equals("удален"));
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.UPDATE_PRODUCT);
        requestModel.setRequestMessage(gson.toJson(product));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        if (responseModel.getResponseStatus() != ResponseStatus.OK) {
            AlertUtil.showError(responseModel.getResponseMessage());
            return;
        } else AlertUtil.showInformation(responseModel.getResponseMessage());
        fillTableView();
    }

    public void saveProduct(ActionEvent event) throws IOException {
        if (nameField.getText().isEmpty()) {
            AlertUtil.showWarning("Название товара не может быть пустым.");
            return;
        }
        if (categoryField.getText().isEmpty()) {
            AlertUtil.showWarning("Категория не может быть пустой.");
            return;
        }
        if (fabricField.getText().isEmpty()) {
            AlertUtil.showWarning("Производитель не может быть пустым.");
            return;
        }
        try {
            int amount = Integer.parseInt(amountField.getText());
            if (amount < 0) {
                AlertUtil.showWarning("Количество не может быть отрицательным.");
                return;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Некорректное значение количества.");
            return;
        }
        try {
            double price = Double.parseDouble(priceField.getText());
            if (price < 0) {
                AlertUtil.showWarning("Цена не может быть отрицательной.");
                return;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Некорректное значение цены.");
            return;
        }
        Product entity = new Product();
        List<Characteristic> items = new ArrayList<>();
        Wrapper<Product, Characteristic> product = new Wrapper<>(entity, items);
        product.getEntity().setName(nameField.getText());
        product.getEntity().setCategory(new Category(categoryField.getText()));
        product.getEntity().setFabric(new Fabric(fabricField.getText()));
        product.getEntity().setAmount(Integer.parseInt(amountField.getText()));
        product.getEntity().setPrice(Double.parseDouble(priceField.getText()));
        String url = image.getImage().getUrl();
        File file = new File(URI.create(url));
        String originalPath = file.getAbsolutePath();
        product.getEntity().setPhotoPath(originalPath);
        product.getEntity().setIsDeleted(false);
        product.setItems(characteristicTable.getItems());
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.ADD_PRODUCT);
        requestModel.setRequestMessage(gson.toJson(product));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        if (responseModel.getResponseStatus() != ResponseStatus.OK) {
            AlertUtil.showError(responseModel.getResponseMessage());
            return;
        } else AlertUtil.showInformation(responseModel.getResponseMessage());
        fillTableView();
    }

    public void deleteProduct(Product product) throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.DELETE_PRODUCT);
        requestModel.setRequestMessage(gson.toJson(product));
        try {
            ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
            ClientSocket.getInstance().getOut().flush();
            ClientSocket.getInstance().getIn().readLine();
            fillTableView();
        } catch (IOException e) {
            AlertUtil.showServerInterruptError();
        }
    }

    public void restoreProduct(Product product) throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.RESTORE_PRODUCT);
        requestModel.setRequestMessage(gson.toJson(product));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        if (responseModel.getResponseStatus() != ResponseStatus.OK) {
            AlertUtil.showError(responseModel.getResponseMessage());
            return;
        }
        fillTableView();
    }


    public Wrapper<Product, Characteristic> getProduct(int id) throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_PRODUCT);
        requestModel.setRequestMessage(gson.toJson(id));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        Type type = new TypeToken<Wrapper<Product, Characteristic>>() {}.getType();
        return gson.fromJson(responseModel.getResponseData(), type);
    }

    public void showCreateWindow(ActionEvent event) {
        saveButton.setOnAction(e -> {
            try {
                saveProduct(e);
            } catch (IOException ex) {
                AlertUtil.showServerInterruptError();
            }
        });
        setCharacteristicTable(new ArrayList<>());
        status.setText("активен");
        addPhoto.setText("Выбрать фото");
        ID.setText("");
        productID.setVisible(false);
        darkRectangle.setVisible(true);
        updateWindow.setVisible(true);
    }

    public void closeUpdateWindow(ActionEvent event) {
        nameField.clear();
        categoryField.clear();
        fabricField.clear();
        priceField.clear();
        amountField.clear();
        ID.setText(null);
        image.setImage(null);
        characteristicTable.getItems().clear();
        darkRectangle.setVisible(false);
        updateWindow.setVisible(false);
    }

    public List<Product> getProducts() throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_ALL_PRODUCTS);
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Type productListType = new TypeToken<List<Product>>(){}.getType();
        Response responseModel = gson.fromJson(answer, Response.class);
        return gson.fromJson(responseModel.getResponseData(), productListType);
    }

    public void switchToAccountMenu(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("adminMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void addPhoto(ActionEvent e) {
        FileChooser fc = new FileChooser();
        FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter(
                "Изображения (*.jpg, *.jpeg, *.png)", "*.jpg", "*.jpeg", "*.png"
        );
        fc.getExtensionFilters().add(imageFilter);

        File file = fc.showOpenDialog(stage);

        if (file != null) {
            try {
                String name = file.getName().toLowerCase();
                if (!(name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png"))) {
                    AlertUtil.showError("Неподдерживаемый формат файла.");
                    return;
                }
                File destDir = new File("C:\\photo");
                if (!destDir.exists()) {
                    destDir.mkdirs();
                }

                File destFile = new File(destDir, file.getName());
                Files.copy(file.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                image.setImage(new Image(destFile.toURI().toString()));

            } catch (IOException ex) {
                AlertUtil.showError("Неверный формат файла.");
            }
        }
    }

    public void showPriceHistory() {
        darkRectangle.setVisible(true);
        priceHistoryPane.setVisible(true);
    }

    public List<PriceHistory> getPriceHistory (Product product) throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_PRICE_HISTORY);
        requestModel.setRequestMessage(gson.toJson(product));
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response responseModel = gson.fromJson(answer, Response.class);
        Type type = new TypeToken<List<PriceHistory>>(){}.getType();
        return gson.fromJson(responseModel.getResponseData(), type);
    }

    public void setPriceHistory(Product product) throws IOException {
        priceChart.getData().clear();
        List<PriceHistory> history = getPriceHistory(product);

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
        darkRectangle.setVisible(false);
        priceHistoryPane.setVisible(false);
    }
}
