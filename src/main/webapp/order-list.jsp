<%--
  Created by IntelliJ IDEA.
  User: GIAP
  Date: 16/08/2025
  Time: 21:14
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page import="com.storebook.model.Customer" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Orders - Bookstore</title>
    <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.3.1/css/bootstrap.min.css">
</head>
<body>
<% Customer customer = (Customer) session.getAttribute("customer"); %>

<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <a class="navbar-brand" href="#">Bookstore</a>
    <div class="navbar-nav ml-auto">
        <span class="navbar-text mr-3">Welcome, <%= customer.getFullName() %></span>
        <a class="nav-link" href="dashboard">Dashboard</a>
        <a class="nav-link" href="books">Books</a>
        <a class="nav-link" href="cart">Cart</a>
        <a class="nav-link" href="logout">Logout</a>
    </div>
</nav>

<div class="container mt-4">
    <h2>My Orders</h2>

    <% if (request.getAttribute("message") != null) { %>
    <div class="alert alert-success"><%= request.getAttribute("message") %></div>
    <% } %>

    <c:choose>
        <c:when test="${not empty orders}">
            <div class="table-responsive">
                <table class="table table-bordered">
                    <thead class="thead-dark">
                    <tr>
                        <th>Order ID</th>
                        <th>Order Date</th>
                        <th>Status</th>
                        <th>Total Amount</th>
                        <th>Note</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="order" items="${orders}">
                        <tr>
                            <td><c:out value="${order.id}" /></td>
                            <td><c:out value="${order.date}" /></td>
                            <td>
                                        <span class="badge badge-
                                            <c:choose>
                                                <c:when test='${order.status == "CREATED"}'>primary</c:when>
                                                <c:when test='${order.status == "PAID"}'>success</c:when>
                                                <c:when test='${order.status == "SHIPPED"}'>info</c:when>
                                                <c:when test='${order.status == "DELIVERED"}'>success</c:when>
                                                <c:otherwise>secondary</c:otherwise>
                                            </c:choose>
                                        ">
                                            <c:out value="${order.status}" />
                                        </span>
                            </td>
                            <td>$<c:out value="${order.totalAmount}" /></td>
                            <td><c:out value="${order.note}" /></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:when>
        <c:otherwise>
            <div class="alert alert-info">
                You haven't placed any orders yet. <a href="books">Start shopping</a>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>