package com.serveease.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

import com.serveease.dao.BookingDAO;
import com.serveease.dao.CustomerAddressDAO;
import com.serveease.dao.ProfessionalDAO;
import com.serveease.dao.ServiceDAO;
import com.serveease.model.CustomerAddress;
import com.serveease.model.ProfessionalOption;
import com.serveease.model.Service;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/book-service")
public class BookingServlet extends HttpServlet {

	private BookingDAO bookingDAO;
	private ServiceDAO serviceDAO;
	private CustomerAddressDAO addressDAO;
	private ProfessionalDAO professionalDAO;

	@Override
	public void init() {

		bookingDAO = new BookingDAO();
		serviceDAO = new ServiceDAO();
		addressDAO = new CustomerAddressDAO();
		professionalDAO = new ProfessionalDAO();
	}

	private boolean checkCustomer(HttpServletRequest request, HttpServletResponse response) throws IOException {

		HttpSession session = request.getSession(false);

		if (session == null || session.getAttribute("userId") == null) {
			String query = request.getQueryString();
			String target = request.getServletPath() + (query != null ? "?" + query : "");
			request.getSession(true).setAttribute("redirectAfterLogin", target);
			response.sendRedirect(request.getContextPath() + "/login");
			return false;
		}

		if (!"CUSTOMER".equals(session.getAttribute("role"))) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return false;
		}

		return true;
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		if (!checkCustomer(request, response)) {
			return;
		}

		String serviceIdParam = request.getParameter("serviceId");
		if (serviceIdParam == null || serviceIdParam.isBlank()) {
			response.sendRedirect(request.getContextPath() + "/services");
			return;
		}

		try {

			int serviceId = Integer.parseInt(serviceIdParam);

			if (serviceId <= 0) {
				response.sendRedirect(request.getContextPath() + "/services");
				return;
			}

			showBookingForm(request, response, serviceId, null, null, null, false, null, null);

		} catch (NumberFormatException e) {

			response.sendRedirect(request.getContextPath() + "/services");
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		if (!checkCustomer(request, response)) {
			return;
		}

		request.setCharacterEncoding("UTF-8");

		HttpSession session = request.getSession(false);

		long customerId = ((Number) session.getAttribute("userId")).longValue();

		String action = request.getParameter("action");

		String serviceIdParam = request.getParameter("serviceId");
		String addressIdParam = request.getParameter("addressId");
		String scheduledAtParam = request.getParameter("scheduledAt");
		String customerNotes = request.getParameter("customerNotes");

		customerNotes = customerNotes == null ? "" : customerNotes.trim();

		int serviceId;
		long addressId;
		LocalDateTime scheduledAt;

		try {

			serviceId = Integer.parseInt(serviceIdParam);
			addressId = Long.parseLong(addressIdParam);

			if (serviceId <= 0 || addressId <= 0) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST);
				return;
			}

		} catch (NumberFormatException e) {

			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid service or address.");
			return;
		}

		try {

			if (scheduledAtParam == null || scheduledAtParam.isBlank()) {

				showBookingForm(request, response, serviceId, addressId, null, customerNotes, false, null,
						"Please select a booking date and time.");
				return;
			}

			scheduledAt = LocalDateTime.parse(scheduledAtParam, DateTimeFormatter.ISO_LOCAL_DATE_TIME);

		} catch (DateTimeParseException e) {

			showBookingForm(request, response, serviceId, addressId, null, customerNotes, false, null,
					"Please select a valid date and time.");
			return;
		}

		if (!scheduledAt.isAfter(LocalDateTime.now().plusMinutes(30))) {

			showBookingForm(request, response, serviceId, addressId, scheduledAt, customerNotes, false, null,
					"Please choose a time at least 30 minutes from now.");
			return;
		}

		if (customerNotes.length() > 2000) {

			showBookingForm(request, response, serviceId, addressId, scheduledAt, customerNotes, false, null,
					"Additional notes cannot exceed 2000 characters.");
			return;
		}

		if ("findProfessionals".equals(action)) {

			showBookingForm(request, response, serviceId, addressId, scheduledAt, customerNotes, true, null, null);

			return;
		}

		if ("confirmBooking".equals(action)) {

			String professionalIdParam = request.getParameter("professionalId");

			long professionalId;

			try {

				professionalId = Long.parseLong(professionalIdParam);

				if (professionalId <= 0) {
					throw new NumberFormatException();
				}

			} catch (NumberFormatException e) {

				showBookingForm(request, response, serviceId, addressId, scheduledAt, customerNotes, true, null,
						"Please select a professional before confirming.");
				return;
			}

			try {

				long bookingId = bookingDAO.createBooking(customerId, serviceId, professionalId, addressId, scheduledAt,
						customerNotes.isEmpty() ? null : customerNotes);

				session.setAttribute("bookingSuccess",
						"Your booking has been placed successfully! Booking ID: #" + bookingId);

				response.sendRedirect(request.getContextPath() + "/my-bookings");

			} catch (SQLException e) {

				getServletContext().log("Booking creation error", e);

				String message;

				if ("45000".equals(e.getSQLState())) {

					message = "The selected professional is no longer available for this time or location. Please select another professional.";

				} else {

					message = "Unable to confirm your booking. Please try again.";
				}

				showBookingForm(request, response, serviceId, addressId, scheduledAt, customerNotes, true,
						professionalId, message);
			}

			return;
		}

		response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid booking action.");
	}

	private void showBookingForm(HttpServletRequest request, HttpServletResponse response, int serviceId,
			Long selectedAddressId, LocalDateTime scheduledAt, String customerNotes, boolean searchProfessionals,
			Long selectedProfessionalId, String errorMessage) throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		long customerId = ((Number) session.getAttribute("userId")).longValue();

		try {

			Service service = serviceDAO.getActiveServiceById(serviceId);

			if (service == null) {
				response.sendError(HttpServletResponse.SC_NOT_FOUND, "Service is unavailable.");
				return;
			}

			List<CustomerAddress> addresses = addressDAO.getAddressesByCustomerId(customerId);

			if (selectedAddressId == null && !addresses.isEmpty()) {
				for (CustomerAddress addr : addresses) {
					if (addr.isDefaultAddress()) {
						selectedAddressId = addr.getAddressId();
						break;
					}
				}
				if (selectedAddressId == null) {
					selectedAddressId = addresses.get(0).getAddressId();
				}
			}

			LocalDateTime defaultTime = scheduledAt;
			if (defaultTime == null) {
				LocalDateTime candidate = LocalDateTime.now().plusHours(2).withSecond(0).withNano(0);
				int minute = candidate.getMinute();
				int rem = minute % 30;
				defaultTime = rem == 0 ? candidate : candidate.plusMinutes(30 - rem);
			}

			List<ProfessionalOption> professionals = Collections.emptyList();

			if (searchProfessionals && selectedAddressId != null && scheduledAt != null) {

				professionals = professionalDAO.getEligibleProfessionals(serviceId, customerId, selectedAddressId,
						scheduledAt, service.getDurationMinutes());
			}

			request.setAttribute("service", service);
			request.setAttribute("addresses", addresses);

			request.setAttribute("selectedAddressId", selectedAddressId);

			request.setAttribute("scheduledAt",
					defaultTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));

			request.setAttribute("customerNotes", customerNotes);

			request.setAttribute("professionalsSearched", searchProfessionals);

			request.setAttribute("availableProfessionals", professionals);

			request.setAttribute("selectedProfessionalId", selectedProfessionalId);

			request.setAttribute("errorMessage", errorMessage);

			request.setAttribute("minimumDateTime",
					LocalDateTime.now().plusMinutes(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));

			request.getRequestDispatcher("/WEB-INF/views/booking.jsp").forward(request, response);

		} catch (SQLException e) {

			getServletContext().log("Unable to load booking form", e);

			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load booking information.");
		}
	}
}
