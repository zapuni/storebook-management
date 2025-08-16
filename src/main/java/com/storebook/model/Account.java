package com.storebook.model;

import java.time.LocalDateTime;

public class Account {
    private String id;
    private String username;
    private String password;
    private LocalDateTime created;
    private String customerId;

    private String customId;

    public Account() {}

    public Account(String customerId, String username, String password) {
        this.customerId = customerId;
        this.username = username;
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
        this.customId = String.format("ACC%06d", Integer.parseInt(id));
    }

    public String getCustomId() {
        return customId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public void setCreated(LocalDateTime created) {
        this.created = created;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
}
