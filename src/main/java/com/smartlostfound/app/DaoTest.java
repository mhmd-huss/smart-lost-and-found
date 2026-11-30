
package com.smartlostfound.app;

import java.time.LocalDateTime;

import com.smartlostfound.dao.UserDAO;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.UserRole;

public class DaoTest {

    public static void main(String[] args) {

        try {

            UserDAO userDAO = new UserDAO();

            User user = new User(
                    0,
                    "Test Student",
                    "test_student",
                    "test_student@example.com",
                    "temporary_test_hash",
                    UserRole.USER,
                    LocalDateTime.now(),
                    true
            );

            // Insert user
            int id = userDAO.insert(user);

            System.out.println("User inserted! ID: " + id);

            // Retrieve user
            var result = userDAO.findById(id);

            if (result.isPresent()) {
                System.out.println(
                        "Retrieved user: " +
                        result.get().getFullName()
                );
            }

            // Check username
            System.out.println(
                    "Username exists: " +
                    userDAO.existsByUsername("test_student")
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
