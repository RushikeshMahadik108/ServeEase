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

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

	private UserDAO userDAO;

	@Override
	public void init() {
		userDAO = new UserDAO();
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		if (session != null && session.getAttribute("userId") != null) {
			redirectByRole(request, response, (String) session.getAttribute("role"), null);
			return;
		}

		if (session != null) {
			String registrationMessage = (String) session.getAttribute("professionalRegistrationSuccess");
			if (registrationMessage != null) {
				request.setAttribute("successMessage", registrationMessage);
				session.removeAttribute("professionalRegistrationSuccess");
			}
		}

		request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String email = request.getParameter("email");
		String password = request.getParameter("password");

		if (email == null || password == null || email.trim().isEmpty() || password.isEmpty()) {

			showError(request, response, "Please enter email and password.");
			return;
		}

		email = email.trim().toLowerCase();

		try {
			User user = userDAO.getUserByEmail(email);

			if (user == null || !PasswordUtil.verifyPassword(password, user.getPasswordHash())) {

				showError(request, response, "Invalid email or password.");
				return;
			}

			if (!"ACTIVE".equals(user.getAccountStatus())) {
				showError(request, response, "Your account is currently inactive. Please contact support.");
				return;
			}

			HttpSession session = request.getSession();
			String redirectAfterLogin = (String) session.getAttribute("redirectAfterLogin");
			session.removeAttribute("redirectAfterLogin");
			request.changeSessionId();

			session.setAttribute("userId", user.getUserId());
			session.setAttribute("fullName", user.getFullName());
			session.setAttribute("role", user.getRole());

			redirectByRole(request, response, user.getRole(), redirectAfterLogin);

		} catch (SQLException e) {

			getServletContext().log("Login database error", e);

			showError(request, response, "Unable to process login. Please try again later.");
		}
	}

	private void redirectByRole(HttpServletRequest request, HttpServletResponse response, String role,
			String redirectAfterLogin) throws IOException {
		String ctx = request.getContextPath();
		if ("PROFESSIONAL".equals(role)) {
			response.sendRedirect(ctx + "/professional-dashboard");
		} else if ("ADMIN".equals(role)) {
			response.sendRedirect(ctx + "/admin-dashboard");
		} else if (redirectAfterLogin != null && redirectAfterLogin.startsWith("/")
				&& !redirectAfterLogin.startsWith("//")) {
			response.sendRedirect(ctx + redirectAfterLogin);
		} else {
			response.sendRedirect(ctx + "/");
		}
	}

	private void showError(HttpServletRequest request, HttpServletResponse response, String message)
			throws ServletException, IOException {

		request.setAttribute("errorMessage", message);

		request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
	}
}
