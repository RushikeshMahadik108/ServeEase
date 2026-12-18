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
import com.serveease.model.ProfessionalBooking;
import com.serveease.model.ProfessionalOption;
import com.serveease.model.ProfessionalProfile;
import com.serveease.model.User;

public class ProfessionalDAO {

	public long registerProfessional(User user, int experienceYears, String bio, String serviceCity,
			String serviceState, List<Integer> serviceIds) throws SQLException {

		String userSql = "INSERT INTO users (full_name, email, phone, password_hash, role) "
				+ "VALUES (?, ?, ?, ?, 'PROFESSIONAL')";

		String profileSql = "INSERT INTO professional_profiles "
				+ "(user_id, experience_years, bio, verification_status, service_city, service_state, is_available) "
				+ "VALUES (?, ?, ?, 'PENDING', ?, ?, TRUE)";

		String serviceSql = "INSERT INTO professional_services (professional_id, service_id) VALUES (?, ?)";

		try (Connection connection = DBConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {

				long userId;

				try (PreparedStatement ps = connection.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
					ps.setString(1, user.getFullName());
					ps.setString(2, user.getEmail());
					ps.setString(3, user.getPhone());
					ps.setString(4, user.getPasswordHash());
					ps.executeUpdate();

					try (ResultSet keys = ps.getGeneratedKeys()) {
						if (!keys.next()) {
							throw new SQLException("Unable to generate professional user ID.");
						}
						userId = keys.getLong(1);
					}
				}

				try (PreparedStatement ps = connection.prepareStatement(profileSql)) {
					ps.setLong(1, userId);
					ps.setInt(2, experienceYears);
					if (bio == null || bio.isBlank()) {
						ps.setNull(3, Types.VARCHAR);
					} else {
						ps.setString(3, bio.trim());
					}
					ps.setString(4, serviceCity);
					ps.setString(5, serviceState);
					ps.executeUpdate();
				}

				if (serviceIds != null && !serviceIds.isEmpty()) {
					try (PreparedStatement ps = connection.prepareStatement(serviceSql)) {
						for (Integer serviceId : serviceIds) {
							ps.setLong(1, userId);
							ps.setInt(2, serviceId);
							ps.addBatch();
						}
						ps.executeBatch();
					}
				}

				connection.commit();
				return userId;

			} catch (SQLException e) {
				connection.rollback();
				throw e;
			}
		}
	}

	public ProfessionalProfile getProfile(long professionalId) throws SQLException {

		String sql = "SELECT u.user_id, u.full_name, u.email, u.phone, u.account_status, "
				+ "pp.experience_years, pp.bio, pp.verification_status, pp.service_city, pp.service_state, pp.is_available, "
				+ "COALESCE((SELECT ROUND(AVG(r.rating), 1) FROM reviews r WHERE r.professional_id = pp.user_id), 0) AS avg_rating, "
				+ "(SELECT COUNT(*) FROM reviews r WHERE r.professional_id = pp.user_id) AS review_count, "
				+ "(SELECT COUNT(*) FROM bookings b WHERE b.professional_id = pp.user_id AND b.status = 'COMPLETED') AS completed_jobs "
				+ "FROM professional_profiles pp "
				+ "INNER JOIN users u ON u.user_id = pp.user_id "
				+ "WHERE pp.user_id = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, professionalId);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new ProfessionalProfile(rs.getLong("user_id"), rs.getString("full_name"),
							rs.getString("email"), rs.getString("phone"), rs.getString("account_status"),
							rs.getInt("experience_years"), rs.getString("bio"), rs.getString("verification_status"),
							rs.getString("service_city"), rs.getString("service_state"), rs.getBoolean("is_available"),
							null, rs.getDouble("avg_rating"), rs.getInt("review_count"), rs.getInt("completed_jobs"));
				}
			}
		}

		return null;
	}

	public List<Integer> getServiceIdsForProfessional(long professionalId) throws SQLException {

		List<Integer> serviceIds = new ArrayList<>();
		String sql = "SELECT service_id FROM professional_services WHERE professional_id = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, professionalId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					serviceIds.add(rs.getInt("service_id"));
				}
			}
		}

		return serviceIds;
	}

	public void updateProfessionalProfile(long professionalId, int experienceYears, String bio, String serviceCity,
			String serviceState, List<Integer> serviceIds) throws SQLException {

		String updateProfileSql = "UPDATE professional_profiles "
				+ "SET experience_years = ?, bio = ?, service_city = ?, service_state = ? "
				+ "WHERE user_id = ?";

		String existingServicesSql = "SELECT service_id FROM professional_services WHERE professional_id = ?";
		String deleteServiceSql = "DELETE FROM professional_services WHERE professional_id = ? AND service_id = ?";
		String insertServiceSql = "INSERT IGNORE INTO professional_services (professional_id, service_id) VALUES (?, ?)";

		try (Connection connection = DBConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {

				try (PreparedStatement ps = connection.prepareStatement(updateProfileSql)) {
					ps.setInt(1, experienceYears);
					if (bio == null || bio.isBlank()) {
						ps.setNull(2, Types.VARCHAR);
					} else {
						ps.setString(2, bio.trim());
					}
					ps.setString(3, serviceCity);
					ps.setString(4, serviceState);
					ps.setLong(5, professionalId);
					ps.executeUpdate();
				}

				if (serviceIds != null) {
					List<Integer> current = new ArrayList<>();
					try (PreparedStatement ps = connection.prepareStatement(existingServicesSql)) {
						ps.setLong(1, professionalId);
						try (ResultSet rs = ps.executeQuery()) {
							while (rs.next()) {
								current.add(rs.getInt("service_id"));
							}
						}
					}

					// Only remove services not referenced by bookings to preserve FK integrity
					for (Integer existingId : current) {
						if (!serviceIds.contains(existingId)) {
							try (PreparedStatement ps = connection.prepareStatement(deleteServiceSql)) {
								ps.setLong(1, professionalId);
								ps.setInt(2, existingId);
								try {
									ps.executeUpdate();
								} catch (SQLException fkEx) {
									// Keep mapping if historical bookings reference this (professional_id, service_id)
									if (!"23000".equals(fkEx.getSQLState())) {
										throw fkEx;
									}
								}
							}
						}
					}

					try (PreparedStatement ps = connection.prepareStatement(insertServiceSql)) {
						for (Integer sid : serviceIds) {
							ps.setLong(1, professionalId);
							ps.setInt(2, sid);
							ps.addBatch();
						}
						ps.executeBatch();
					}
				}

				connection.commit();

			} catch (SQLException e) {
				connection.rollback();
				throw e;
			}
		}
	}

	public BigDecimal getTotalEarnings(long professionalId) throws SQLException {

		String sql = "SELECT COALESCE(SUM(price_at_booking), 0) AS total "
				+ "FROM bookings WHERE professional_id = ? AND status = 'COMPLETED'";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, professionalId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getBigDecimal("total");
				}
			}
		}

		return BigDecimal.ZERO;
	}

	public String getVerificationStatus(long professionalId) throws SQLException {

		String sql = "SELECT verification_status FROM professional_profiles WHERE user_id = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, professionalId);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getString("verification_status");
				}
			}
		}

		return null;
	}

	public boolean isAvailable(long professionalId) throws SQLException {

		String sql = "SELECT is_available FROM professional_profiles WHERE user_id = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, professionalId);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() && rs.getBoolean("is_available");
			}
		}
	}

	public boolean setAvailability(long professionalId, boolean available) throws SQLException {

		String sql = "UPDATE professional_profiles SET is_available = ? "
				+ "WHERE user_id = ? AND verification_status = 'VERIFIED'";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setBoolean(1, available);
			ps.setLong(2, professionalId);

			return ps.executeUpdate() == 1;
		}
	}

	public List<ProfessionalOption> getEligibleProfessionals(int serviceId, long customerId, long addressId,
			LocalDateTime scheduledAt, int durationMinutes) throws SQLException {

		List<ProfessionalOption> professionals = new ArrayList<>();

		LocalDateTime scheduledEnd = scheduledAt.plusMinutes(durationMinutes);

		String sql = "SELECT u.user_id, u.full_name, pp.experience_years, pp.bio, "
				+ "pp.service_city, pp.service_state, "
				+ "(LOWER(TRIM(pp.service_city)) = LOWER(TRIM(ca.city))) AS city_match, "
				+ "(SELECT COUNT(*) FROM bookings workload "
				+ "WHERE workload.professional_id = pp.user_id "
				+ "AND workload.status IN ('PENDING', 'ACCEPTED') "
				+ "AND workload.scheduled_at >= CURRENT_TIMESTAMP) AS active_job_count, "
				+ "COALESCE((SELECT ROUND(AVG(r.rating), 1) FROM reviews r WHERE r.professional_id = pp.user_id), 0) AS avg_rating, "
				+ "(SELECT COUNT(*) FROM reviews r WHERE r.professional_id = pp.user_id) AS review_count, "
				+ "(SELECT COUNT(*) FROM bookings cb WHERE cb.professional_id = pp.user_id AND cb.status = 'COMPLETED') AS completed_jobs "
				+ "FROM professional_profiles pp "
				+ "INNER JOIN users u ON u.user_id = pp.user_id "
				+ "INNER JOIN professional_services ps ON ps.professional_id = pp.user_id AND ps.service_id = ? "
				+ "INNER JOIN services s ON s.service_id = ps.service_id "
				+ "INNER JOIN service_categories sc ON sc.category_id = s.category_id "
				+ "INNER JOIN customer_addresses ca ON ca.address_id = ? AND ca.customer_id = ? "
				+ "WHERE u.role = 'PROFESSIONAL' "
				+ "AND u.account_status = 'ACTIVE' "
				+ "AND pp.verification_status = 'VERIFIED' "
				+ "AND pp.is_available = TRUE "
				+ "AND s.is_active = 1 "
				+ "AND sc.is_active = 1 "
				+ "AND NOT EXISTS ("
				+ "SELECT 1 FROM bookings b "
				+ "INNER JOIN services existing_service ON existing_service.service_id = b.service_id "
				+ "WHERE b.professional_id = pp.user_id "
				+ "AND b.status IN ('PENDING', 'ACCEPTED') "
				+ "AND b.scheduled_at < ? "
				+ "AND DATE_ADD(b.scheduled_at, INTERVAL existing_service.duration_minutes MINUTE) > ? "
				+ ") "
				+ "ORDER BY city_match DESC, active_job_count ASC, avg_rating DESC, pp.experience_years DESC, u.full_name ASC "
				+ "LIMIT 6";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setInt(1, serviceId);
			ps.setLong(2, addressId);
			ps.setLong(3, customerId);
			ps.setTimestamp(4, Timestamp.valueOf(scheduledEnd));
			ps.setTimestamp(5, Timestamp.valueOf(scheduledAt));

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {

					professionals.add(new ProfessionalOption(rs.getLong("user_id"), rs.getString("full_name"),
							rs.getInt("experience_years"), rs.getString("bio"), rs.getString("service_city"),
							rs.getString("service_state"), rs.getDouble("avg_rating"), rs.getInt("review_count"),
							rs.getInt("completed_jobs"), rs.getBoolean("city_match")));
				}
			}
		}

		return professionals;
	}

	public List<ProfessionalBooking> getBookingRequests(long professionalId) throws SQLException {
		return getBookingsByStatus(professionalId, "PENDING");
	}

	public List<ProfessionalBooking> getAssignedBookings(long professionalId) throws SQLException {
		return getBookingsByStatus(professionalId, "ACCEPTED");
	}

	public List<ProfessionalBooking> getCompletedBookings(long professionalId) throws SQLException {
		return getBookingsByStatus(professionalId, "COMPLETED");
	}

	private List<ProfessionalBooking> getBookingsByStatus(long professionalId, String status) throws SQLException {

		List<ProfessionalBooking> bookings = new ArrayList<>();

		String orderBy = "COMPLETED".equals(status) ? "ORDER BY b.scheduled_at DESC" : "ORDER BY b.scheduled_at ASC";

		String sql = "SELECT b.booking_id, u.full_name AS customer_name, u.phone AS customer_phone, "
				+ "s.service_name, b.service_address_snapshot, b.scheduled_at, b.price_at_booking, "
				+ "b.customer_notes, b.status "
				+ "FROM bookings b "
				+ "INNER JOIN users u ON u.user_id = b.customer_id "
				+ "INNER JOIN services s ON s.service_id = b.service_id "
				+ "WHERE b.professional_id = ? AND b.status = ? " + orderBy;

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, professionalId);
			ps.setString(2, status);

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {

					bookings.add(new ProfessionalBooking(rs.getLong("booking_id"), rs.getString("customer_name"),
							rs.getString("customer_phone"), rs.getString("service_name"),
							rs.getString("service_address_snapshot"), rs.getTimestamp("scheduled_at").toLocalDateTime(),
							rs.getBigDecimal("price_at_booking"), rs.getString("customer_notes"),
							rs.getString("status")));
				}
			}
		}

		return bookings;
	}

	public boolean acceptBooking(long professionalId, long bookingId) throws SQLException {

		String sql = "UPDATE bookings b "
				+ "INNER JOIN professional_profiles pp ON pp.user_id = b.professional_id "
				+ "INNER JOIN users u ON u.user_id = pp.user_id "
				+ "SET b.status = 'ACCEPTED' "
				+ "WHERE b.booking_id = ? AND b.professional_id = ? AND b.status = 'PENDING' "
				+ "AND pp.verification_status = 'VERIFIED' AND u.account_status = 'ACTIVE'";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, bookingId);
			ps.setLong(2, professionalId);

			return ps.executeUpdate() == 1;
		}
	}

	public boolean declineBooking(long professionalId, long bookingId) throws SQLException {

		String bookingSql = "UPDATE bookings SET status = 'CANCELLED' "
				+ "WHERE booking_id = ? AND professional_id = ? AND status = 'PENDING'";

		String paymentSql = "UPDATE payments SET payment_status = 'CANCELLED' "
				+ "WHERE booking_id = ? AND payment_status = 'PENDING'";

		try (Connection connection = DBConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {

				int bookingRows;

				try (PreparedStatement ps = connection.prepareStatement(bookingSql)) {

					ps.setLong(1, bookingId);
					ps.setLong(2, professionalId);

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
					throw new SQLException("Unable to update declined booking payment.");
				}

				connection.commit();
				return true;

			} catch (SQLException e) {
				connection.rollback();
				throw e;
			}
		}
	}

	public boolean completeBooking(long professionalId, long bookingId) throws SQLException {

		String bookingSql = "UPDATE bookings SET status = 'COMPLETED' "
				+ "WHERE booking_id = ? AND professional_id = ? AND status = 'ACCEPTED'";

		String paymentSql = "UPDATE payments SET payment_status = 'PAID', paid_at = CURRENT_TIMESTAMP "
				+ "WHERE booking_id = ? AND payment_status = 'PENDING'";

		try (Connection connection = DBConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {

				int bookingRows;

				try (PreparedStatement ps = connection.prepareStatement(bookingSql)) {

					ps.setLong(1, bookingId);
					ps.setLong(2, professionalId);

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
					throw new SQLException("Unable to update completed booking payment.");
				}

				connection.commit();
				return true;

			} catch (SQLException e) {
				connection.rollback();
				throw e;
			}
		}
	}
}
