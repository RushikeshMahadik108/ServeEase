package com.serveease.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;

import com.serveease.dao.ServiceDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Landing page of ServeEase, served at the application root ("/").
 * The same page is shown to visitors and to logged-in customers
 * (the navigation bar switches to the profile menu when a session exists).
 */
@WebServlet("")
public class HomeServlet extends HttpServlet {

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

		response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);

		try {

			request.setAttribute("services", serviceDAO.getActiveServices());

		} catch (SQLException e) {

			getServletContext().log("Unable to retrieve services for home page", e);

			request.setAttribute("services", Collections.emptyList());
			request.setAttribute("errorMessage", "Unable to load services. Please try again later.");
		}

		if (session != null) {

			String bookingSuccess = (String) session.getAttribute("bookingSuccess");

			if (bookingSuccess != null) {
				request.setAttribute("bookingSuccess", bookingSuccess);
				session.removeAttribute("bookingSuccess");
			}
		}

		request.getRequestDispatcher("/index.jsp").forward(request, response);
	}
}
