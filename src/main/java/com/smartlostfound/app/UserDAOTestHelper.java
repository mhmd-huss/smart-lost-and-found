package com.smartlostfound.app;

import com.smartlostfound.dao.UserDAO;
import com.smartlostfound.model.User;

public class UserDAOTestHelper {

    public User getTestUser() throws Exception {

        UserDAO userDAO = new UserDAO();

        return userDAO.findByUsername("test_student")
                .orElseThrow(() ->
                        new Exception(
                                "Test user not found. Run DaoTest first."
                        )
                );
    }
}