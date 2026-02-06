package org.example.Interfaces;

import java.util.List;

public interface Service<T> {
    T saveEntity(T entity);
    List<T> findAllEntities();
    void deleteEntity(T entity);
}
