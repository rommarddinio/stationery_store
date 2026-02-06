package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.ProductOrder;
import org.example.Models.Entities.User;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class ProductOrderDAO implements DAO<ProductOrder> {

    public ProductOrder saveOrUpdate(ProductOrder obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        ProductOrder merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(ProductOrder obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public ProductOrder findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        ProductOrder productOrder = session.get(ProductOrder.class, id);
        tx1.commit();
        session.close();
        return productOrder;
    }

    public List<ProductOrder> findByUser(User user) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<ProductOrder> productOrders = session.createQuery(
                "FROM ProductOrder p WHERE p.id.order.user = :user", ProductOrder.class)
                .setParameter("user", user)
                .list();
        tx1.commit();
        session.close();
        return productOrders;
    }

    public List<ProductOrder> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<ProductOrder> products = session.createQuery("from ProductOrder", ProductOrder.class).getResultList();
        tx1.commit();
        session.close();
        return products;
    }

    public List<Object[]> findTop10() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Object[]> products = session.createQuery(
                        "SELECT po.id.product, SUM(po.amountOfProduct) " +
                                "FROM ProductOrder po " +
                                "GROUP BY po.id.product " +
                                "ORDER BY SUM(po.amountOfProduct) ASC", Object[].class)
                .setMaxResults(10)
                .list();
        tx1.commit();
        session.close();
        return products;
    }
}
