package com.serveease.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.serveease.dao.ProfessionalDAO;
import com.serveease.dao.ServiceDAO;
import com.serveease.dao.UserDAO;
import com.serveease.model.User;
import com.serveease.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/professional-register")
public class ProfessionalRegisterServlet extends HttpServlet {

	private UserDAO userDAO;
	private ProfessionalDAO professionalDAO;
	private ServiceDAO serviceDAO;

	@Override
	public void init() {
		userDAO = new UserDAO();
		professionalDAO = new ProfessionalDAO();
		serviceDAO = new ServiceDAO();
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);
		if (session != null && session.getAttribute("userId") != null) {
			if ("PROFESSIONAL".equals(session.getAttribute("role"))) {
				response.sendRedirect(request.getContextPath() + "/professional-dashboard");
			} else if ("ADMIN".equals(session.getAttribute("role"))) {
				response.sendRedirect(request.getContextPath() + "/admin-dashboard");
			} else {
				response.sendRedirect(request.getContextPath() + "/");
			}
			return;
		}

		loadServices(request);
		request.getRequestDispatcher("/WEB-INF/views/professional-register.jsp").forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String fullName = trimOrNull(request.getParameter("fullName"));
		String email = trimOrNull(request.getParameter("email"));
		String phone = trimOrNull(request.getParameter("phone"));
		String serviceCity = trimOrNull(request.getParameter("serviceCity"));
		String serviceState = trimOrNull(request.getParameter("serviceState"));
		String experienceParam = trimOrNull(request.getParameter("experienceYears"));
		String bio = trimOrNull(request.getParameter("bio"));
		String password = request.getParameter("password");
		String confirmPassword = request.getParameter("confirmPassword");
		String[] serviceIdParams = request.getParameterValues("serviceIds");

		if (fullName == null || email == null || phone == null || serviceCity == null || serviceState == null
				|| experienceParam == null || password == null || confirmPassword == null) {
			showError(request, response, "Please fill in all required fields.");
			return;
		}

		email = email.toLowerCase();

		if (fullName.length() < 2 || fullName.length() > 100) {
			showError(request, response, "Enter a valid full name.");
			return;
		}

		if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
			showError(request, response, "Enter a valid email address.");
			return;
		}

		if (!phone.matches("[6-9][0-9]{9}")) {
			showError(request, response, "Enter a valid 10-digit mobile number.");
			return;
		}

		if (serviceCity.length() < 2 || serviceCity.length() > 100 || serviceState.length() < 2
				|| serviceState.length() > 100) {
			showError(request, response, "Enter a valid service city and state.");
			return;
		}

		int experienceYears;
		try {
			experienceYears = Integer.parseInt(experienceParam);
			if (experienceYears < 0 || experienceYears > 60) {
				showError(request, response, "Experience years must be between 0 and 60.");
				return;
			}
		} catch (NumberFormatException e) {
			showError(request, response, "Enter a valid number of experience years.");
			return;
		}

		if (bio != null && bio.length() > 1000) {
			showError(request, response, "Bio cannot exceed 1000 characters.");
			return;
		}

		if (password.length() < 8 || password.length() > 72) {
			showError(request, response, "Password must contain between 8 and 72 characters.");
			return;
		}

		if (!password.equals(confirmPassword)) {
			showError(request, response, "Passwords do not match.");
			return;
		}

		List<Integer> serviceIds = new ArrayList<>();
		if (serviceIdParams != null) {
			for (String idStr : serviceIdParams) {
				try {
					int sid = Integer.parseInt(idStr);
					if (sid > 0 && !serviceIds.contains(sid)) {
						serviceIds.add(sid);
					}
				} catch (NumberFormatException ignored) {
				}
			}
		}

		if (serviceIds.isEmpty()) {
			showError(request, response, "Please select at least one service you provide.");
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
			User user = new User(fullName, email, phone, passwordHash, "PROFESSIONAL");

			long userId = professionalDAO.registerProfessional(user, experienceYears, bio, serviceCity, serviceState,
					serviceIds);

			if (userId > 0) {
				HttpSession session = request.getSession();
				session.setAttribute("professionalRegistrationSuccess",
						"Partner application submitted! Please log in. Your account will receive bookings once verified by an admin.");
				response.sendRedirect(request.getContextPath() + "/login");
			} else {
				showError(request, response, "Registration failed. Please try again.");
			}

		} catch (SQLException e) {
			getServletContext().log("Professional registration failed.", e);
			if ("23000".equals(e.getSQLState())) {
				showError(request, response, "Email or phone number is already registered.");
			} else {
				showError(request, response, "Unable to complete registration. Please try again.");
			}
		}
	}

	private void loadServices(HttpServletRequest request) {
		try {
			request.setAttribute("services", serviceDAO.getActiveServices());
		} catch (SQLException e) {
			getServletContext().log("Unable to load services for professional registration", e);
			request.setAttribute("services", Collections.emptyList());
		}
	}

	private void showError(HttpServletRequest request, HttpServletResponse response, String message)
			throws ServletException, IOException {
		request.setAttribute("errorMessage", message);
		loadServices(request);
		request.getRequestDispatcher("/WEB-INF/views/professional-register.jsp").forward(request, response);
	}

	private String trimOrNull(String val) {
		if (val == null) {
			return null;
		}
		String trimmed = val.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
