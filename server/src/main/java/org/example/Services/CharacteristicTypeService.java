package org.example.Services;

import org.example.DataAccessObjects.CharacteristicTypeDAO;
import org.example.Interfaces.Service;
import org.example.Models.Entities.CharacteristicType;

import java.util.List;

public class CharacteristicTypeService implements Service<CharacteristicType> {
    private final CharacteristicTypeDAO characteristicTypeDAO = new CharacteristicTypeDAO();
    public CharacteristicType findOrCreateEntity(String value) {
        CharacteristicType existingType = characteristicTypeDAO.findByValue(value);
        if (existingType == null) {
            existingType = new CharacteristicType(value);
            existingType = saveEntity(existingType);
        }
        return existingType;
    }

    public void deleteEntity(CharacteristicType entity) {
        characteristicTypeDAO.delete(entity);
    }

    public CharacteristicType saveEntity(CharacteristicType entity) {
        return characteristicTypeDAO.saveOrUpdate(entity);
    }

    public List<CharacteristicType> findAllEntities() {
        return characteristicTypeDAO.findAll();
    }
}
