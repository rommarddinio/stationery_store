package org.example.Services;


import org.example.DataAccessObjects.RoleDAO;
import org.example.Interfaces.Service;
import org.example.Models.Entities.Role;

import java.util.List;

public class RoleService implements Service<Role> {
    private final RoleDAO roleDAO = new RoleDAO();

    public Role setCustomer() {
        return roleDAO.findByValue("Покупатель");
    }

    public Role findRoleByValue(String value) { return roleDAO.findByValue(value); }

    public Role setAdmin() {
        return roleDAO.findByValue("Администратор");
    }

    public Role saveEntity(Role entity) {
        return roleDAO.saveOrUpdate(entity);
    }

    public List<Role> findAllEntities() {
        return roleDAO.findAll();
    }

    public void deleteEntity(Role entity) {
        roleDAO.delete(entity);
    }
}
