package com.serveease.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.serveease.dao.UserDAO;
import com.serveease.model.User;
import com.serveease.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private UserDAO userDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("userId") != null) {
            String role = (String) session.getAttribute("role");
            if ("PROFESSIONAL".equals(role)) {
                response.sendRedirect(request.getContextPath() + "/professional-dashboard");
            } else if ("ADMIN".equals(role)) {
                response.sendRedirect(request.getContextPath() + "/admin-dashboard");
            } else {
                response.sendRedirect(request.getContextPath() + "/");
            }
            return;
        }

        if (session != null) {
            String message = (String) session.getAttribute("registrationSuccess");

            if (message != null) {
                request.setAttribute("successMessage", message);
                session.removeAttribute("registrationSuccess");
            }
        }

        request.getRequestDispatcher(
            "/WEB-INF/views/register.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (fullName == null || email == null || phone == null ||
            password == null || confirmPassword == null) {

            showError(request, response, "All fields are required.");
            return;
        }

        fullName = fullName.trim();
        email = email.trim().toLowerCase();
        phone = phone.trim();

        if (fullName.length() < 2 || fullName.length() > 100) {
            showError(request, response, "Enter a valid full name.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            showError(request, response, "Enter a valid email address.");
            return;
        }

        if (!phone.matches("[6-9][0-9]{9}")) {
            showError(request, response, "Enter a valid 10-digit phone number.");
            return;
        }

        if (password.length() < 8 || password.length() > 72) {
            showError(request, response,
                "Password must contain between 8 and 72 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError(request, response, "Passwords do not match.");
            return;
        }

        try {

            if (userDAO.emailExists(email)) {
                showError(request, response, "Email is already registered.");
                return;
            }

            if (userDAO.phoneExists(phone)) {
                showError(request, response, "Phone number is already registered.");
                return;
            }

            String passwordHash = PasswordUtil.hashPassword(password);

            User user = new User(
                fullName,
                email,
                phone,
                passwordHash,
                "CUSTOMER"
            );

            long userId = userDAO.registerCustomer(user);

            if (userId > 0) {

                HttpSession session = request.getSession();

                session.setAttribute(
                    "registrationSuccess",
                    "Registration successful! You can now log in."
                );

                response.sendRedirect(request.getContextPath() + "/register");

            } else {
                showError(request, response, "Registration failed. Please try again.");
            }

        } catch (SQLException e) {

            getServletContext().log("Customer registration failed.", e);

            if ("23000".equals(e.getSQLState())) {
                showError(request, response,
                    "Email or phone number is already registered.");
            } else {
                showError(request, response,
                    "Unable to complete registration. Please try again.");
            }
        }
    }

    private void showError(HttpServletRequest request,
                           HttpServletResponse response,
                           String message)
                           throws ServletException, IOException {

        request.setAttribute("errorMessage", message);

        request.getRequestDispatcher(
            "/WEB-INF/views/register.jsp"
        ).forward(request, response);
    }
}
