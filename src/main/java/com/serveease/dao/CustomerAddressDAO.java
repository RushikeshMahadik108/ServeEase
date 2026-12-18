package com.serveease.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.serveease.config.DBConnection;
import com.serveease.model.CustomerAddress;

public class CustomerAddressDAO {

	public List<CustomerAddress> getAddressesByCustomerId(long customerId) throws SQLException {

		List<CustomerAddress> addresses = new ArrayList<>();

		String sql = "SELECT * FROM customer_addresses " + "WHERE customer_id = ? "
				+ "ORDER BY is_default DESC, created_at DESC";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, customerId);

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {
					addresses.add(mapAddress(rs));
				}
			}
		}

		return addresses;
	}

	public CustomerAddress getAddressById(long addressId, long customerId) throws SQLException {

		String sql = "SELECT * FROM customer_addresses WHERE address_id = ? AND customer_id = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, addressId);
			ps.setLong(2, customerId);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapAddress(rs);
				}
			}
		}

		return null;
	}

	public long addAddress(CustomerAddress address) throws SQLException {

		String countSql = "SELECT COUNT(*) FROM customer_addresses WHERE customer_id = ?";

		String insertSql = "INSERT INTO customer_addresses "
				+ "(customer_id, address_label, address_line, landmark, city, state, postal_code, is_default) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

		try (Connection connection = DBConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {

				boolean isFirstAddress;

				try (PreparedStatement countPs = connection.prepareStatement(countSql)) {

					countPs.setLong(1, address.getCustomerId());

					try (ResultSet rs = countPs.executeQuery()) {
						rs.next();
						isFirstAddress = rs.getInt(1) == 0;
					}
				}

				try (PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {

					ps.setLong(1, address.getCustomerId());
					ps.setString(2, address.getAddressLabel());
					ps.setString(3, address.getAddressLine());
					ps.setString(4, address.getLandmark());
					ps.setString(5, address.getCity());
					ps.setString(6, address.getState());
					ps.setString(7, address.getPostalCode());
					ps.setBoolean(8, isFirstAddress);

					ps.executeUpdate();

					try (ResultSet keys = ps.getGeneratedKeys()) {

						if (keys.next()) {
							long addressId = keys.getLong(1);
							connection.commit();
							return addressId;
						}

						throw new SQLException("Unable to retrieve generated address ID.");
					}
				}

			} catch (SQLException e) {

				connection.rollback();
				throw e;
			}
		}
	}

	public boolean updateAddress(CustomerAddress address) throws SQLException {

		String sql = "UPDATE customer_addresses "
				+ "SET address_label = ?, address_line = ?, landmark = ?, city = ?, state = ?, postal_code = ? "
				+ "WHERE address_id = ? AND customer_id = ?";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setString(1, address.getAddressLabel());
			ps.setString(2, address.getAddressLine());
			ps.setString(3, address.getLandmark());
			ps.setString(4, address.getCity());
			ps.setString(5, address.getState());
			ps.setString(6, address.getPostalCode());
			ps.setLong(7, address.getAddressId());
			ps.setLong(8, address.getCustomerId());

			return ps.executeUpdate() == 1;
		}
	}

	public boolean setDefaultAddress(long addressId, long customerId) throws SQLException {

		String checkSql = "SELECT 1 FROM customer_addresses WHERE address_id = ? AND customer_id = ?";
		String clearSql = "UPDATE customer_addresses SET is_default = 0 WHERE customer_id = ?";
		String setSql = "UPDATE customer_addresses SET is_default = 1 WHERE address_id = ? AND customer_id = ?";

		try (Connection connection = DBConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {

				try (PreparedStatement ps = connection.prepareStatement(checkSql)) {
					ps.setLong(1, addressId);
					ps.setLong(2, customerId);
					try (ResultSet rs = ps.executeQuery()) {
						if (!rs.next()) {
							connection.rollback();
							return false;
						}
					}
				}

				try (PreparedStatement ps = connection.prepareStatement(clearSql)) {
					ps.setLong(1, customerId);
					ps.executeUpdate();
				}

				try (PreparedStatement ps = connection.prepareStatement(setSql)) {
					ps.setLong(1, addressId);
					ps.setLong(2, customerId);
					ps.executeUpdate();
				}

				connection.commit();
				return true;

			} catch (SQLException e) {
				connection.rollback();
				throw e;
			}
		}
	}

	public boolean isAddressUsedInBookings(long addressId, long customerId) throws SQLException {

		String sql = "SELECT 1 FROM bookings WHERE address_id = ? AND customer_id = ? LIMIT 1";

		try (Connection connection = DBConnection.getConnection();
				PreparedStatement ps = connection.prepareStatement(sql)) {

			ps.setLong(1, addressId);
			ps.setLong(2, customerId);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	public boolean deleteAddress(long addressId, long customerId) throws SQLException {

		String selectSql = "SELECT is_default FROM customer_addresses WHERE address_id = ? AND customer_id = ?";
		String deleteSql = "DELETE FROM customer_addresses WHERE address_id = ? AND customer_id = ?";
		String nextSql = "SELECT address_id FROM customer_addresses WHERE customer_id = ? ORDER BY created_at DESC LIMIT 1";
		String promoteSql = "UPDATE customer_addresses SET is_default = 1 WHERE address_id = ?";

		try (Connection connection = DBConnection.getConnection()) {

			connection.setAutoCommit(false);

			try {

				boolean wasDefault = false;

				try (PreparedStatement ps = connection.prepareStatement(selectSql)) {
					ps.setLong(1, addressId);
					ps.setLong(2, customerId);
					try (ResultSet rs = ps.executeQuery()) {
						if (!rs.next()) {
							connection.rollback();
							return false;
						}
						wasDefault = rs.getBoolean("is_default");
					}
				}

				try (PreparedStatement ps = connection.prepareStatement(deleteSql)) {
					ps.setLong(1, addressId);
					ps.setLong(2, customerId);
					if (ps.executeUpdate() != 1) {
						connection.rollback();
						return false;
					}
				}

				if (wasDefault) {
					try (PreparedStatement ps = connection.prepareStatement(nextSql)) {
						ps.setLong(1, customerId);
						try (ResultSet rs = ps.executeQuery()) {
							if (rs.next()) {
								long nextId = rs.getLong("address_id");
								try (PreparedStatement promotePs = connection.prepareStatement(promoteSql)) {
									promotePs.setLong(1, nextId);
									promotePs.executeUpdate();
								}
							}
						}
					}
				}

				connection.commit();
				return true;

			} catch (SQLException e) {
				connection.rollback();
				throw e;
			}
		}
	}

	private CustomerAddress mapAddress(ResultSet rs) throws SQLException {
		return new CustomerAddress(rs.getLong("address_id"), rs.getLong("customer_id"), rs.getString("address_label"),
				rs.getString("address_line"), rs.getString("landmark"), rs.getString("city"), rs.getString("state"),
				rs.getString("postal_code"), rs.getBoolean("is_default"));
	}
}
