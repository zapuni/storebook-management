package com.storebook.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import com.storebook.model.Account;

public class AccountDAO extends DBConnection {
    private static final String INSERT_SQL = "INSERT INTO accounts (customer_id, username, password) VALUES (?, ?, ?)";
    private static final String SELECT_BY_USERNAME = "SELECT * FROM accounts WHERE username = ?";
    private static final String SELECT_BY_CUSTOMER_ID = "SELECT * FROM accounts WHERE customer_id = ?";
    private static final String USERNAME_EXISTS = "SELECT COUNT(*) FROM accounts WHERE username = ?";
    private static final String LOGIN_SQL = "SELECT * FROM accounts WHERE username = ? AND password = ?";

    public boolean insert(Account account) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(INSERT_SQL)) {
            preparedStatement.setString(1, account.getCustomerId());
            preparedStatement.setString(2, account.getUsername());
            preparedStatement.setString(3, account.getPassword());
            return preparedStatement.executeUpdate() > 0;
        }
    }

    public Account findByUsername(String username) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_BY_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAccount(rs);
                }
            }
        }
        return null;
    }

    public Account findByCustomerId(String customerId) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_BY_CUSTOMER_ID)) {
            ps.setString(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAccount(rs);
                }
            }
        }
        return null;
    }

    public boolean usernameExists(String username) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(USERNAME_EXISTS)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean registerAccount(Account account) throws SQLException {
        if (usernameExists(account.getUsername())) {
            return false; // Username already exists
        }
        return insert(account);
    }

    public Account login(String username, String password) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(LOGIN_SQL)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAccount(rs);
                }
            }
        }
        return null;
    }

    private Account mapResultSetToAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setId(rs.getString("id"));
        account.setCustomerId(rs.getString("customer_id"));
        account.setUsername(rs.getString("username"));
        account.setPassword(rs.getString("password"));
        Timestamp timestamp = rs.getTimestamp("created_at");
        if (timestamp != null) {
            account.setCreated(timestamp.toLocalDateTime());
        } else {
            account.setCreated(LocalDateTime.now());
        }

        return account;
    }
}
