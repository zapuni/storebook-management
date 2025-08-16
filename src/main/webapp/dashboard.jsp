<%--
  Created by IntelliJ IDEA.
  User: GIAP
  Date: 16/08/2025
  Time: 21:07
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.storebook.model.Customer, com.storebook.model.Account" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Dashboard - Bookstore</title>
    <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.3.1/css/bootstrap.min.css">
</head>
<body>
<% Customer customer = (Customer) session.getAttribute("customer"); %>
<% Account account = (Account) session.getAttribute("account"); %>

<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <a class="navbar-brand" href="#">Bookstore</a>
    <div class="navbar-nav ml-auto">
        <span class="navbar-text mr-3">Welcome, <%= customer.getFullName() %></span>
        <a class="nav-link" href="books">Books</a>
        <a class="nav-link" href="cart">Cart</a>
        <a class="nav-link" href="my-orders">My Orders</a>
        <a class="nav-link" href="logout">Logout</a>
    </div>
</nav>

<div class="container mt-4">
    <div class="row">
        <div class="col-md-8">
            <h2>Welcome to Online Bookstore!</h2>
            <div class="card">
                <div class="card-body">
                    <h5>Your Profile</h5>
                    <p><strong>Name:</strong> <%= customer.getFullName() %></p>
                    <p><strong>Email:</strong> <%= customer.getEmail() %></p>
                    <p><strong>Phone:</strong> <%= customer.getPhone() != null ? customer.getPhone() : "N/A" %></p>
                    <p><strong>Username:</strong> <%= account.getUsername() %></p>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <h3>Quick Actions</h3>
            <div class="list-group">
                <a href="books" class="list-group-item list-group-item-action">
                    <i class="fas fa-book"></i> Browse Books
                </a>
                <a href="cart" class="list-group-item list-group-item-action">
                    <i class="fas fa-shopping-cart"></i> View Cart
                </a>
                <a href="my-orders" class="list-group-item list-group-item-action">
                    <i class="fas fa-list"></i> My Orders
                </a>
            </div>
        </div>
    </div>
</div>
</body>
</html>

