package com.storebook.controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.storebook.model.Customer;

public class CustomerDAO extends DBConnection {
    private static final String INSERT_SQL = "INSERT INTO customers (full_name, dob, phone, email, note) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID = "SELECT * FROM customers WHERE id = ?";
    private static final String SELECT_BY_EMAIL = "SELECT * FROM customers WHERE email = ?";
    private static final String EMAIL_EXISTS = "SELECT COUNT(*) FROM customers WHERE email = ?";

    public boolean insert(Customer customer) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(INSERT_SQL)) {
            preparedStatement.setString(1, customer.getFullName());
            preparedStatement.setObject(2, customer.getDob() != null ? Date.valueOf(customer.getDob()) : null);
            preparedStatement.setString(3, customer.getPhone());
            preparedStatement.setString(4, customer.getEmail());
            preparedStatement.setString(5, customer.getNote());
            return preparedStatement.executeUpdate() > 0;
        }
    }

    public Customer findById(String id) throws SQLException {
        try (Connection connection = getConnection();
        PreparedStatement ps = connection.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
            }
        }
        return null;
    }

    public Customer findByEmail(String email) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCustomer(rs);
                }
            }
        }
        return null;
    }

    public boolean emailExists(String email) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(EMAIL_EXISTS)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setId(rs.getString("id"));
        customer.setFullName(rs.getString("full_name"));

        Date dobDate = rs.getDate("dob");
        if (dobDate != null) {
            customer.setDob(dobDate.toLocalDate());
        }

        customer.setPhone(rs.getString("phone"));
        customer.setEmail(rs.getString("email"));
        customer.setNote(rs.getString("note"));
        return customer;
    }
}
