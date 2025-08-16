<%--
  Created by IntelliJ IDEA.
  User: GIAP
  Date: 16/08/2025
  Time: 21:13
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page import="com.storebook.model.Customer" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Shopping Cart - Bookstore</title>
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
        <a class="nav-link" href="my-orders">My Orders</a>
        <a class="nav-link" href="logout">Logout</a>
    </div>
</nav>

<div class="container mt-4">
    <h2>Shopping Cart</h2>

    <c:choose>
        <c:when test="${not empty cartItems}">
            <div class="table-responsive">
                <table class="table table-bordered">
                    <thead class="thead-dark">
                    <tr>
                        <th>Book</th>
                        <th>Author</th>
                        <th>Price</th>
                        <th>Quantity</th>
                        <th>Subtotal</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="item" items="${cartItems}">
                        <tr>
                            <td><c:out value="${item.book.title}" /></td>
                            <td><c:out value="${item.book.author}" /></td>
                            <td>$<c:out value="${item.book.price}" /></td>
                            <td><c:out value="${item.quantity}" /></td>
                            <td>$<c:out value="${item.subtotal}" /></td>
                            <td>
                                <a href="remove-from-cart?bookId=<c:out value='${item.bookId}' />"
                                   class="btn btn-danger btn-sm"
                                   onclick="return confirm('Remove this item from cart?')">Remove</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                    <tfoot>
                    <tr class="table-info">
                        <td colspan="4"><strong>Total Amount:</strong></td>
                        <td><strong>$<c:out value="${totalAmount}" /></strong></td>
                        <td></td>
                    </tr>
                    </tfoot>
                </table>
            </div>

            <div class="row mt-3">
                <div class="col-md-6">
                    <a href="books" class="btn btn-secondary">Continue Shopping</a>
                </div>
                <div class="col-md-6 text-right">
                    <a href="checkout" class="btn btn-success">Proceed to Checkout</a>
                </div>
            </div>
        </c:when>
        <c:otherwise>
            <div class="alert alert-info">
                Your cart is empty. <a href="books">Start shopping</a>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>

