package com.serveease.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

import com.serveease.dao.BookingDAO;
import com.serveease.dao.ReviewDAO;
import com.serveease.model.Booking;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/my-bookings")
public class MyBookingsServlet extends HttpServlet {

	private BookingDAO bookingDAO;
	private ReviewDAO reviewDAO;

	@Override
	public void init() {
		bookingDAO = new BookingDAO();
		reviewDAO = new ReviewDAO();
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

		if (!"CUSTOMER".equals(session.getAttribute("role"))) {

			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}

		long customerId = ((Number) session.getAttribute("userId")).longValue();
		String bookingSuccess = (String) session.getAttribute("bookingSuccess");

		if (bookingSuccess != null) {
			request.setAttribute("bookingSuccess", bookingSuccess);
			session.removeAttribute("bookingSuccess");
		}

		request.setAttribute("minimumDateTime",
				LocalDateTime.now().plusMinutes(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));

		try {

			List<Booking> bookings = bookingDAO.getBookingsByCustomerId(customerId);

			request.setAttribute("bookings", bookings);

		} catch (SQLException e) {

			getServletContext().log("Unable to retrieve customer bookings", e);

			request.setAttribute("bookings", Collections.emptyList());

			request.setAttribute("errorMessage", "Unable to retrieve your bookings. Please try again.");
		}

		request.getRequestDispatcher("/WEB-INF/views/my-bookings.jsp").forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		if (session == null || session.getAttribute("userId") == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}

		if (!"CUSTOMER".equals(session.getAttribute("role"))) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}

		request.setCharacterEncoding("UTF-8");

		String action = request.getParameter("action");
		if (action == null || action.isBlank()) {
			action = "cancel";
		}

		String bookingIdParam = request.getParameter("bookingId");
		long customerId = ((Number) session.getAttribute("userId")).longValue();

		try {

			long bookingId = Long.parseLong(bookingIdParam);

			if (bookingId <= 0) {
				throw new NumberFormatException();
			}

			if ("cancel".equals(action)) {
				boolean cancelled = bookingDAO.cancelPendingBooking(bookingId, customerId);
				if (cancelled) {
					session.setAttribute("bookingMessage", "Booking #" + bookingId + " cancelled successfully.");
				} else {
					session.setAttribute("bookingMessage",
							"Unable to cancel booking. Only your pending bookings can be cancelled.");
				}

			} else if ("reschedule".equals(action)) {
				String newScheduledAtParam = request.getParameter("scheduledAt");
				if (newScheduledAtParam == null || newScheduledAtParam.isBlank()) {
					session.setAttribute("bookingMessage", "Unable to reschedule: please pick a new date and time.");
				} else {
					LocalDateTime newTime = LocalDateTime.parse(newScheduledAtParam,
							DateTimeFormatter.ISO_LOCAL_DATE_TIME);
					if (!newTime.isAfter(LocalDateTime.now().plusMinutes(30))) {
						session.setAttribute("bookingMessage",
								"Unable to reschedule: please pick a time at least 30 minutes from now.");
					} else if (bookingDAO.reschedulePendingBooking(bookingId, customerId, newTime)) {
						session.setAttribute("bookingMessage", "Booking #" + bookingId + " rescheduled successfully.");
					} else {
						session.setAttribute("bookingMessage",
								"Unable to reschedule booking. Only pending bookings can be rescheduled.");
					}
				}

			} else if ("review".equals(action)) {
				int rating = Integer.parseInt(request.getParameter("rating"));
				String comment = request.getParameter("comment");
				if (rating < 1 || rating > 5) {
					session.setAttribute("bookingMessage", "Invalid rating: please choose between 1 and 5 stars.");
				} else if (comment != null && comment.trim().length() > 1000) {
					session.setAttribute("bookingMessage", "Unable to save review: comment is too long.");
				} else if (reviewDAO.createReview(bookingId, customerId, rating, comment)) {
					session.setAttribute("bookingMessage", "Thank you! Your review for booking #" + bookingId + " has been saved.");
				} else {
					session.setAttribute("bookingMessage",
							"Unable to submit review. Only completed bookings can be reviewed once.");
				}

			} else {
				session.setAttribute("bookingMessage", "Invalid booking action.");
			}

		} catch (DateTimeParseException e) {
			session.setAttribute("bookingMessage", "Invalid date and time format.");
		} catch (NumberFormatException e) {
			session.setAttribute("bookingMessage", "Invalid booking request.");
		} catch (SQLException e) {
			getServletContext().log("Booking operation error", e);
			if ("45000".equals(e.getSQLState())) {
				session.setAttribute("bookingMessage",
						"Unable to reschedule: the assigned professional is busy at that time.");
			} else {
				session.setAttribute("bookingMessage", "Unable to update booking. Please try again.");
			}
		}

		response.sendRedirect(request.getContextPath() + "/my-bookings");
	}
}
