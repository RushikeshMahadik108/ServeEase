package com.serveease.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;

import com.serveease.dao.ProfessionalDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/professional-dashboard")
public class ProfessionalDashboardServlet extends HttpServlet {

	private ProfessionalDAO professionalDAO;

	@Override
	public void init() {
		professionalDAO = new ProfessionalDAO();
	}

	private boolean checkProfessional(HttpServletRequest request, HttpServletResponse response) throws IOException {

		HttpSession session = request.getSession(false);

		if (session == null || session.getAttribute("userId") == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return false;
		}

		if (!"PROFESSIONAL".equals(session.getAttribute("role"))) {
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

		if (!checkProfessional(request, response)) {
			return;
		}

		HttpSession session = request.getSession(false);

		long professionalId = ((Number) session.getAttribute("userId")).longValue();

		try {

			String verificationStatus = professionalDAO.getVerificationStatus(professionalId);

			if (!"VERIFIED".equals(verificationStatus)) {

				request.setAttribute("accountMessage", verificationStatus == null ? "Professional profile not found."
						: "Your professional account is " + verificationStatus + ". Please wait for admin approval.");

				request.setAttribute("isAvailable", false);
				request.setAttribute("bookingRequests", Collections.emptyList());
				request.setAttribute("assignedBookings", Collections.emptyList());
				request.setAttribute("completedBookings", Collections.emptyList());
				request.setAttribute("totalEarnings", BigDecimal.ZERO);

			} else {

				request.setAttribute("isAvailable", professionalDAO.isAvailable(professionalId));

				request.setAttribute("profile", professionalDAO.getProfile(professionalId));

				request.setAttribute("totalEarnings", professionalDAO.getTotalEarnings(professionalId));

				request.setAttribute("bookingRequests", professionalDAO.getBookingRequests(professionalId));

				request.setAttribute("assignedBookings", professionalDAO.getAssignedBookings(professionalId));

				request.setAttribute("completedBookings", professionalDAO.getCompletedBookings(professionalId));
			}

			String message = (String) session.getAttribute("professionalMessage");

			if (message != null) {
				request.setAttribute("successMessage", message);
				session.removeAttribute("professionalMessage");
			}

			request.getRequestDispatcher("/WEB-INF/views/professional-dashboard.jsp").forward(request, response);

		} catch (SQLException e) {

			getServletContext().log("Professional dashboard error", e);

			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load professional dashboard.");
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		if (!checkProfessional(request, response)) {
			return;
		}

		HttpSession session = request.getSession(false);

		long professionalId = ((Number) session.getAttribute("userId")).longValue();

		String action = request.getParameter("action");

		try {

			String verificationStatus = professionalDAO.getVerificationStatus(professionalId);

			if (!"VERIFIED".equals(verificationStatus)) {

				session.setAttribute("professionalMessage", "Your professional account is not verified.");

				response.sendRedirect(request.getContextPath() + "/professional-dashboard");
				return;
			}

			if ("toggleAvailability".equals(action)) {

				String availableParam = request.getParameter("available");

				if (!"true".equals(availableParam) && !"false".equals(availableParam)) {

					session.setAttribute("professionalMessage", "Invalid availability selection.");

				} else {

					boolean available = Boolean.parseBoolean(availableParam);

					boolean updated = professionalDAO.setAvailability(professionalId, available);

					session.setAttribute(
							"professionalMessage", updated
									? (available ? "You are now available for new bookings."
											: "You are now unavailable for new bookings.")
									: "Unable to update availability.");
				}

			} else {

				String bookingIdParam = request.getParameter("bookingId");

				long bookingId = Long.parseLong(bookingIdParam);

				if (bookingId <= 0) {
					throw new NumberFormatException();
				}

				if ("accept".equals(action)) {

					boolean accepted = professionalDAO.acceptBooking(professionalId, bookingId);

					session.setAttribute("professionalMessage",
							accepted ? "Booking #" + bookingId + " accepted successfully."
									: "Unable to accept this booking. It may no longer be pending.");

				} else if ("decline".equals(action)) {

					boolean declined = professionalDAO.declineBooking(professionalId, bookingId);

					session.setAttribute("professionalMessage",
							declined ? "Booking #" + bookingId + " declined successfully."
									: "Unable to decline this booking. It may no longer be pending.");

				} else if ("complete".equals(action)) {

					boolean completed = professionalDAO.completeBooking(professionalId, bookingId);

					session.setAttribute("professionalMessage",
							completed ? "Booking #" + bookingId + " completed successfully."
									: "Unable to complete this booking. It may not be assigned to you.");

				} else {

					session.setAttribute("professionalMessage", "Invalid booking action.");
				}
			}

		} catch (NumberFormatException e) {

			session.setAttribute("professionalMessage", "Invalid booking request.");

		} catch (SQLException e) {

			getServletContext().log("Professional booking operation error", e);

			session.setAttribute("professionalMessage", "Unable to update booking. Please try again.");
		}

		response.sendRedirect(request.getContextPath() + "/professional-dashboard");
	}
}
