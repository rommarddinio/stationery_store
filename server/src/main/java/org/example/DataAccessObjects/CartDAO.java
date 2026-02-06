package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.Cart;
import org.example.Models.Entities.User;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class CartDAO implements DAO<Cart> {

    public Cart saveOrUpdate(Cart obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Cart merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(Cart obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public Cart findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Cart cart = session.get(Cart.class, id);
        tx1.commit();
        session.close();
        return cart;
    }

    public List<Cart> findProductsByUser(User user) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Cart> products = session.createQuery(
                        "FROM Cart c WHERE c.id.user = :value", Cart.class)
                .setParameter("value", user)
                .list();
        tx1.commit();
        session.close();
        return products;
    }

    public List<Cart> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Cart> carts = session.createQuery("from Cart", Cart.class).getResultList();
        tx1.commit();
        session.close();
        return carts;
    }

    public void deleteByUser(User user) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.createQuery("DELETE FROM Cart c WHERE c.id.user = :user ")
                .setParameter("user", user)
                .executeUpdate();
        tx1.commit();
        session.close();
    }
}
