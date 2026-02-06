package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.Category;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class CategoryDAO implements DAO<Category> {

    public Category saveOrUpdate(Category obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Category merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(Category obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public Category findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Category category = session.get(Category.class, id);
        tx1.commit();
        session.close();
        return category;
    }

    public Category findByValue(String value) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Category category = session.createQuery(
                        "FROM Category WHERE value = :value", Category.class)
                .setParameter("value", value)
                .uniqueResult();
        tx1.commit();
        session.close();
        return category;
    }

    public List<Category> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Category> categories = session.createQuery("from Category", Category.class).getResultList();
        tx1.commit();
        session.close();
        return categories;
    }
}
