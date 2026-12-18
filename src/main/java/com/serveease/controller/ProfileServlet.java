package com.serveease.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.serveease.dao.ProfessionalDAO;
import com.serveease.dao.ServiceDAO;
import com.serveease.dao.UserDAO;
import com.serveease.model.ProfessionalProfile;
import com.serveease.model.User;
import com.serveease.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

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

		response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);

		HttpSession session = request.getSession(false);
		if (session == null || session.getAttribute("userId") == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}

		long userId = ((Number) session.getAttribute("userId")).longValue();

		String success = (String) session.getAttribute("profileSuccess");
		if (success != null) {
			request.setAttribute("successMessage", success);
			session.removeAttribute("profileSuccess");
		}
		String error = (String) session.getAttribute("profileError");
		if (error != null) {
			request.setAttribute("errorMessage", error);
			session.removeAttribute("profileError");
		}

		try {
			loadProfileData(request, userId);
			request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
		} catch (SQLException e) {
			getServletContext().log("Unable to load user profile", e);
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load profile.");
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);
		if (session == null || session.getAttribute("userId") == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}

		request.setCharacterEncoding("UTF-8");

		long userId = ((Number) session.getAttribute("userId")).longValue();
		String role = (String) session.getAttribute("role");
		String action = request.getParameter("action");

		try {
			if ("updateProfile".equals(action)) {
				String fullName = trimOrNull(request.getParameter("fullName"));
				String phone = trimOrNull(request.getParameter("phone"));

				if (fullName == null || fullName.length() < 2 || fullName.length() > 100) {
					session.setAttribute("profileError", "Enter a valid full name.");
				} else if (phone == null || !phone.matches("[6-9][0-9]{9}")) {
					session.setAttribute("profileError", "Enter a valid 10-digit mobile number.");
				} else if (userDAO.phoneExistsForOtherUser(phone, userId)) {
					session.setAttribute("profileError", "Phone number is already used by another account.");
				} else if (userDAO.updateProfile(userId, fullName, phone)) {
					session.setAttribute("fullName", fullName);
					session.setAttribute("profileSuccess", "Profile details updated.");
				} else {
					session.setAttribute("profileError", "Unable to update profile.");
				}

			} else if ("changePassword".equals(action)) {
				String currentPassword = request.getParameter("currentPassword");
				String newPassword = request.getParameter("newPassword");
				String confirmPassword = request.getParameter("confirmPassword");

				User user = userDAO.getUserById(userId);

				if (user == null || currentPassword == null || newPassword == null || confirmPassword == null) {
					session.setAttribute("profileError", "All password fields are required.");
				} else if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
					session.setAttribute("profileError", "Current password is incorrect.");
				} else if (newPassword.length() < 8 || newPassword.length() > 72) {
					session.setAttribute("profileError", "New password must be between 8 and 72 characters.");
				} else if (!newPassword.equals(confirmPassword)) {
					session.setAttribute("profileError", "New passwords do not match.");
				} else {
					String newHash = PasswordUtil.hashPassword(newPassword);
					userDAO.updatePassword(userId, newHash);
					session.setAttribute("profileSuccess", "Password changed successfully.");
				}

			} else if ("updateProfessional".equals(action) && "PROFESSIONAL".equals(role)) {
				String serviceCity = trimOrNull(request.getParameter("serviceCity"));
				String serviceState = trimOrNull(request.getParameter("serviceState"));
				String expParam = trimOrNull(request.getParameter("experienceYears"));
				String bio = trimOrNull(request.getParameter("bio"));
				String[] serviceIdParams = request.getParameterValues("serviceIds");

				if (serviceCity == null || serviceState == null || expParam == null) {
					session.setAttribute("profileError", "City, state, and experience are required.");
				} else {
					int exp;
					try {
						exp = Integer.parseInt(expParam);
					} catch (NumberFormatException e) {
						exp = -1;
					}

					List<Integer> serviceIds = new ArrayList<>();
					if (serviceIdParams != null) {
						for (String s : serviceIdParams) {
							try {
								int id = Integer.parseInt(s);
								if (id > 0 && !serviceIds.contains(id)) {
									serviceIds.add(id);
								}
							} catch (NumberFormatException ignored) {
							}
						}
					}

					if (exp < 0 || exp > 60) {
						session.setAttribute("profileError", "Experience years must be between 0 and 60.");
					} else if (bio != null && bio.length() > 1000) {
						session.setAttribute("profileError", "Bio cannot exceed 1000 characters.");
					} else if (serviceIds.isEmpty()) {
						session.setAttribute("profileError", "Select at least one service you offer.");
					} else {
						professionalDAO.updateProfessionalProfile(userId, exp, bio, serviceCity, serviceState,
								serviceIds);
						session.setAttribute("profileSuccess", "Professional profile and services updated.");
					}
				}
			} else {
				session.setAttribute("profileError", "Invalid profile action.");
			}

		} catch (SQLException e) {
			getServletContext().log("Profile update error", e);
			session.setAttribute("profileError", "Unable to save changes. Please try again.");
		}

		response.sendRedirect(request.getContextPath() + "/profile");
	}

	private void loadProfileData(HttpServletRequest request, long userId) throws SQLException {
		User user = userDAO.getUserById(userId);
		request.setAttribute("user", user);

		if (user != null && "PROFESSIONAL".equals(user.getRole())) {
			ProfessionalProfile profile = professionalDAO.getProfile(userId);
			request.setAttribute("proProfile", profile);
			request.setAttribute("allServices", serviceDAO.getActiveServices());
			request.setAttribute("selectedServiceIds", professionalDAO.getServiceIdsForProfessional(userId));
		} else {
			request.setAttribute("selectedServiceIds", Collections.emptyList());
		}
	}

	private String trimOrNull(String val) {
		if (val == null) {
			return null;
		}
		String trimmed = val.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
