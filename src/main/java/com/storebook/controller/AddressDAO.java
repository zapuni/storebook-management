package com.storebook.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.storebook.model.Address;

public class AddressDAO extends DBConnection {
    private static final String INSERT_SQL = "INSERT INTO addresses (account_id, house_no, street, commune, district, province, is_default) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ACCOUNT_ID = "SELECT * FROM addresses WHERE account_id = ?";
    private static final String SELECT_BY_ID = "SELECT * FROM addresses WHERE id = ?";
    private static final String SELECT_DEFAULT = "SELECT * FROM addresses WHERE account_id = ? AND is_default = 1";
    private static final String UPDATE_DEFAULT = "UPDATE addresses SET is_default = 0 WHERE account_id = ?";

    public boolean insert(Address address) throws SQLException {
        Connection connection = getConnection();
        try {
            connection.setAutoCommit(false);

            if (address.isDefault()) {
                // Reset all other addresses to non-default
                try (PreparedStatement ps = connection.prepareStatement(UPDATE_DEFAULT)) {
                    ps.setString(1, address.getAccountId());
                    ps.executeUpdate();
                }
            }

            // Insert new address
            try (PreparedStatement ps = connection.prepareStatement(INSERT_SQL)) {
                ps.setString(1, address.getAccountId());
                ps.setString(2, address.getHouseNo());
                ps.setString(3, address.getStreet());
                ps.setString(4, address.getCommune());
                ps.setString(5, address.getDistrict());
                ps.setString(6, address.getProvince());
                ps.setBoolean(7, address.isDefault());

                int result = ps.executeUpdate();
                connection.commit();
                return result > 0;
            }
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
            connection.close();
        }
    }

    public List<Address> findByAccountId(String accountId) throws SQLException {
        List<Address> addresses = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_BY_ACCOUNT_ID)) {
            ps.setString(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    addresses.add(mapResultSetToAddress(rs));
                }
            }
        }
        return addresses;
    }

    public Address findById(String id) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAddress(rs);
                }
            }
        }
        return null;
    }

    public Address findDefaultAddress(String accountId) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_DEFAULT)) {
            ps.setString(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAddress(rs);
                }
            }
        }
        return null;
    }

    private Address mapResultSetToAddress(ResultSet rs) throws SQLException {
        Address address = new Address();
        address.setId(rs.getString("id"));
        address.setAccountId(rs.getString("account_id"));
        address.setHouseNo(rs.getString("house_no"));
        address.setStreet(rs.getString("street"));
        address.setCommune(rs.getString("commune"));
        address.setDistrict(rs.getString("district"));
        address.setProvince(rs.getString("province"));
        address.setDefault(rs.getBoolean("is_default"));
        return address;
    }
}
