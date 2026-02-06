package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.CharacteristicType;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class CharacteristicTypeDAO implements DAO<CharacteristicType> {

    public CharacteristicType saveOrUpdate(CharacteristicType obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        CharacteristicType merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(CharacteristicType obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public CharacteristicType findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        CharacteristicType characteristicType = session.get(CharacteristicType.class, id);
        tx1.commit();
        session.close();
        return characteristicType;
    }

    public CharacteristicType findByValue(String value) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        CharacteristicType characteristicType = session.createQuery(
                        "FROM CharacteristicType WHERE value = :value", CharacteristicType.class)
                .setParameter("value", value)
                .uniqueResult();
        tx1.commit();
        session.close();
        return characteristicType;
    }

    public List<CharacteristicType> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<CharacteristicType> characteristicTypes = session.createQuery("from CharacteristicType",
                CharacteristicType.class).getResultList();
        tx1.commit();
        session.close();
        return characteristicTypes;
    }
}
