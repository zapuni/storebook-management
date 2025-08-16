package com.storebook.model;

public class OrderList {
    private String id;
    private String orderId;
    private String bookId;
    private int quantity;
    private double subtotal;

    private String customId;
    private Book book;

    public OrderList() {}

    // Constructor without id
    public OrderList(String orderId, String bookId, int quantity, double subtotal) {
        this.orderId = orderId;
        this.bookId = bookId;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    // Constructor with id
    public OrderList(String id, String orderId, String bookId, int quantity, double subtotal) {
        this.id = id;
        this.orderId = orderId;
        this.bookId = bookId;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
        this.customId = String.format("ORDL%06d", Integer.parseInt(id));
    }

    public String getCustomId() {
        return customId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }
}
