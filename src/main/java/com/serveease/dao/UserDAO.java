package com.serveease.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.serveease.config.DBConnection;
import com.serveease.model.User;

public class UserDAO {

	public boolean emailExists(String email) throws SQLException {

		String sql = "SELECT 1 FROM users WHERE email = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, email);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	public boolean phoneExists(String phone) throws SQLException {

		String sql = "SELECT 1 FROM users WHERE phone = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, phone);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	public boolean phoneExistsForOtherUser(String phone, long excludeUserId) throws SQLException {

		String sql = "SELECT 1 FROM users WHERE phone = ? AND user_id <> ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, phone);
			ps.setLong(2, excludeUserId);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	public long registerCustomer(User user) throws SQLException {

		String sql = "INSERT INTO users " + "(full_name, email, phone, password_hash, role) "
				+ "VALUES (?, ?, ?, ?, 'CUSTOMER')";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, user.getFullName());
			ps.setString(2, user.getEmail());
			ps.setString(3, user.getPhone());
			ps.setString(4, user.getPasswordHash());

			int rows = ps.executeUpdate();

			if (rows == 0) {
				throw new SQLException("Customer registration failed.");
			}

			try (ResultSet rs = ps.getGeneratedKeys()) {

				if (rs.next()) {
					return rs.getLong(1);
				}

				throw new SQLException("User ID was not generated.");
			}
		}
	}

	public User getUserByEmail(String email) throws SQLException {

		String sql = "SELECT * FROM users WHERE email = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, email);

			try (ResultSet rs = ps.executeQuery()) {

				if (rs.next()) {
					return mapUser(rs);
				}
			}
		}

		return null;
	}

	public User getUserById(long userId) throws SQLException {

		String sql = "SELECT * FROM users WHERE user_id = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setLong(1, userId);

			try (ResultSet rs = ps.executeQuery()) {

				if (rs.next()) {
					return mapUser(rs);
				}
			}
		}

		return null;
	}

	public boolean updateProfile(long userId, String fullName, String phone) throws SQLException {

		String sql = "UPDATE users SET full_name = ?, phone = ? WHERE user_id = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, fullName);
			ps.setString(2, phone);
			ps.setLong(3, userId);

			return ps.executeUpdate() == 1;
		}
	}

	public boolean updatePassword(long userId, String newPasswordHash) throws SQLException {

		String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, newPasswordHash);
			ps.setLong(2, userId);

			return ps.executeUpdate() == 1;
		}
	}

	private User mapUser(ResultSet rs) throws SQLException {
		User user = new User();
		user.setUserId(rs.getLong("user_id"));
		user.setFullName(rs.getString("full_name"));
		user.setEmail(rs.getString("email"));
		user.setPhone(rs.getString("phone"));
		user.setPasswordHash(rs.getString("password_hash"));
		user.setRole(rs.getString("role"));
		user.setAccountStatus(rs.getString("account_status"));
		return user;
	}
}
