package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.Sale;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class SaleDAO implements DAO<Sale> {

    public Sale saveOrUpdate(Sale obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Sale merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(Sale obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public Sale findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Sale sale = session.get(Sale.class, id);
        tx1.commit();
        session.close();
        return sale;
    }

    public Sale findByValue(double summary) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Sale sale = session.createQuery(
                        "FROM Sale WHERE summary = :value", Sale.class)
                .setParameter("value", summary)
                .uniqueResult();
        tx1.commit();
        session.close();
        return sale;
    }

    public List<Sale> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Sale> sales = session.createQuery("from Sale", Sale.class).getResultList();
        tx1.commit();
        session.close();
        return sales;
    }
}
