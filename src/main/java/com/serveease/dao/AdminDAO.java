package com.serveease.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.serveease.config.DBConnection;
import com.serveease.model.AdminBookingSummary;
import com.serveease.model.ProfessionalEnquiry;
import com.serveease.model.ProfessionalProfile;

public class AdminDAO {

	public Map<String, Object> getDashboardStats() throws SQLException {

		Map<String, Object> stats = new HashMap<>();

		String sql = "SELECT "
				+ "(SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER') AS total_customers, "
				+ "(SELECT COUNT(*) FROM professional_profiles WHERE verification_status = 'VERIFIED') AS verified_pros, "
				+ "(SELECT COUNT(*) FROM professional_profiles WHERE verification_status = 'PENDING') AS pending_pros, "
				+ "(SELECT COUNT(*) FROM services WHERE is_active = 1) AS active_services, "
				+ "(SELECT COUNT(*) FROM bookings) AS total_bookings, "
				+ "(SELECT COUNT(*) FROM bookings WHERE status = 'PENDING') AS pending_bookings, "
				+ "(SELECT COUNT(*) FROM bookings WHERE status = 'COMPLETED') AS completed_bookings, "
				+ "(SELECT COALESCE(SUM(amount), 0) FROM payments WHERE payment_status = 'PAID') AS total_revenue";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			if (rs.next()) {
				stats.put("totalCustomers", rs.getInt("total_customers"));
				stats.put("verifiedPros", rs.getInt("verified_pros"));
				stats.put("pendingPros", rs.getInt("pending_pros"));
				stats.put("activeServices", rs.getInt("active_services"));
				stats.put("totalBookings", rs.getInt("total_bookings"));
				stats.put("pendingBookings", rs.getInt("pending_bookings"));
				stats.put("completedBookings", rs.getInt("completed_bookings"));
				BigDecimal rev = rs.getBigDecimal("total_revenue");
				stats.put("totalRevenue", rev == null ? BigDecimal.ZERO : rev);
			}
		}

		return stats;
	}

	public List<ProfessionalProfile> getAllProfessionals() throws SQLException {

		List<ProfessionalProfile> list = new ArrayList<>();

		String sql = "SELECT u.user_id, u.full_name, u.email, u.phone, u.account_status, "
				+ "pp.experience_years, pp.bio, pp.verification_status, pp.service_city, pp.service_state, pp.is_available, "
				+ "(SELECT GROUP_CONCAT(s.service_name ORDER BY s.service_name SEPARATOR ', ') "
				+ "FROM professional_services ps INNER JOIN services s ON s.service_id = ps.service_id "
				+ "WHERE ps.professional_id = pp.user_id) AS service_names, "
				+ "COALESCE((SELECT ROUND(AVG(r.rating), 1) FROM reviews r WHERE r.professional_id = pp.user_id), 0) AS avg_rating, "
				+ "(SELECT COUNT(*) FROM reviews r WHERE r.professional_id = pp.user_id) AS review_count, "
				+ "(SELECT COUNT(*) FROM bookings b WHERE b.professional_id = pp.user_id AND b.status = 'COMPLETED') AS completed_jobs "
				+ "FROM professional_profiles pp "
				+ "INNER JOIN users u ON u.user_id = pp.user_id "
				+ "ORDER BY FIELD(pp.verification_status, 'PENDING', 'VERIFIED', 'REJECTED'), pp.created_at DESC";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				list.add(new ProfessionalProfile(rs.getLong("user_id"), rs.getString("full_name"),
						rs.getString("email"), rs.getString("phone"), rs.getString("account_status"),
						rs.getInt("experience_years"), rs.getString("bio"), rs.getString("verification_status"),
						rs.getString("service_city"), rs.getString("service_state"), rs.getBoolean("is_available"),
						rs.getString("service_names"), rs.getDouble("avg_rating"), rs.getInt("review_count"),
						rs.getInt("completed_jobs")));
			}
		}

		return list;
	}

	public boolean updateProfessionalVerification(long professionalId, String status) throws SQLException {

		if (!"VERIFIED".equals(status) && !"REJECTED".equals(status) && !"PENDING".equals(status)) {
			return false;
		}

		String sql = "UPDATE professional_profiles SET verification_status = ? WHERE user_id = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setString(1, status);
			ps.setLong(2, professionalId);
			return ps.executeUpdate() == 1;
		}
	}

	public boolean updateUserAccountStatus(long userId, String status) throws SQLException {

		if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
			return false;
		}

		String sql = "UPDATE users SET account_status = ? WHERE user_id = ? AND role <> 'ADMIN'";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setString(1, status);
			ps.setLong(2, userId);
			return ps.executeUpdate() == 1;
		}
	}

	public List<AdminBookingSummary> getRecentBookings(int limit) throws SQLException {

		List<AdminBookingSummary> list = new ArrayList<>();

		String sql = "SELECT b.booking_id, c.full_name AS customer_name, "
				+ "pro.full_name AS professional_name, "
				+ "COALESCE(s.service_name, 'Unavailable service') AS service_name, "
				+ "b.scheduled_at, b.price_at_booking, b.status, "
				+ "COALESCE(p.payment_status, 'PENDING') AS payment_status "
				+ "FROM bookings b "
				+ "INNER JOIN users c ON c.user_id = b.customer_id "
				+ "LEFT JOIN users pro ON pro.user_id = b.professional_id "
				+ "LEFT JOIN services s ON s.service_id = b.service_id "
				+ "LEFT JOIN payments p ON p.booking_id = b.booking_id "
				+ "ORDER BY b.created_at DESC, b.booking_id DESC "
				+ "LIMIT ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setInt(1, limit);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(new AdminBookingSummary(rs.getLong("booking_id"), rs.getString("customer_name"),
							rs.getString("professional_name"), rs.getString("service_name"),
							rs.getTimestamp("scheduled_at").toLocalDateTime(), rs.getBigDecimal("price_at_booking"),
							rs.getString("status"), rs.getString("payment_status")));
				}
			}
		}

		return list;
	}

	public List<ProfessionalEnquiry> getProfessionalEnquiries() throws SQLException {

		List<ProfessionalEnquiry> list = new ArrayList<>();

		String sql = "SELECT enquiry_id, full_name, email, phone, city, status, created_at "
				+ "FROM professional_enquiries ORDER BY created_at DESC";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				Timestamp ts = rs.getTimestamp("created_at");
				list.add(new ProfessionalEnquiry(rs.getLong("enquiry_id"), rs.getString("full_name"),
						rs.getString("email"), rs.getString("phone"), rs.getString("city"), rs.getString("status"),
						ts == null ? null : ts.toLocalDateTime()));
			}
		}

		return list;
	}

	public boolean updateEnquiryStatus(long enquiryId, String status) throws SQLException {

		if (!"NEW".equals(status) && !"CONTACTED".equals(status) && !"ONBOARDED".equals(status)
				&& !"CLOSED".equals(status)) {
			return false;
		}

		String sql = "UPDATE professional_enquiries SET status = ? WHERE enquiry_id = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setString(1, status);
			ps.setLong(2, enquiryId);
			return ps.executeUpdate() == 1;
		}
	}
}
