package org.example.DataAccessObjects;

import org.example.Interfaces.DAO;
import org.example.Models.Entities.Product;
import org.example.Utils.HibernateSessionConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.*;

public class ProductDAO implements DAO<Product> {

    public Product saveOrUpdate(Product obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Product merged = session.merge(obj);
        tx1.commit();
        session.close();
        return merged;
    }

    public void delete(Product obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.createQuery("UPDATE Product p SET p.isDeleted = true WHERE p.productId = :productId")
                .setParameter("productId", obj.getProductId())
                .executeUpdate();
        tx1.commit();
        session.close();
    }

    public void restoreEntity(Product obj) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        session.createQuery("UPDATE Product p SET p.isDeleted = false WHERE p.productId = :productId")
                .setParameter("productId", obj.getProductId())
                .executeUpdate();
        tx1.commit();
        session.close();
    }

    public Product findById(int id) {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        Product product = session.get(Product.class, id);
        tx1.commit();
        session.close();
        return product;
    }

    public List<Product> findTop4ByCategoriesCombined() {
        List<String> categories = Arrays.asList(
                "Школа",
                "Офис",
                "Письменные принадлежности",
                "Бумажная продукция"
        );
        List<Product> result = new ArrayList<>();
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        for (String category : categories) {
            List<Product> products = session.createQuery(
                            "FROM Product WHERE category.value = :cat AND isDeleted = false", Product.class)
                    .setParameter("cat", category)
                    .setMaxResults(4)
                    .getResultList();
            result.addAll(products);
        }
        tx1.commit();
        session.close();
        return result;
    }

    public List<Product> findTop10ByCategory(String category) {
        List<Product> result = new ArrayList<>();
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        result = session.createQuery(
                        "FROM Product WHERE category.value = :cat AND isDeleted = false", Product.class)
                .setParameter("cat", category)
                .setMaxResults(10)
                .getResultList();
        tx1.commit();
        session.close();
        return result;
    }

    public List<Product> findAll() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx1 = session.beginTransaction();
        List<Product> products = session.createQuery("From Product ORDER BY productId", Product.class).
                getResultList();
        tx1.commit();
        session.close();
        return products;
    }

    public List<Product> findActiveProducts() {
        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        List<Product> products = session.createQuery("FROM Product WHERE isDeleted = false ORDER BY productId",
                Product.class).list();
        tx.commit();
        session.close();
        return products;
    }

    public List<Product> filterProducts(Map<String, Object> filters) {
        String hql = "FROM Product p WHERE 1=1";
        Map<String, Object> params = new HashMap<>();

        if (filters.containsKey("category")) {
            hql += " AND p.category.value = :category";
            params.put("category", filters.get("category"));
        }
        if (filters.containsKey("fabric")) {
            hql += " AND p.fabric.name = :fabric";
            params.put("fabric", filters.get("fabric"));
        }
        if (filters.containsKey("minPrice")) {
            hql += " AND p.price >= :minPrice";
            params.put("minPrice", filters.get("minPrice"));
        }
        if (filters.containsKey("maxPrice")) {
            hql += " AND p.price <= :maxPrice";
            params.put("maxPrice", filters.get("maxPrice"));
        }
        if (filters.containsKey("search")) {
            hql += " AND LOWER(p.name) LIKE :search";
            params.put("search", "%" + filters.get("search").toString().toLowerCase() + "%");
        }
        hql+= " AND p.isDeleted = false";

        String sortOrder = (String) filters.getOrDefault("sortOrder", null);
        if ("asc".equalsIgnoreCase(sortOrder)) {
            hql += " ORDER BY p.name ASC";
        } else if ("desc".equalsIgnoreCase(sortOrder)) {
            hql += " ORDER BY p.name DESC";
        }

        Session session = HibernateSessionConfig.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        Query<Product> query = session.createQuery(hql, Product.class);
        params.forEach(query::setParameter);
        List<Product> result = query.list();
        tx.commit();
        session.close();
        return result;
    }
}

