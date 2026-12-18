package com.serveease.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

import com.serveease.dao.AdminDAO;
import com.serveease.dao.ServiceDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin-dashboard")
public class AdminDashboardServlet extends HttpServlet {

	private AdminDAO adminDAO;
	private ServiceDAO serviceDAO;

	@Override
	public void init() {
		adminDAO = new AdminDAO();
		serviceDAO = new ServiceDAO();
	}

	private boolean checkAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {

		HttpSession session = request.getSession(false);

		if (session == null || session.getAttribute("userId") == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return false;
		}

		if (!"ADMIN".equals(session.getAttribute("role"))) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return false;
		}

		return true;
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);

		if (!checkAdmin(request, response)) {
			return;
		}

		HttpSession session = request.getSession(false);
		String success = (String) session.getAttribute("adminSuccess");
		if (success != null) {
			request.setAttribute("successMessage", success);
			session.removeAttribute("adminSuccess");
		}
		String error = (String) session.getAttribute("adminError");
		if (error != null) {
			request.setAttribute("errorMessage", error);
			session.removeAttribute("adminError");
		}

		String activeTab = request.getParameter("tab");
		if (activeTab == null || activeTab.isBlank()) {
			activeTab = "professionals";
		}
		request.setAttribute("activeTab", activeTab);

		try {
			request.setAttribute("stats", adminDAO.getDashboardStats());
			request.setAttribute("professionals", adminDAO.getAllProfessionals());
			request.setAttribute("categories", serviceDAO.getAllCategories());
			request.setAttribute("services", serviceDAO.getAllServicesForAdmin());
			request.setAttribute("recentBookings", adminDAO.getRecentBookings(30));
			request.setAttribute("enquiries", adminDAO.getProfessionalEnquiries());

			request.getRequestDispatcher("/WEB-INF/views/admin-dashboard.jsp").forward(request, response);
		} catch (SQLException e) {
			getServletContext().log("Admin dashboard error", e);
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load admin dashboard.");
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		if (!checkAdmin(request, response)) {
			return;
		}

		request.setCharacterEncoding("UTF-8");
		HttpSession session = request.getSession(false);
		String action = request.getParameter("action");
		String tab = request.getParameter("tab");
		if (tab == null || tab.isBlank()) {
			tab = "professionals";
		}

		try {
			if ("verifyProfessional".equals(action)) {
				long professionalId = Long.parseLong(request.getParameter("professionalId"));
				String status = request.getParameter("status");
				if (adminDAO.updateProfessionalVerification(professionalId, status)) {
					session.setAttribute("adminSuccess", "Professional verification status updated to " + status + ".");
				} else {
					session.setAttribute("adminError", "Unable to update verification status.");
				}

			} else if ("toggleUserStatus".equals(action)) {
				long userId = Long.parseLong(request.getParameter("userId"));
				String status = request.getParameter("status");
				if (adminDAO.updateUserAccountStatus(userId, status)) {
					session.setAttribute("adminSuccess", "Account status updated to " + status + ".");
				} else {
					session.setAttribute("adminError", "Unable to update account status.");
				}

			} else if ("createCategory".equals(action)) {
				tab = "catalog";
				String name = trimOrNull(request.getParameter("categoryName"));
				String description = trimOrNull(request.getParameter("description"));
				if (name == null || name.length() < 2 || name.length() > 100) {
					session.setAttribute("adminError", "Enter a valid category name (2-100 characters).");
				} else {
					serviceDAO.createCategory(name, description);
					session.setAttribute("adminSuccess", "Category '" + name + "' created.");
				}

			} else if ("toggleCategory".equals(action)) {
				tab = "catalog";
				int categoryId = Integer.parseInt(request.getParameter("categoryId"));
				boolean active = Boolean.parseBoolean(request.getParameter("active"));
				if (serviceDAO.toggleCategoryStatus(categoryId, active)) {
					session.setAttribute("adminSuccess", active ? "Category activated." : "Category deactivated.");
				} else {
					session.setAttribute("adminError", "Unable to update category.");
				}

			} else if ("createService".equals(action)) {
				tab = "catalog";
				int categoryId = Integer.parseInt(request.getParameter("categoryId"));
				String serviceName = trimOrNull(request.getParameter("serviceName"));
				String description = trimOrNull(request.getParameter("description"));
				BigDecimal basePrice = new BigDecimal(request.getParameter("basePrice"));
				int durationMinutes = Integer.parseInt(request.getParameter("durationMinutes"));

				if (serviceName == null || serviceName.length() < 2 || serviceName.length() > 150) {
					session.setAttribute("adminError", "Enter a valid service name.");
				} else if (basePrice.compareTo(BigDecimal.ZERO) < 0 || durationMinutes <= 0) {
					session.setAttribute("adminError", "Price must be non-negative and duration must be positive.");
				} else {
					serviceDAO.createService(categoryId, serviceName, description, basePrice, durationMinutes);
					session.setAttribute("adminSuccess", "Service '" + serviceName + "' added to catalog.");
				}

			} else if ("toggleService".equals(action)) {
				tab = "catalog";
				int serviceId = Integer.parseInt(request.getParameter("serviceId"));
				boolean active = Boolean.parseBoolean(request.getParameter("active"));
				if (serviceDAO.toggleServiceStatus(serviceId, active)) {
					session.setAttribute("adminSuccess", active ? "Service activated." : "Service deactivated.");
				} else {
					session.setAttribute("adminError", "Unable to update service.");
				}

			} else if ("updateEnquiry".equals(action)) {
				tab = "enquiries";
				long enquiryId = Long.parseLong(request.getParameter("enquiryId"));
				String status = request.getParameter("status");
				if (adminDAO.updateEnquiryStatus(enquiryId, status)) {
					session.setAttribute("adminSuccess", "Enquiry status updated.");
				} else {
					session.setAttribute("adminError", "Unable to update enquiry status.");
				}

			} else {
				session.setAttribute("adminError", "Invalid admin action.");
			}

		} catch (NumberFormatException e) {
			session.setAttribute("adminError", "Invalid input values provided.");
		} catch (SQLException e) {
			getServletContext().log("Admin operation error", e);
			if ("23000".equals(e.getSQLState())) {
				session.setAttribute("adminError", "A category or service with this name already exists.");
			} else {
				session.setAttribute("adminError", "Database error while performing admin action.");
			}
		}

		response.sendRedirect(request.getContextPath() + "/admin-dashboard?tab=" + tab);
	}

	private String trimOrNull(String val) {
		if (val == null) {
			return null;
		}
		String trimmed = val.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
