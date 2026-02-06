package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.Status;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class StatusDAO implements DAO<Status> {

    public Status saveOrUpdate(Status obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Status merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(Status obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public Status findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Status status = session.get(Status.class, id);
        tx1.commit();
        session.close();
        return status;
    }
    public Status findByValue(String value) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Status status = session.createQuery(
                        "FROM Status WHERE value = :value", Status.class)
                .setParameter("value", value)
                .uniqueResult();
        tx1.commit();
        session.close();
        return status;
    }

    public List<Status> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Status> status = session.createQuery("from Status", Status.class).getResultList();
        tx1.commit();
        session.close();
        return status;
    }
}
