package org.example.Services;

import org.example.DataAccessObjects.ProductDAO;
import org.example.Interfaces.Service;
import org.example.Models.Entities.Category;
import org.example.Models.Entities.Characteristic;
import org.example.Models.Entities.Product;
import org.example.Enums.ResponseStatus;
import org.example.Models.TCP.ServiceResponse;
import org.example.DTO.Wrapper;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ProductService implements Service<Product> {
    private final CategoryService categoryService = new CategoryService();
    private final FabricService fabricService = new FabricService();
    private final CharacteristicService characteristicService = new CharacteristicService();
    private final PriceHistoryService priceHistoryService = new PriceHistoryService();
    private final ProductDAO productDAO = new ProductDAO();

    public ServiceResponse<Wrapper<Product,Characteristic>> saveOrUpdateProduct(Wrapper<Product, Characteristic> product) {
        product.getEntity().setCategory(categoryService.findOrCreateEntity(product.getEntity().getCategory()));
        product.getEntity().setFabric(fabricService.findOrCreateEntity(product.getEntity().getFabric()));
        Product savedProduct = saveEntity(product.getEntity());
        List<Characteristic> characteristics = product.getItems();
        for (Characteristic characteristic: characteristics) {
            characteristic.getId().setProduct(savedProduct);
            characteristicService.findOrCreateEntity(characteristic);
        }
        return new ServiceResponse<>(ResponseStatus.OK,"Продукт успешно сохранён!", null);
    }

    public ServiceResponse<Product> findById(int id) {
        Product product = productDAO.findById(id);
        if (!product.getIsDeleted()) {
            return new ServiceResponse<>(ResponseStatus.OK, null, product);
        }
        else return new ServiceResponse<>(ResponseStatus.ERROR, "Товар удалён или временно недоступен!", product);
    }

    public ServiceResponse<Wrapper<Product,Characteristic>> saveProduct(Wrapper<Product, Characteristic> product) {
        return saveOrUpdateProduct(product);
    }

    public void deleteEntity(Product product) {
        productDAO.delete(product);
    }

    public ServiceResponse<Product> restoreEntity(Product product) {
        if(product.getAmount()==0) {
            return new ServiceResponse<>(ResponseStatus.ERROR,
                    "Товара нет на складе! Нужно пополнить запасы!", null);
        }
        productDAO.restoreEntity(product);
        return new ServiceResponse<>(ResponseStatus.OK,
                null, null);
    }

    public ServiceResponse<Wrapper<Product,Characteristic>> updateProduct(Wrapper<Product, Characteristic> product) {
        Product oldProduct = findById(product.getEntity().getProductId()).getData();
        if (!Objects.equals(oldProduct.getPrice(), product.getEntity().getPrice())) {
            priceHistoryService.createNote(oldProduct.getPrice(), product.getEntity());
        }
        for (Characteristic characteristic: product.getItems()) {
            characteristicService.deleteEntity(characteristic);
        }
        return saveOrUpdateProduct(product);
    }

    public void decreaseAmount(int id, int quantity) {
        Product product = productDAO.findById(id);
        int amount = product.getAmount();
        amount-=quantity;
        product.setAmount(amount);
        if (product.getAmount() == 0) {
            product.setIsDeleted(true);
        }
        productDAO.saveOrUpdate(product);
    }

    public boolean isEnoughProducts(Product product, int quantity) {
        return findById(product.getProductId()).getData().getAmount() >= quantity;
    }

    public List<Product> filterProducts(Map<String, Object> filters) {
        return productDAO.filterProducts(filters);
    }

    public List<Product> findTop4ByCategory() {return productDAO.findTop4ByCategoriesCombined();}

    public List<Product> find10ByCategory(Category category) {return productDAO.findTop10ByCategory(category.getValue());}

    public List<Product> findActiveProducts() { return productDAO.findActiveProducts(); }

    public Product saveEntity(Product entity) {
        return productDAO.saveOrUpdate(entity);
    }

    public List<Product> findAllEntities () {return productDAO.findAll();}
}
