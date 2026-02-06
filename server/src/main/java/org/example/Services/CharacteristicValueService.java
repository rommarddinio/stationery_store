package org.example.Services;

import org.example.DataAccessObjects.CharacteristicValueDAO;
import org.example.Interfaces.Service;
import org.example.Models.Entities.CharacteristicValue;

import java.util.List;

public class CharacteristicValueService implements Service<CharacteristicValue> {

    private final CharacteristicValueDAO characteristicValueDAO = new CharacteristicValueDAO();

    public CharacteristicValue findOrCreateEntity(String value) {
        CharacteristicValue existingValue = characteristicValueDAO.findByValue(value);
        if (existingValue == null) {
            existingValue = new CharacteristicValue(value);
            existingValue = saveEntity(existingValue);
        }
        return existingValue;
    }

    public void deleteEntity(CharacteristicValue entity) {
        characteristicValueDAO.delete(entity);
    }

    public CharacteristicValue saveEntity(CharacteristicValue entity) {
        return characteristicValueDAO.saveOrUpdate(entity);
    }

    public List<CharacteristicValue> findAllEntities() {
        return characteristicValueDAO.findAll();
    }
}
