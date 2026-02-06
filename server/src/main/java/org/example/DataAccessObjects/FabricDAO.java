package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.Fabric;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class FabricDAO implements DAO<Fabric> {
    public Fabric saveOrUpdate(Fabric obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Fabric merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(Fabric obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public Fabric findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Fabric fabric = session.get(Fabric.class, id);
        tx1.commit();
        session.close();
        return fabric;
    }

    public Fabric findByValue(String value) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Fabric fabric = session.createQuery(
                        "FROM Fabric WHERE name = :value", Fabric.class)
                .setParameter("value", value)
                .uniqueResult();
        tx1.commit();
        session.close();
        return fabric;
    }

    public List<Fabric> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Fabric> fabrics = session.createQuery("from Fabric", Fabric.class).getResultList();
        tx1.commit();
        session.close();
        return fabrics;
    }
}
