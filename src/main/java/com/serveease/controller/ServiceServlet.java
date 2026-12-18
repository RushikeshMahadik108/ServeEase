
package com.serveease.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.serveease.dao.ServiceDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/services")
public class ServiceServlet extends HttpServlet {

	private ServiceDAO serviceDAO;

	@Override
	public void init() {
		serviceDAO = new ServiceDAO();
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

		try {

			request.setAttribute("services", serviceDAO.getActiveServices());

		} catch (SQLException e) {

			getServletContext().log("Unable to retrieve services", e);

			request.setAttribute("errorMessage", "Unable to load services. Please try again later.");
		}

		request.getRequestDispatcher("/WEB-INF/views/services.jsp").forward(request, response);
	}
}
