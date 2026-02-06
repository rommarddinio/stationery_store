package org.example.Services;

import org.example.DataAccessObjects.CharacteristicDAO;
import org.example.Interfaces.Service;
import org.example.Models.CompositeKeys.CharacteristicId;
import org.example.Models.Entities.Characteristic;
import org.example.Models.Entities.CharacteristicType;
import org.example.Models.Entities.CharacteristicValue;
import org.example.Models.Entities.Product;

import java.util.List;

public class CharacteristicService implements Service<Characteristic> {

    private final CharacteristicTypeService characteristicTypeService = new CharacteristicTypeService();
    private final CharacteristicValueService characteristicValueService = new CharacteristicValueService();
    private final CharacteristicDAO characteristicDAO = new CharacteristicDAO();

    public void findOrCreateEntity(Characteristic characteristic) {
        CharacteristicType existingType = characteristicTypeService.findOrCreateEntity(
                characteristic.getId().getType().getValue());
        CharacteristicValue existingValue = characteristicValueService.findOrCreateEntity(
                characteristic.getId().getValue().getValue());
        Product product = characteristic.getId().getProduct();
        CharacteristicId id = new CharacteristicId(existingType, existingValue, product);
        Characteristic existingCharacteristic = characteristicDAO.findById(id);
        if (existingCharacteristic !=null) {
            return;
        }
        characteristic.setId(id);
        saveEntity(characteristic);
    }

    public Characteristic saveEntity(Characteristic entity) {
        return characteristicDAO.saveOrUpdate(entity);
    }

    public List<Characteristic> findAllEntities() {
        return characteristicDAO.findAll();
    }

    public void deleteEntity(Characteristic characteristic) {
        characteristicDAO.deleteByProduct(characteristic.getId().getProduct());
    }

    public List<Characteristic> findByProductEntities(Product product) {
        return characteristicDAO.findByProduct(product);
    }
}

