package com.serveease.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.serveease.config.DBConnection;
import com.serveease.model.Booking;

public class BookingDAO {

	public long createBooking(long customerId, int serviceId, long professionalId, long addressId,
			LocalDateTime scheduledAt, String customerNotes) throws SQLException {

		String addressSql = "SELECT address_label, address_line, landmark, " + "city, state, postal_code "
				+ "FROM customer_addresses " + "WHERE address_id = ? AND customer_id = ?";

		String serviceSql = "SELECT s.base_price, s.duration_minutes " + "FROM services s "
				+ "INNER JOIN service_categories c " + "ON s.category_id = c.category_id " + "WHERE s.service_id = ? "
				+ "AND s.is_active = 1 AND c.is_active = 1";

		String professionalSql = "SELECT pp.user_id " + "FROM professional_profiles pp "
				+ "INNER JOIN users u ON u.user_id = pp.user_id " + "INNER JOIN professional_services ps "
				+ "ON ps.professional_id = pp.user_id " + "AND ps.service_id = ? " + "INNER JOIN customer_addresses ca "
				+ "ON ca.address_id = ? AND ca.customer_id = ? " + "WHERE pp.user_id = ? "
				+ "AND u.role = 'PROFESSIONAL' " + "AND u.account_status = 'ACTIVE' "
				+ "AND pp.verification_status = 'VERIFIED' " + "AND pp.is_available = TRUE " + "FOR UPDATE";

		String overlapSql = "SELECT b.booking_id " + "FROM bookings b " + "INNER JOIN services existing_service "
				+ "ON existing_service.service_id = b.service_id " + "WHERE b.professional_id = ? "
				+ "AND b.status IN ('PENDING', 'ACCEPTED') " + "AND b.scheduled_at < ? "
				+ "AND DATE_ADD(b.scheduled_at, " + "INTERVAL existing_service.duration_minutes MINUTE) > ? "
				+ "LIMIT 1 FOR UPDATE";

		String bookingSql = "INSERT INTO bookings " + "(customer_id, service_id, professional_id, address_id, "
				+ "service_address_snapshot, scheduled_at, " + "customer_notes, price_at_booking) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

		String paymentSql = "INSERT INTO payments " + "(booking_id, amount, payment_method, payment_status) "
				+ "VALUES (?, ?, 'CASH', 'PENDING')";

		try (Connection connection = DBConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {

				String addressSnapshot;

				try (PreparedStatement ps = connection.prepareStatement(addressSql)) {

					ps.setLong(1, addressId);
					ps.setLong(2, customerId);

					try (ResultSet rs = ps.executeQuery()) {

						if (!rs.next()) {
							throw new SQLException("Selected address does not belong to customer.", "45000");
						}

						StringBuilder snapshot = new StringBuilder();

						snapshot.append(rs.getString("address_label")).append(" - ")
								.append(rs.getString("address_line"));

						String landmark = rs.getString("landmark");

						if (landmark != null && !landmark.isBlank()) {
							snapshot.append(", Landmark: ").append(landmark);
						}

						snapshot.append(", ").append(rs.getString("city")).append(", ").append(rs.getString("state"))
								.append(" - ").append(rs.getString("postal_code"));

						addressSnapshot = snapshot.toString();
					}
				}

				BigDecimal price;
				int durationMinutes;

				try (PreparedStatement ps = connection.prepareStatement(serviceSql)) {

					ps.setInt(1, serviceId);

					try (ResultSet rs = ps.executeQuery()) {

						if (!rs.next()) {
							throw new SQLException("Selected service is unavailable.", "45000");
						}

						price = rs.getBigDecimal("base_price");
						durationMinutes = rs.getInt("duration_minutes");
					}
				}

				boolean professionalEligible;

				try (PreparedStatement ps = connection.prepareStatement(professionalSql)) {

					ps.setInt(1, serviceId);
					ps.setLong(2, addressId);
					ps.setLong(3, customerId);
					ps.setLong(4, professionalId);

					try (ResultSet rs = ps.executeQuery()) {
						professionalEligible = rs.next();
					}
				}

				if (!professionalEligible) {
					throw new SQLException("Selected professional is no longer eligible.", "45000");
				}

				LocalDateTime scheduledEnd = scheduledAt.plusMinutes(durationMinutes);

				try (PreparedStatement ps = connection.prepareStatement(overlapSql)) {

					ps.setLong(1, professionalId);
					ps.setTimestamp(2, Timestamp.valueOf(scheduledEnd));
					ps.setTimestamp(3, Timestamp.valueOf(scheduledAt));

					try (ResultSet rs = ps.executeQuery()) {

						if (rs.next()) {
							throw new SQLException(
									"Selected professional already has " + "another booking at this time.", "45000");
						}
					}
				}

				long bookingId;

				try (PreparedStatement ps = connection.prepareStatement(bookingSql, Statement.RETURN_GENERATED_KEYS)) {

					ps.setLong(1, customerId);
					ps.setInt(2, serviceId);
					ps.setLong(3, professionalId);
					ps.setLong(4, addressId);
					ps.setString(5, addressSnapshot);
					ps.setTimestamp(6, Timestamp.valueOf(scheduledAt));

					if (customerNotes == null || customerNotes.isBlank()) {
						ps.setNull(7, Types.VARCHAR);
					} else {
						ps.setString(7, customerNotes);
					}

					ps.setBigDecimal(8, price);

					ps.executeUpdate();

					try (ResultSet keys = ps.getGeneratedKeys()) {

						if (!keys.next()) {
							throw new SQLException("Unable to retrieve booking ID.");
						}

						bookingId = keys.getLong(1);
					}
				}

				try (PreparedStatement ps = connection.prepareStatement(paymentSql)) {

					ps.setLong(1, bookingId);
					ps.setBigDecimal(2, price);
					ps.executeUpdate();
				}

				connection.commit();

				return bookingId;

			} catch (SQLException e) {

				connection.rollback();
				throw e;
			}
		}
	}

	public List<Booking> getBookingsByCustomerId(long customerId) throws SQLException {

		List<Booking> bookings = new ArrayList<>();

		String sql = "SELECT b.booking_id, b.service_id, "
				+ "COALESCE(s.service_name, 'Unavailable service') AS service_name, "
				+ "b.service_address_snapshot, b.scheduled_at, "
				+ "b.price_at_booking, b.status, b.customer_notes, "
				+ "pro.full_name AS professional_name, "
				+ "COALESCE(p.payment_status, 'PENDING') AS payment_status, "
				+ "r.rating AS review_rating, r.comment AS review_comment "
				+ "FROM bookings b "
				+ "LEFT JOIN services s ON b.service_id = s.service_id "
				+ "LEFT JOIN users pro ON b.professional_id = pro.user_id "
				+ "LEFT JOIN payments p ON p.booking_id = b.booking_id "
				+ "LEFT JOIN reviews r ON r.booking_id = b.booking_id "
				+ "WHERE b.customer_id = ? "
				+ "ORDER BY b.scheduled_at DESC, b.booking_id DESC";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, customerId);

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {

					Object ratingObj = rs.getObject("review_rating");
					Integer reviewRating = ratingObj == null ? null : ((Number) ratingObj).intValue();

					Booking booking = new Booking(rs.getLong("booking_id"), rs.getInt("service_id"),
							rs.getString("service_name"), rs.getString("service_address_snapshot"),
							rs.getTimestamp("scheduled_at").toLocalDateTime(), rs.getBigDecimal("price_at_booking"),
							rs.getString("status"), rs.getString("customer_notes"), rs.getString("professional_name"),
							rs.getString("payment_status"), reviewRating, rs.getString("review_comment"));

					bookings.add(booking);
				}
			}
		}

		return bookings;
	}

	public boolean cancelPendingBooking(long bookingId, long customerId) throws SQLException {

		String bookingSql = "UPDATE bookings SET status = 'CANCELLED' " + "WHERE booking_id = ? AND customer_id = ? "
				+ "AND status = 'PENDING'";

		String paymentSql = "UPDATE payments SET payment_status = 'CANCELLED' "
				+ "WHERE booking_id = ? AND payment_status = 'PENDING'";

		try (Connection connection = DBConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {

				int bookingRows;

				try (PreparedStatement ps = connection.prepareStatement(bookingSql)) {

					ps.setLong(1, bookingId);
					ps.setLong(2, customerId);

					bookingRows = ps.executeUpdate();
				}

				if (bookingRows != 1) {
					connection.rollback();
					return false;
				}

				int paymentRows;

				try (PreparedStatement ps = connection.prepareStatement(paymentSql)) {

					ps.setLong(1, bookingId);
					paymentRows = ps.executeUpdate();
				}

				if (paymentRows != 1) {
					throw new SQLException("Unable to update booking payment status.");
				}

				connection.commit();
				return true;

			} catch (SQLException e) {

				connection.rollback();
				throw e;
			}
		}
	}

	public boolean reschedulePendingBooking(long bookingId, long customerId, LocalDateTime newScheduledAt)
			throws SQLException {

		String selectSql = "SELECT b.professional_id, s.duration_minutes "
				+ "FROM bookings b "
				+ "INNER JOIN services s ON s.service_id = b.service_id "
				+ "WHERE b.booking_id = ? AND b.customer_id = ? AND b.status = 'PENDING' FOR UPDATE";

		String overlapSql = "SELECT b.booking_id FROM bookings b "
				+ "INNER JOIN services existing_service ON existing_service.service_id = b.service_id "
				+ "WHERE b.professional_id = ? AND b.booking_id <> ? "
				+ "AND b.status IN ('PENDING', 'ACCEPTED') "
				+ "AND b.scheduled_at < ? "
				+ "AND DATE_ADD(b.scheduled_at, INTERVAL existing_service.duration_minutes MINUTE) > ? "
				+ "LIMIT 1 FOR UPDATE";

		String updateSql = "UPDATE bookings SET scheduled_at = ? WHERE booking_id = ? AND customer_id = ? AND status = 'PENDING'";

		try (Connection connection = DBConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {

				Long professionalId = null;
				int durationMinutes;

				try (PreparedStatement ps = connection.prepareStatement(selectSql)) {
					ps.setLong(1, bookingId);
					ps.setLong(2, customerId);
					try (ResultSet rs = ps.executeQuery()) {
						if (!rs.next()) {
							connection.rollback();
							return false;
						}
						Object proObj = rs.getObject("professional_id");
						if (proObj != null) {
							professionalId = ((Number) proObj).longValue();
						}
						durationMinutes = rs.getInt("duration_minutes");
					}
				}

				if (professionalId != null) {
					LocalDateTime newEnd = newScheduledAt.plusMinutes(durationMinutes);
					try (PreparedStatement ps = connection.prepareStatement(overlapSql)) {
						ps.setLong(1, professionalId);
						ps.setLong(2, bookingId);
						ps.setTimestamp(3, Timestamp.valueOf(newEnd));
						ps.setTimestamp(4, Timestamp.valueOf(newScheduledAt));
						try (ResultSet rs = ps.executeQuery()) {
							if (rs.next()) {
								throw new SQLException("Professional has another booking at the selected time.",
										"45000");
							}
						}
					}
				}

				int rows;
				try (PreparedStatement ps = connection.prepareStatement(updateSql)) {
					ps.setTimestamp(1, Timestamp.valueOf(newScheduledAt));
					ps.setLong(2, bookingId);
					ps.setLong(3, customerId);
					rows = ps.executeUpdate();
				}

				connection.commit();
				return rows == 1;

			} catch (SQLException e) {
				connection.rollback();
				throw e;
			}
		}
	}
}
