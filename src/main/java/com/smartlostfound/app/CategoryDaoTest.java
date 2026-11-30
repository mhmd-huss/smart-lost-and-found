
package com.smartlostfound.app;

import com.smartlostfound.dao.CategoryDAO;
import com.smartlostfound.model.Category;

public class CategoryDaoTest {

    public static void main(String[] args) {

        try {

            CategoryDAO categoryDAO = new CategoryDAO();

            // Retrieve all categories
            System.out.println("ALL CATEGORIES:");

            for (Category category : categoryDAO.findAll()) {
                System.out.println(
                        category.getId() + " - " + category.getName()
                );
            }

            // Find a category by ID
            var result = categoryDAO.findById(1);

            if (result.isPresent()) {
                System.out.println(
                        "\nCategory with ID 1: " +
                        result.get().getName()
                );
            }

            // Find a category by name
            var electronics =
                    categoryDAO.findByName("Electronics");

            System.out.println(
                    "\nElectronics exists: " +
                    electronics.isPresent()
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
