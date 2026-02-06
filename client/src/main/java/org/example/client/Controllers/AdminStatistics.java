package org.example.client.Controllers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.client.DTO.Pair;
import org.example.client.Enums.RequestType;
import org.example.client.Models.Entities.Order;
import org.example.client.Models.Entities.Product;
import org.example.client.Models.Entities.ProductOrder;
import org.example.client.Models.TCP.Request;
import org.example.client.Models.TCP.Response;
import org.example.client.Serializer.GsonConfig;
import org.example.client.Utility.AlertUtil;
import org.example.client.Utility.ClientSocket;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AdminStatistics {
    private final Gson gson = GsonConfig.getGson();
    private static final Logger logger = LogManager.getLogger(AdminStatistics.class);

    @FXML
    private AnchorPane chart;

    private Stage stage;
    private Scene scene;
    private Parent root;

    public void createHorizontalBarChart(ActionEvent event) {
        logger.info("Начато создание горизонтального столбчатого графика");
        chart.getChildren().clear();
        try {
            List<Pair<Product, Integer>> topProducts = getTopProducts();
            logger.info("Получено топ {} продуктов", topProducts.size());

            NumberAxis xAxis = new NumberAxis();
            xAxis.setLabel("Количество продаж");
            CategoryAxis yAxis = new CategoryAxis();
            yAxis.setLabel("Товар");
            BarChart<Number, String> barChart = new BarChart<>(xAxis, yAxis);
            barChart.setTitle("Топ 10 продаваемых товаров");
            barChart.setCategoryGap(10);
            barChart.setBarGap(5);
            XYChart.Series<Number, String> series = new XYChart.Series<>();
            series.setName("Продажи");

            for (Pair<Product, Integer> pair : topProducts) {
                String productName = pair.getValue1().getName();
                Integer amountSold = pair.getValue2();
                series.getData().add(new XYChart.Data<>(amountSold, productName));
                logger.debug("Добавлен продукт '{}' с количеством продаж {}", productName, amountSold);
            }

            barChart.getData().add(series);
            chart.getChildren().add(barChart);
            logger.info("Горизонтальный столбчатый график успешно создан и добавлен на панель");
        } catch (IOException e) {
            logger.error("Ошибка при создании горизонтального столбчатого графика: {}", e.getMessage());
            AlertUtil.showServerInterruptError();
        }
    }

    public void createWeeklySalesChart(ActionEvent event) {
        logger.info("Начато создание графика сумм покупок по дням (последние 7 дней)");
        chart.getChildren().clear();
        try {
            List<Order> orders = getAllOrders();
            logger.info("Получено {} заказов", orders.size());

            CategoryAxis xAxis = new CategoryAxis();
            xAxis.setLabel("Дата");
            NumberAxis yAxis = new NumberAxis();
            yAxis.setLabel("Сумма заказов (BYN)");
            BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
            barChart.setTitle("Сумма покупок по дням (последние 7 дней)");

            LocalDate today = LocalDate.now();
            LocalDate oneWeekAgo = today.minusDays(6);
            Map<LocalDate, Double> dailySums = new TreeMap<>();

            for (Order order : orders) {
                LocalDate date = order.getOrderDate();
                if (!date.isBefore(oneWeekAgo) && !date.isAfter(today)) {
                    double sum = dailySums.getOrDefault(date, 0.0);
                    dailySums.put(date, sum + order.getAmountOfMoney());
                }
            }

            for (int i = 0; i < 7; i++) {
                LocalDate date = oneWeekAgo.plusDays(i);
                dailySums.putIfAbsent(date, 0.0);
            }

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("BYN за день");

            for (Map.Entry<LocalDate, Double> entry : dailySums.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey().toString(), entry.getValue()));
                logger.debug("Дата: {}, сумма: {}", entry.getKey(), entry.getValue());
            }

            barChart.getData().add(series);

            VBox chartBox = new VBox(barChart);
            chartBox.setSpacing(10);
            chart.getChildren().add(chartBox);

            logger.info("График сумм покупок по дням успешно создан");
        } catch (IOException e) {
            logger.error("Ошибка при создании графика сумм покупок по дням: {}", e.getMessage());
            AlertUtil.showServerInterruptError();
        }
    }

    public void createCategoryPieChart(ActionEvent event) {
        logger.info("Начато создание круговой диаграммы распределения заказов по категориям товаров");
        try {
            List<ProductOrder> productOrders = getAllProductOrders();
            logger.info("Получено {} записей о заказах продуктов", productOrders.size());

            Map<String, Integer> categorySales = new HashMap<>();
            for (ProductOrder po : productOrders) {
                Product product = po.getId().getProduct();
                String categoryName = product.getCategory().getValue();
                int amount = po.getAmountOfProduct();

                categorySales.put(categoryName, categorySales.getOrDefault(categoryName, 0) + amount);
            }

            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
            for (Map.Entry<String, Integer> entry : categorySales.entrySet()) {
                pieChartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
                logger.debug("Категория: {}, количество: {}", entry.getKey(), entry.getValue());
            }

            PieChart pieChart = new PieChart(pieChartData);
            pieChart.setTitle("Распределение заказов по категориям товаров");
            pieChart.setLegendSide(Side.RIGHT);
            pieChart.setLabelsVisible(true);

            chart.getChildren().clear();
            chart.getChildren().add(pieChart);

            logger.info("Круговая диаграмма успешно создана");
        } catch (IOException e) {
            logger.error("Ошибка при создании круговой диаграммы: {}", e.getMessage());
            AlertUtil.showServerInterruptError();
        }
    }

    public List<ProductOrder> getAllProductOrders() throws IOException {
        logger.info("Отправка запроса на получение всех заказов продуктов");
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_ALL_PRODUCT_ORDERS);
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        logger.debug("Ответ от сервера получен.");
        Type productListType = new TypeToken<List<ProductOrder>>(){}.getType();
        Response responseModel = gson.fromJson(answer, Response.class);
        return gson.fromJson(responseModel.getResponseData(), productListType);
    }

    public List<Order> getAllOrders() throws IOException {
        logger.info("Отправка запроса на получение всех заказов");
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_ALL_ORDERS);
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        logger.debug("Ответ от сервера получен.");
        Type productListType = new TypeToken<List<Order>>(){}.getType();
        Response responseModel = gson.fromJson(answer, Response.class);
        return gson.fromJson(responseModel.getResponseData(), productListType);
    }

    public List<Pair<Product, Integer>> getTopProducts() throws IOException {
        logger.info("Отправка запроса на получение топ продуктов");
        Request requestModel = new Request();
        requestModel.setRequestType(RequestType.GET_TOP_PRODUCTS);
        ClientSocket.getInstance().getOut().println(gson.toJson(requestModel));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        logger.debug("Ответ от сервера получен.");
        Type productListType = new TypeToken<List<Pair<Product, Integer>>>(){}.getType();
        Response responseModel = gson.fromJson(answer, Response.class);
        return gson.fromJson(responseModel.getResponseData(), productListType);
    }

    public void switchToAccountMenu(ActionEvent event) throws IOException {
        logger.info("Переключение на меню администратора");
        root = FXMLLoader.load(getClass().getResource("adminMenu.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
        logger.info("Меню администратора успешно загружено");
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
