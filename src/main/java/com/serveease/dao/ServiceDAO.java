package com.serveease.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.serveease.config.DBConnection;
import com.serveease.model.Service;
import com.serveease.model.ServiceCategory;

public class ServiceDAO {

	public List<Service> getActiveServices() throws SQLException {

		List<Service> services = new ArrayList<>();

		String sql = "SELECT s.service_id, s.category_id, c.category_name, s.service_name, "
				+ "s.description, s.base_price, s.duration_minutes, s.is_active, "
				+ "COALESCE(ROUND(AVG(r.rating), 1), 0) AS avg_rating, "
				+ "COUNT(r.review_id) AS review_count "
				+ "FROM services s "
				+ "INNER JOIN service_categories c ON s.category_id = c.category_id "
				+ "LEFT JOIN reviews r ON r.service_id = s.service_id "
				+ "WHERE s.is_active = 1 AND c.is_active = 1 "
				+ "GROUP BY s.service_id, s.category_id, c.category_name, s.service_name, "
				+ "s.description, s.base_price, s.duration_minutes, s.is_active "
				+ "ORDER BY c.category_name, s.service_name";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				services.add(mapService(rs));
			}
		}

		return services;
	}

	public Service getActiveServiceById(int serviceId) throws SQLException {

		String sql = "SELECT s.service_id, s.category_id, c.category_name, s.service_name, "
				+ "s.description, s.base_price, s.duration_minutes, s.is_active, "
				+ "COALESCE(ROUND(AVG(r.rating), 1), 0) AS avg_rating, "
				+ "COUNT(r.review_id) AS review_count "
				+ "FROM services s "
				+ "INNER JOIN service_categories c ON s.category_id = c.category_id "
				+ "LEFT JOIN reviews r ON r.service_id = s.service_id "
				+ "WHERE s.service_id = ? AND s.is_active = 1 AND c.is_active = 1 "
				+ "GROUP BY s.service_id, s.category_id, c.category_name, s.service_name, "
				+ "s.description, s.base_price, s.duration_minutes, s.is_active";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setInt(1, serviceId);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapService(rs);
				}
			}
		}

		return null;
	}

	public List<Service> getAllServicesForAdmin() throws SQLException {

		List<Service> services = new ArrayList<>();

		String sql = "SELECT s.service_id, s.category_id, c.category_name, s.service_name, "
				+ "s.description, s.base_price, s.duration_minutes, s.is_active, "
				+ "COALESCE(ROUND(AVG(r.rating), 1), 0) AS avg_rating, "
				+ "COUNT(r.review_id) AS review_count "
				+ "FROM services s "
				+ "INNER JOIN service_categories c ON s.category_id = c.category_id "
				+ "LEFT JOIN reviews r ON r.service_id = s.service_id "
				+ "GROUP BY s.service_id, s.category_id, c.category_name, s.service_name, "
				+ "s.description, s.base_price, s.duration_minutes, s.is_active "
				+ "ORDER BY c.category_name, s.service_name";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				services.add(mapService(rs));
			}
		}

		return services;
	}

	public List<ServiceCategory> getAllCategories() throws SQLException {

		List<ServiceCategory> categories = new ArrayList<>();
		String sql = "SELECT category_id, category_name, description, is_active "
				+ "FROM service_categories ORDER BY category_name";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				categories.add(new ServiceCategory(rs.getInt("category_id"), rs.getString("category_name"),
						rs.getString("description"), rs.getBoolean("is_active")));
			}
		}

		return categories;
	}

	public List<ServiceCategory> getActiveCategories() throws SQLException {

		List<ServiceCategory> categories = new ArrayList<>();
		String sql = "SELECT category_id, category_name, description, is_active "
				+ "FROM service_categories WHERE is_active = 1 ORDER BY category_name";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				categories.add(new ServiceCategory(rs.getInt("category_id"), rs.getString("category_name"),
						rs.getString("description"), rs.getBoolean("is_active")));
			}
		}

		return categories;
	}

	public int createCategory(String categoryName, String description) throws SQLException {

		String sql = "INSERT INTO service_categories (category_name, description, is_active) VALUES (?, ?, 1)";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, categoryName);
			ps.setString(2, description);
			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		}

		return 0;
	}

	public boolean toggleCategoryStatus(int categoryId, boolean active) throws SQLException {

		String sql = "UPDATE service_categories SET is_active = ? WHERE category_id = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setBoolean(1, active);
			ps.setInt(2, categoryId);
			return ps.executeUpdate() == 1;
		}
	}

	public int createService(int categoryId, String serviceName, String description, BigDecimal basePrice,
			int durationMinutes) throws SQLException {

		String sql = "INSERT INTO services (category_id, service_name, description, base_price, duration_minutes, is_active) "
				+ "VALUES (?, ?, ?, ?, ?, 1)";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setInt(1, categoryId);
			ps.setString(2, serviceName);
			ps.setString(3, description);
			ps.setBigDecimal(4, basePrice);
			ps.setInt(5, durationMinutes);
			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		}

		return 0;
	}

	public boolean updateService(int serviceId, int categoryId, String serviceName, String description,
			BigDecimal basePrice, int durationMinutes) throws SQLException {

		String sql = "UPDATE services SET category_id = ?, service_name = ?, description = ?, "
				+ "base_price = ?, duration_minutes = ? WHERE service_id = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setInt(1, categoryId);
			ps.setString(2, serviceName);
			ps.setString(3, description);
			ps.setBigDecimal(4, basePrice);
			ps.setInt(5, durationMinutes);
			ps.setInt(6, serviceId);
			return ps.executeUpdate() == 1;
		}
	}

	public boolean toggleServiceStatus(int serviceId, boolean active) throws SQLException {

		String sql = "UPDATE services SET is_active = ? WHERE service_id = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setBoolean(1, active);
			ps.setInt(2, serviceId);
			return ps.executeUpdate() == 1;
		}
	}

	private Service mapService(ResultSet rs) throws SQLException {
		return new Service(rs.getInt("service_id"), rs.getInt("category_id"), rs.getString("category_name"),
				rs.getString("service_name"), rs.getString("description"), rs.getBigDecimal("base_price"),
				rs.getInt("duration_minutes"), rs.getBoolean("is_active"), rs.getDouble("avg_rating"),
				rs.getInt("review_count"));
	}
}
