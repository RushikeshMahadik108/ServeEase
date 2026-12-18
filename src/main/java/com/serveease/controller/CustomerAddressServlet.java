package com.serveease.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.serveease.dao.CustomerAddressDAO;
import com.serveease.model.CustomerAddress;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/addresses")
public class CustomerAddressServlet extends HttpServlet {

	private CustomerAddressDAO addressDAO;

	@Override
	public void init() {
		addressDAO = new CustomerAddressDAO();
	}

	private boolean checkCustomer(HttpServletRequest request, HttpServletResponse response) throws IOException {

		HttpSession session = request.getSession(false);

		if (session == null || session.getAttribute("userId") == null) {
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

		HttpSession session = request.getSession(false);
		long customerId = ((Number) session.getAttribute("userId")).longValue();

		try {
			List<CustomerAddress> addresses = addressDAO.getAddressesByCustomerId(customerId);
			request.setAttribute("addresses", addresses);

			String editIdParam = request.getParameter("edit");
			if (editIdParam != null && !editIdParam.isBlank()) {
				try {
					long editId = Long.parseLong(editIdParam);
					CustomerAddress editAddress = addressDAO.getAddressById(editId, customerId);
					if (editAddress != null) {
						request.setAttribute("editAddress", editAddress);
					}
				} catch (NumberFormatException ignored) {
				}
			}

			String successMessage = (String) session.getAttribute("addressSuccess");
			if (successMessage != null) {
				request.setAttribute("successMessage", successMessage);
				session.removeAttribute("addressSuccess");
			}

			String errorMessage = (String) session.getAttribute("addressError");
			if (errorMessage != null) {
				request.setAttribute("errorMessage", errorMessage);
				session.removeAttribute("addressError");
			}

			request.getRequestDispatcher("/WEB-INF/views/addresses.jsp").forward(request, response);

		} catch (SQLException e) {
			getServletContext().log("Address retrieval error", e);
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to retrieve addresses.");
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

		if ("setDefault".equals(action)) {
			handleSetDefault(request, response, session, customerId);
			return;
		}

		if ("delete".equals(action)) {
			handleDelete(request, response, session, customerId);
			return;
		}

		String addressLabel = request.getParameter("addressLabel");
		String addressLine = request.getParameter("addressLine");
		String landmark = request.getParameter("landmark");
		String city = request.getParameter("city");
		String state = request.getParameter("state");
		String postalCode = request.getParameter("postalCode");

		if (addressLabel == null || addressLine == null || city == null || state == null || postalCode == null) {
			showError(request, response, customerId, "Please fill in all required fields.");
			return;
		}

		addressLabel = addressLabel.trim();
		addressLine = addressLine.trim();
		landmark = landmark == null ? "" : landmark.trim();
		city = city.trim();
		state = state.trim();
		postalCode = postalCode.trim();

		if (addressLabel.isEmpty() || addressLine.isEmpty() || city.isEmpty() || state.isEmpty()
				|| !postalCode.matches("[0-9]{6}")) {
			showError(request, response, customerId, "Please enter valid address details and a 6-digit PIN code.");
			return;
		}

		if (addressLabel.length() > 50 || addressLine.length() > 255 || landmark.length() > 150 || city.length() > 100
				|| state.length() > 100) {
			showError(request, response, customerId, "One or more address fields exceed the allowed length.");
			return;
		}

		if ("update".equals(action)) {
			try {
				long addressId = Long.parseLong(request.getParameter("addressId"));
				CustomerAddress updated = new CustomerAddress(addressId, customerId, addressLabel, addressLine,
						landmark.isEmpty() ? null : landmark, city, state, postalCode, false);
				if (addressDAO.updateAddress(updated)) {
					session.setAttribute("addressSuccess", "Address updated successfully.");
				} else {
					session.setAttribute("addressError", "Unable to update address.");
				}
				response.sendRedirect(request.getContextPath() + "/addresses");
			} catch (NumberFormatException e) {
				session.setAttribute("addressError", "Invalid address ID.");
				response.sendRedirect(request.getContextPath() + "/addresses");
			} catch (SQLException e) {
				getServletContext().log("Address update error", e);
				showError(request, response, customerId, "Unable to update address. Please try again.");
			}
			return;
		}

		CustomerAddress address = new CustomerAddress(customerId, addressLabel, addressLine,
				landmark.isEmpty() ? null : landmark, city, state, postalCode);

		try {
			addressDAO.addAddress(address);
			session.setAttribute("addressSuccess", "Address added successfully.");
			response.sendRedirect(request.getContextPath() + "/addresses");
		} catch (SQLException e) {
			getServletContext().log("Address insertion error", e);
			showError(request, response, customerId, "Unable to save address. Please try again.");
		}
	}

	private void handleSetDefault(HttpServletRequest request, HttpServletResponse response, HttpSession session,
			long customerId) throws IOException {
		try {
			long addressId = Long.parseLong(request.getParameter("addressId"));
			if (addressDAO.setDefaultAddress(addressId, customerId)) {
				session.setAttribute("addressSuccess", "Default address updated.");
			} else {
				session.setAttribute("addressError", "Unable to update default address.");
			}
		} catch (NumberFormatException | SQLException e) {
			getServletContext().log("Set default address error", e);
			session.setAttribute("addressError", "Unable to update default address.");
		}
		response.sendRedirect(request.getContextPath() + "/addresses");
	}

	private void handleDelete(HttpServletRequest request, HttpServletResponse response, HttpSession session,
			long customerId) throws IOException {
		try {
			long addressId = Long.parseLong(request.getParameter("addressId"));
			if (addressDAO.isAddressUsedInBookings(addressId, customerId)) {
				session.setAttribute("addressError",
						"This address is linked to an existing booking and cannot be deleted.");
			} else if (addressDAO.deleteAddress(addressId, customerId)) {
				session.setAttribute("addressSuccess", "Address deleted successfully.");
			} else {
				session.setAttribute("addressError", "Unable to delete address.");
			}
		} catch (NumberFormatException | SQLException e) {
			getServletContext().log("Delete address error", e);
			session.setAttribute("addressError", "Unable to delete address.");
		}
		response.sendRedirect(request.getContextPath() + "/addresses");
	}

	private void showError(HttpServletRequest request, HttpServletResponse response, long customerId, String message)
			throws ServletException, IOException {

		request.setAttribute("errorMessage", message);

		try {
			request.setAttribute("addresses", addressDAO.getAddressesByCustomerId(customerId));
			request.getRequestDispatcher("/WEB-INF/views/addresses.jsp").forward(request, response);
		} catch (SQLException e) {
			getServletContext().log("Address retrieval error", e);
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		}
	}
}
