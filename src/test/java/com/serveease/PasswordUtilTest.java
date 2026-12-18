
package com.serveease;

import com.serveease.util.PasswordUtil;

public class PasswordUtilTest {

    public static void main(String[] args) {

        String password = "Test@12345";

        String hashedPassword =
                PasswordUtil.hashPassword(password);

        System.out.println("Generated Hash: " + hashedPassword);

        System.out.println(
            "Correct password: " +
            PasswordUtil.verifyPassword(password, hashedPassword)
        );

        System.out.println(
            "Wrong password: " +
            PasswordUtil.verifyPassword("WrongPassword", hashedPassword)
        );
    }
}
