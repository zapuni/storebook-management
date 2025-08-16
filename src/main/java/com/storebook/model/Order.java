package com.storebook.model;

import java.time.LocalDateTime;
import java.util.List;

public class Order {
    private String id;
    private String customerId;
    private String addressId;
    private LocalDateTime date;
    private String status;
    private double totalAmount;
    private String note;

    private String customId;
    private List<OrderList> items;
    private Address deliveryAddress;

    public Order() {}

    public Order(String customerId, String addressId, String status, double totalAmount, String note) {
        this.customerId = customerId;
        this.addressId = addressId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.note = note;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
        this.customId = String.format("ORD%06d", Integer.parseInt(id));
    }

    public String getCustomId() {
        return customId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getAddressId() {
        return addressId;
    }

    public void setAddressId(String addressId) {
        this.addressId = addressId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public List<OrderList> getItems() {
        return items;
    }

    public void setItems(List<OrderList> items) {
        this.items = items;
    }

    public Address getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(Address deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }
}
