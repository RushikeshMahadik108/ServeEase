package com.serveease.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.serveease.config.DBConnection;
import com.serveease.model.Review;

public class ReviewDAO {

	public boolean createReview(long bookingId, long customerId, int rating, String comment) throws SQLException {

		String sql = "INSERT INTO reviews (booking_id, customer_id, professional_id, service_id, rating, comment) "
				+ "SELECT b.booking_id, b.customer_id, b.professional_id, b.service_id, ?, ? "
				+ "FROM bookings b "
				+ "WHERE b.booking_id = ? "
				+ "AND b.customer_id = ? "
				+ "AND b.status = 'COMPLETED' "
				+ "AND b.professional_id IS NOT NULL "
				+ "AND NOT EXISTS (SELECT 1 FROM reviews r WHERE r.booking_id = b.booking_id)";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setInt(1, rating);
			if (comment == null || comment.isBlank()) {
				ps.setNull(2, Types.VARCHAR);
			} else {
				ps.setString(2, comment.trim());
			}
			ps.setLong(3, bookingId);
			ps.setLong(4, customerId);

			return ps.executeUpdate() == 1;
		}
	}

	public List<Review> getReviewsByServiceId(int serviceId, int limit) throws SQLException {

		List<Review> reviews = new ArrayList<>();

		String sql = "SELECT r.review_id, r.booking_id, r.customer_id, u.full_name AS customer_name, "
				+ "r.professional_id, r.service_id, r.rating, r.comment, r.created_at "
				+ "FROM reviews r "
				+ "INNER JOIN users u ON u.user_id = r.customer_id "
				+ "WHERE r.service_id = ? "
				+ "ORDER BY r.created_at DESC "
				+ "LIMIT ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setInt(1, serviceId);
			ps.setInt(2, limit);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Timestamp ts = rs.getTimestamp("created_at");
					reviews.add(new Review(rs.getLong("review_id"), rs.getLong("booking_id"),
							rs.getLong("customer_id"), rs.getString("customer_name"), rs.getLong("professional_id"),
							rs.getInt("service_id"), rs.getInt("rating"), rs.getString("comment"),
							ts == null ? null : ts.toLocalDateTime()));
				}
			}
		}

		return reviews;
	}
}
