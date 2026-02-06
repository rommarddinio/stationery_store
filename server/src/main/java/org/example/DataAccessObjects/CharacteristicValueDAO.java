package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.CharacteristicValue;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class CharacteristicValueDAO implements DAO<CharacteristicValue> {

    public CharacteristicValue saveOrUpdate(CharacteristicValue obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        CharacteristicValue merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(CharacteristicValue obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public CharacteristicValue findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        CharacteristicValue characteristicValue = session.get(CharacteristicValue.class, id);
        tx1.commit();
        session.close();
        return characteristicValue;
    }

    public CharacteristicValue findByValue(String value) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        CharacteristicValue characteristicValue = session.createQuery(
                        "FROM CharacteristicValue WHERE value = :value", CharacteristicValue.class)
                .setParameter("value", value)
                .uniqueResult();
        tx1.commit();
        session.close();
        return characteristicValue;
    }

    public List<CharacteristicValue> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<CharacteristicValue> characteristicValues = session.createQuery("from CharacteristicValue",
                CharacteristicValue.class).getResultList();
        tx1.commit();
        session.close();
        return characteristicValues;
    }
}
