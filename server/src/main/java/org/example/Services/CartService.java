package org.example.Services;

import org.example.DataAccessObjects.CartDAO;
import org.example.Enums.ResponseStatus;
import org.example.Interfaces.Service;
import org.example.Models.Entities.Cart;
import org.example.Models.Entities.User;
import org.example.Models.TCP.ServiceResponse;

import java.util.List;

public class CartService implements Service<Cart> {
    private final CartDAO cartDAO = new CartDAO();

    public void updateEntities(List<Cart> carts) {
        for (Cart cart: carts) {
            cartDAO.saveOrUpdate(cart);
        }
    }
    public Cart saveEntity(Cart entity) { return cartDAO.saveOrUpdate(entity);}

    public ServiceResponse<Cart> addToCart(Cart cart) {
        List<Cart> carts = getProductsByUser(cart.getId().getUser());
        for (Cart c : carts) {
            if (c.equals(cart)) {
                return new ServiceResponse<>(ResponseStatus.ERROR, "Товар уже есть в корзине!", null);
            }
        }
        saveEntity(cart);
        return new ServiceResponse<>(ResponseStatus.OK, "Товар добавлен в корзину!", null);
    }

    public List<Cart> findAllEntities() { return  cartDAO.findAll(); }

    public void deleteEntity(Cart entity) { cartDAO.delete(entity);}

    public void deleteEntityByUser (User user) {cartDAO.deleteByUser(user);}

    public List<Cart> getProductsByUser(User user) {
        return cartDAO.findProductsByUser(user);
    }
}
