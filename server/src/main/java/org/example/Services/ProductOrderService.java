package org.example.Services;

import org.example.DTO.Pair;
import org.example.DataAccessObjects.ProductOrderDAO;
import org.example.Interfaces.Service;
import org.example.Models.CompositeKeys.ProductOrderId;
import org.example.Models.Entities.*;

import java.util.ArrayList;
import java.util.List;

public class ProductOrderService implements Service<ProductOrder> {

    private final ProductOrderDAO productOrderDAO = new ProductOrderDAO();
    private final ProductService productService = new ProductService();

    public ProductOrder saveEntity(ProductOrder entity) { return productOrderDAO.saveOrUpdate(entity);}

    public void setProductOrder(Order order, Cart cart) {
        ProductOrder productOrder = new ProductOrder(new ProductOrderId(), 0);
        productOrder.getId().setOrder(order);
        productOrder.getId().setProduct(cart.getId().getProduct());
        productOrder.setAmountOfProduct(cart.getQuantity());
        productService.decreaseAmount(cart.getId().getProduct().getProductId(), cart.getQuantity());
        saveEntity(productOrder);
    }

    public List<ProductOrder> findByUser(User user) {
        List<ProductOrder> productOrderList = productOrderDAO.findByUser(user);
        productOrderList.sort((o1, o2) ->
                o2.getId().getOrder().getId().compareTo(o1.getId().getOrder().getId()));
        return productOrderList;
    }

    public List<Pair<Product, Integer>> getTop10() {
        List<Object[]> results = productOrderDAO.findTop10();
        List<Pair<Product, Integer>> topProducts = new ArrayList<>();
        for (Object[] row : results) {
            Product product = (Product) row[0];
            Long sumLong = (Long) row[1];
            Integer totalAmount = sumLong != null ? sumLong.intValue() : 0;
            topProducts.add(new Pair<>(product, totalAmount));
        }
        return topProducts;
    }

    public List<ProductOrder> findAllEntities() {
        return productOrderDAO.findAll();
    }

    public void deleteEntity(ProductOrder entity) {
        productOrderDAO.delete(entity);
    }
}
