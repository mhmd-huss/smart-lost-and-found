
package com.smartlostfound.app;

import java.sql.Connection;

import com.smartlostfound.database.DatabaseConnection;

public class DatabaseTest {

    public static void main(String[] args) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            System.out.println("Database connected successfully!");
            System.out.println("Database: " +
                    connection.getCatalog());

        } catch (Exception e) {

            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}
