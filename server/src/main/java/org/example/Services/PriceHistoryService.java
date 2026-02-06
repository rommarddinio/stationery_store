package org.example.Services;

import org.example.DataAccessObjects.PriceHistoryDAO;
import org.example.Interfaces.Service;
import org.example.Models.Entities.PriceHistory;
import org.example.Models.Entities.Product;

import java.time.LocalDate;
import java.util.List;

public class PriceHistoryService implements Service<PriceHistory> {

    private final PriceHistoryDAO priceHistoryDAO = new PriceHistoryDAO();

    public PriceHistory saveEntity(PriceHistory entity) { return priceHistoryDAO.saveOrUpdate(entity);}

    @Override
    public List<PriceHistory> findAllEntities() {
        return priceHistoryDAO.findAll();
    }

    @Override
    public void deleteEntity(PriceHistory entity) {
        priceHistoryDAO.delete(entity);
    }

    public List<PriceHistory> findNotesByProduct (Product product) {
        return priceHistoryDAO.findByProduct(product);
    }

    public void createNote(Double oldPrice, Product product) {
        PriceHistory priceHistory = new PriceHistory();
        priceHistory.setProduct(product);
        priceHistory.setOldPrice(oldPrice);
        priceHistory.setNewPrice(product.getPrice());
        priceHistory.setChangeDate(LocalDate.now());
        saveEntity(priceHistory);
    }
}
