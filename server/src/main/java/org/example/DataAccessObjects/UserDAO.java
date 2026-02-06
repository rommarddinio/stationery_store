package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.User;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;

public class UserDAO implements DAO<User> {

    public User saveOrUpdate(User obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        User merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(User obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        try (session) {
            session.remove(obj);
            tx1.commit();
        } catch (ConstraintViolationException e) {
            System.out.println("Исключение");
        }
    }

    public User findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        User user = session.get(User.class, id);
        tx1.commit();
        session.close();
        return user;
    }

    public User findByLogin(String value) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        User user = session.createQuery(
                        "FROM User WHERE login = :value", User.class)
                .setParameter("value", value)
                .uniqueResult();
        tx1.commit();
        session.close();
        return user;
    }

    public User findByMail(String value) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        User user = session.createQuery(
                        "FROM User WHERE mail = :value", User.class)
                .setParameter("value", value)
                .uniqueResult();
        tx1.commit();
        session.close();
        return user;
    }

    public User findByPhone(String value) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        User user = session.createQuery(
                        "FROM User WHERE phone = :value", User.class)
                .setParameter("value", value)
                .uniqueResult();
        tx1.commit();
        session.close();
        return user;
    }

    public List<User> findCustomers() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<User> users = session.createQuery(
                        "FROM User u WHERE u.role.value = :value", User.class)
                .setParameter("value", "Покупатель")
                .list();
        tx1.commit();
        session.close();
        return users;
    }

    public List<User> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<User> users = session.createQuery("from User ORDER BY shopUserId", User.class).getResultList();
        tx1.commit();
        session.close();
        return users;
    }
}
