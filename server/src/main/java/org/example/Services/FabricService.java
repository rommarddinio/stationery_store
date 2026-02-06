package org.example.Services;

import org.example.DataAccessObjects.FabricDAO;
import org.example.Interfaces.Service;
import org.example.Models.Entities.Fabric;

import java.util.List;

public class FabricService  implements Service<Fabric> {

    private final FabricDAO fabricDAO = new FabricDAO();

    public Fabric findOrCreateEntity(Fabric fabric) {
        Fabric existingFabric = fabricDAO.findByValue(fabric.getName());
        if (existingFabric ==null) {
            existingFabric = new Fabric(fabric.getName());
            existingFabric = saveEntity(existingFabric);
        }
        return existingFabric;
    }

    public void deleteEntity(Fabric fabric ) {fabricDAO.delete(fabric);}

    public Fabric saveEntity(Fabric entity) {
        return fabricDAO.saveOrUpdate(entity);
    }

    public List<Fabric> findAllEntities() {
        return fabricDAO.findAll();
    }
}
