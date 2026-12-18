package com.serveease.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;

import com.serveease.dao.ReviewDAO;
import com.serveease.dao.ServiceDAO;
import com.serveease.model.Service;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/service-details")
public class ServiceDetailsServlet extends HttpServlet {

	private ServiceDAO serviceDAO;
	private ReviewDAO reviewDAO;

	@Override
	public void init() {
		serviceDAO = new ServiceDAO();
		reviewDAO = new ReviewDAO();
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);
		if (session != null) {
			String role = (String) session.getAttribute("role");
			if ("PROFESSIONAL".equals(role)) {
				response.sendRedirect(request.getContextPath() + "/professional-dashboard");
				return;
			}
			if ("ADMIN".equals(role)) {
				response.sendRedirect(request.getContextPath() + "/admin-dashboard");
				return;
			}
		}

		String id = request.getParameter("id");

		if (id == null || id.trim().isEmpty()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Service ID is required.");
			return;
		}

		try {

			int serviceId = Integer.parseInt(id);

			if (serviceId <= 0) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid service ID.");
				return;
			}

			Service service = serviceDAO.getActiveServiceById(serviceId);

			if (service == null) {
				response.sendError(HttpServletResponse.SC_NOT_FOUND, "Service not found or unavailable.");
				return;
			}

			request.setAttribute("service", service);
			try {
				request.setAttribute("reviews", reviewDAO.getReviewsByServiceId(serviceId, 8));
			} catch (SQLException e) {
				request.setAttribute("reviews", Collections.emptyList());
			}

			request.getRequestDispatcher("/WEB-INF/views/service-details.jsp").forward(request, response);

		} catch (NumberFormatException e) {

			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid service ID.");

		} catch (SQLException e) {

			getServletContext().log("Unable to retrieve service details", e);

			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load service details.");
		}
	}
}
