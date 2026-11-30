package com.smartlostfound.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.smartlostfound.dao.CategoryDAO;
import com.smartlostfound.model.Category;

public class CategoryService {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<Category> findAll() throws SQLException {
        return categoryDAO.findAll();
    }

    public Optional<Category> findByName(String name) throws SQLException {
        return categoryDAO.findByName(name);
    }
}