
package com.serveease;

import com.serveease.dao.UserDAO;
import com.serveease.model.User;

public class UserDAOTest {

    public static void main(String[] args) {

        UserDAO dao = new UserDAO();

        try {

            User user = dao.getUserByEmail("rahul@gmail.com");

            if (user != null) {

                System.out.println("User found!");
                System.out.println("ID: " + user.getUserId());
                System.out.println("Name: " + user.getFullName());
                System.out.println("Email: " + user.getEmail());
                System.out.println("Role: " + user.getRole());

            } else {
                System.out.println("User not found.");
            }

            System.out.println(
                "Email exists: " + dao.emailExists("rahul@gmail.com")
            );

            System.out.println(
                "Phone exists: " + dao.phoneExists("9000000002")
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
