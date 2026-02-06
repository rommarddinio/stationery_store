package org.example.Services;

import org.example.DTO.Wrapper;
import org.example.DataAccessObjects.OrderDAO;
import org.example.Enums.ResponseStatus;
import org.example.Interfaces.Service;
import org.example.Models.Entities.Cart;
import org.example.Models.Entities.Order;
import org.example.Models.Entities.ProductOrder;
import org.example.Models.Entities.User;
import org.example.Models.TCP.ServiceResponse;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderService implements Service<Order> {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductOrderService productOrderService = new ProductOrderService();
    private final CartService cartService = new CartService();
    private final UserService userService = new UserService();
    private final ProductService productService = new ProductService();

    public Order saveEntity(Order order) {
        return orderDAO.saveOrUpdate(order);
    }

    public List<Order> findAllEntities() {
        return orderDAO.findAll();
    }

    public void deleteEntity(Order entity) {
        orderDAO.delete(entity);
    }

    public ServiceResponse<Order> setOrder(User user) {
        List<Cart> carts = cartService.getProductsByUser(user);
        for (Cart cart: carts) {
            if (!productService.isEnoughProducts(cart.getId().getProduct(), cart.getQuantity())) {
                return new ServiceResponse<>(ResponseStatus.ERROR, "Товара \"" +
                        cart.getId().getProduct().getName() + "\" недостаточно на складе!", null);
            }

            if (cart.getId().getProduct().getIsDeleted()) {
                return new ServiceResponse<>(ResponseStatus.ERROR, "Товар \"" +
                        cart.getId().getProduct().getName() + "\" удалён или временно недоступен! Удалите его из корзины",
                        null);
            }

        }
        double amountOfMoney = 0;
        Order order = new Order();
        order.setOrderDate(LocalDate.now());
        order.setUser(user);
        order = saveEntity(order);
        for (Cart cart: carts) {
            amountOfMoney+=cart.getId().getProduct().getPrice()* cart.getQuantity();
            productOrderService.setProductOrder(order, cart);
        }
        amountOfMoney*=(1 - (double) user.getSale().getPercent() /100);
        userService.increaseAmountOfRansom(user, amountOfMoney);
        order.setAmountOfMoney(amountOfMoney);
        saveEntity(order);
        return new ServiceResponse<>(ResponseStatus.OK, "Заказ успешно оформлен!\nВаша скидка составила " +
                user.getSale().getPercent() + "%, общая сумма = " + String.format("%.2f", amountOfMoney) +
                ".\nКурьер свяжется с вами по телефону.",
                null);
    }

    public ServiceResponse<List<Wrapper<Order, ProductOrder>>> getGroupedOrders(User user) {
        List<ProductOrder> productOrders = productOrderService.findByUser(user);
        if (productOrders == null || productOrders.isEmpty()) {
            return new ServiceResponse<>(ResponseStatus.ERROR, "История заказов пуста", null);
        }
        Map<Order, List<ProductOrder>> ordersGrouped = new LinkedHashMap<>();
        for (ProductOrder po : productOrders) {
            Order order = po.getId().getOrder();
            ordersGrouped.computeIfAbsent(order, k -> new ArrayList<>()).add(po);
        }
        List<Wrapper<Order, ProductOrder>> wrapperList = new ArrayList<>();
        for (Map.Entry<Order, List<ProductOrder>> entry : ordersGrouped.entrySet()) {
            wrapperList.add(new Wrapper<>(entry.getKey(), entry.getValue()));
        }
        return new ServiceResponse<>(ResponseStatus.OK, null, wrapperList);
    }

    public List<Order> findAll() {
        return orderDAO.findAll();
    }
}
