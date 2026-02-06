package org.example.Services;


import org.example.DataAccessObjects.SaleDAO;
import org.example.Interfaces.Service;
import org.example.Models.Entities.Sale;
import org.example.Models.Entities.User;

import java.util.List;

public class SaleService implements Service<Sale> {

    private final SaleDAO saleDAO = new SaleDAO();

    public List<Sale> findAllEntities() {
        return saleDAO.findAll();
    }

    public void deleteEntity(Sale entity) {
        saleDAO.delete(entity);
    }

    public Sale saveEntity(Sale entity) {
        return saleDAO.saveOrUpdate(entity);
    }

    public void setDefaultSale(User user) {
        user.setSale(saleDAO.findByValue(0.00));
    }

    public Sale checkAndSetSale(Double amountOfRansom) {
        List<Sale> sales = findAllEntities();
        Sale setSale = new Sale();
        for (Sale sale : sales) {
            if (amountOfRansom >= sale.getSummary()) {
                setSale = sale;
            }
        }
        return setSale;
    }
}
