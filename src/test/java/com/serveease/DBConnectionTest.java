
package com.serveease;

import java.sql.Connection;

import com.serveease.config.DBConnection;

public class DBConnectionTest {

    public static void main(String[] args) {

        try (Connection con = DBConnection.getConnection()) {

            System.out.println("Database connection successful!");
            System.out.println("Database: " + con.getCatalog());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
