package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.Order;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class OrderDAO implements DAO<Order> {

    public Order saveOrUpdate(Order obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Order merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(Order obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public Order findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Order order = session.get(Order.class, id);
        tx1.commit();
        session.close();
        return order;
    }

    public Order findByValue(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Order order = session.createQuery(
                        "FROM Order WHERE shopuserid = :value", Order.class)
                .setParameter("value", id)
                .uniqueResult();
        tx1.commit();
        session.close();
        return order;
    }

    public List<Order> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Order> orders = session.createQuery("from Order", Order.class).getResultList();
        tx1.commit();
        session.close();
        return orders;
    }
}
