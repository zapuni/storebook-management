package com.storebook.controller;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

import com.storebook.model.Order;
import com.storebook.model.OrderList;

public class OrderDAO extends DBConnection {
    private static final String INSERT_ORDER =
            "INSERT INTO orders (customer_id, address_id, status, total_amount, note) VALUES (?, ?, ?, ?, ?)";
    private static final String INSERT_ORDER_ITEM =
            "INSERT INTO order_items (order_id, book_id, quantity, subtotal) VALUES (?, ?, ?, ?)";
    private static final String SELECT_BY_CUSTOMER =
            "SELECT * FROM orders WHERE customer_id = ? ORDER BY order_date DESC";
    private static final String SELECT_BY_ID = "SELECT * FROM orders WHERE id = ?";

    public boolean createOrder(Order order, List<OrderList> items) throws SQLException {
        Connection connection = getConnection();
        try {
            connection.setAutoCommit(false);

            // Insert order
            try (PreparedStatement ps = connection.prepareStatement(INSERT_ORDER, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, order.getCustomerId());
                ps.setString(2, order.getAddressId());
                ps.setString(3, order.getStatus());
                ps.setDouble(4, order.getTotalAmount());
                ps.setString(5, order.getNote());
                ps.executeUpdate();

                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        order.setId(generatedKeys.getString(1)); // Set the generated order ID
                    } else {
                        throw new SQLException("Creating order failed, no ID obtained.");
                    }
                }
            }

            // Insert order items
            try (PreparedStatement ps = connection.prepareStatement(INSERT_ORDER_ITEM)) {
                for (OrderList item : items) {
                    item.setOrderId(order.getId());
                    ps.setString(1, item.getOrderId());
                    ps.setString(2, item.getBookId());
                    ps.setInt(3, item.getQuantity());
                    ps.setDouble(4, item.getSubtotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            connection.commit();
            return true;
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
            connection.close();
        }
    }

    public List<Order> findByCustomerId(String customerId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_BY_CUSTOMER)) {
            ps.setString(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        }
        return orders;
    }

    public Order findById(String orderId) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_BY_ID)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToOrder(rs);
                }
            }
        }
        return null;
    }

    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getString("id"));
        order.setCustomerId(rs.getString("customer_id"));
        order.setAddressId(rs.getString("address_id"));

        Timestamp timestamp = rs.getTimestamp("order_date");
        if (timestamp != null) {
            order.setDate(timestamp.toLocalDateTime());
        } else {
            order.setDate(LocalDateTime.now()); // Default to current time if null
        }

        order.setStatus(rs.getString("status"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setNote(rs.getString("note"));
        return order;
    }
}
