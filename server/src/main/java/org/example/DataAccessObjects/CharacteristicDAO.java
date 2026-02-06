package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.Characteristic;
import org.example.Models.CompositeKeys.CharacteristicId;
import org.example.Models.Entities.Product;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class CharacteristicDAO implements DAO<Characteristic> {

    public Characteristic saveOrUpdate(Characteristic obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Characteristic merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public Characteristic findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Characteristic characteristic = session.get(Characteristic.class, id);
        tx1.commit();
        session.close();
        return characteristic;
    }

    public void delete(Characteristic obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public List<Characteristic> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Characteristic> characteristics = session.createQuery("from Characteristic", Characteristic.class).getResultList();
        tx1.commit();
        session.close();
        return characteristics;
    }

    public void deleteByProduct(Product product) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.createMutationQuery(
                        "DELETE FROM Characteristic c WHERE c.id.product = :value"
                )
                .setParameter("value", product)
                .executeUpdate();
        tx1.commit();
        session.close();
    }

    public Characteristic findById(CharacteristicId id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Characteristic characteristic = session.get(Characteristic.class, id);
        tx1.commit();
        session.close();
        return characteristic;
    }

    public List<Characteristic> findByProduct(Product product) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Characteristic> result = session.createQuery(
                        "FROM Characteristic c WHERE c.id.product = :product", Characteristic.class)
                .setParameter("product", product)
                .getResultList();
        tx1.commit();
        session.close();
        return result;
    }
}
