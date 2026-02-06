package org.example.client.Controllers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.client.Enums.RequestType;
import org.example.client.Models.Entities.Sale;
import org.example.client.Models.TCP.Request;
import org.example.client.Models.TCP.Response;
import org.example.client.Serializer.GsonConfig;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

public class DiscountMenu {
    private final Gson gson = GsonConfig.getGson();
    @FXML
    private TableView<Sale> sales;
    @FXML
    private TableColumn<Sale, Integer> percent;
    @FXML
    private TableColumn<Sale, Double> amountOfRansom;
    @FXML
    private Label saleText;
    @FXML
    private Label amountOfRansomText;
    private Stage stage;
    private Scene scene;
    private Parent root;

    public boolean fillTableView() {
        try {
            List<Sale> saleList = getSales();
            ObservableList<Sale> observableSales = FXCollections.observableArrayList(saleList);
            setTableView();
            sales.setItems(observableSales);
            StringBuilder sb1 = new StringBuilder();
            StringBuilder sb2 = new StringBuilder();
            sb1.append(saleText.getText()).append(ClientSocket.getUser().getSale().getPercent()).append("%");
            sb2.append(amountOfRansomText.getText()).append(ClientSocket.getUser().getAmountOfRansom()).append(" BYN");
            saleText.setText(sb1.toString());
            amountOfRansomText.setText(sb2.toString());
            return true;
        } catch (IOException e) {
            AlertUtil.showError("Ошибка сервера. Попробуйте позже");
            return false;
        }
    }

    public void setTableView() {
        sales.setPlaceholder(new Label("Скидок нет :("));

        percent.setCellValueFactory(new PropertyValueFactory<>("percent"));
        amountOfRansom.setCellValueFactory(new PropertyValueFactory<>("summary"));
        percent.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-font-size: 18px; -fx-alignment: CENTER; -fx-font-weight:bold;");
                }
            }
        });

        amountOfRansom.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-font-size: 18px; -fx-alignment: CENTER; -fx-font-weight:bold;");
                }
            }
        });
    }

    public List<Sale> getSales () throws IOException {
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_SALES);
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Type productListType = new TypeToken<List<Sale>>(){}.getType();
        Response responseModel = gson.fromJson(answer, Response.class);
        return gson.fromJson(responseModel.getResponseData(), productListType);
    }

    public void switchToAccountMenu(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("accountMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
