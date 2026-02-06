package org.example.Services;

import org.example.DataAccessObjects.CategoryDAO;
import org.example.Interfaces.Service;
import org.example.Models.Entities.Category;

import java.util.List;

public class CategoryService implements Service<Category> {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    public Category findOrCreateEntity(Category category) {
        Category existingCategory = categoryDAO.findByValue(category.getValue());
        if (existingCategory ==null) {
            existingCategory = category;
            existingCategory = saveEntity(existingCategory);
        }
        return existingCategory;
    }

    public Category saveEntity(Category category) { return categoryDAO.saveOrUpdate(category); }

    public void deleteEntity(Category category) {
        categoryDAO.delete(category);
    }

    public List<Category> findAllEntities() {
        return categoryDAO.findAll();
    }
}
