package org.example.Interfaces;

import java.util.List;

public interface DAO<T> {
    T saveOrUpdate(T obj);
    void delete(T obj);
    T findById(int id);
    List<T> findAll();
}
