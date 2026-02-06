package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.PriceHistory;
import org.example.Models.Entities.Product;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class PriceHistoryDAO implements DAO<PriceHistory> {

    public PriceHistory saveOrUpdate(PriceHistory obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        PriceHistory merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(PriceHistory obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public PriceHistory findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        PriceHistory priceHistory = session.get(PriceHistory.class, id);
        tx1.commit();
        session.close();
        return priceHistory;
    }

    public List<PriceHistory> findByProduct(Product product) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<PriceHistory> priceHistories = session.createQuery(
                        "FROM PriceHistory WHERE product = :product", PriceHistory.class)
                .setParameter("product", product)
                .list();
        tx1.commit();
        session.close();
        return priceHistories;
    }

    public List<PriceHistory> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<PriceHistory> categories = session.createQuery("from PriceHistory", PriceHistory.class).getResultList();
        tx1.commit();
        session.close();
        return categories;
    }
}
