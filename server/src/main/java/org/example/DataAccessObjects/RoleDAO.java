package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.Role;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class RoleDAO implements DAO<Role> {

    public Role saveOrUpdate(Role obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Role merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(Role obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.remove(obj);
        tx1.commit();
        session.close();
    }

    public Role findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Role role = session.get(Role.class, id);
        tx1.commit();
        session.close();
        return role;
    }

    public Role findByValue(String value) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Role role = session.createQuery(
                        "FROM Role WHERE value = :value", Role.class)
                .setParameter("value", value)
                .uniqueResult();
        tx1.commit();
        session.close();
        return role;
    }

    public List<Role> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Role> roles = session.createQuery("from Role", Role.class).getResultList();
        tx1.commit();
        session.close();
        return roles;
    }
}
