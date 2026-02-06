package org.example.Services;

import org.example.DataAccessObjects.StatusDAO;
import org.example.Interfaces.Service;
import org.example.Models.Entities.Status;

import java.util.List;

public class StatusService implements Service<Status> {
    private final StatusDAO statusDAO = new StatusDAO();

    public Status findByValue(String value) {return statusDAO.findByValue(value);}

    public Status saveEntity(Status entity) {
        return statusDAO.saveOrUpdate(entity);
    }

    public List<Status> findAllEntities() { return statusDAO.findAll(); }

    public void deleteEntity(Status entity) {
        statusDAO.delete(entity);
    }
}
