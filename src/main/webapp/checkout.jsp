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
    <title>Checkout - Bookstore</title>
    <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.3.1/css/bootstrap.min.css">
</head>
<body>
<% Customer customer = (Customer) session.getAttribute("customer"); %>

<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <a class="navbar-brand" href="#">Bookstore</a>
    <div class="navbar-nav ml-auto">
        <span class="navbar-text mr-3">Welcome, <%= customer.getFullName() %></span>
        <a class="nav-link" href="logout">Logout</a>
    </div>
</nav>

<div class="container mt-4">
    <h2>Checkout</h2>

    <% if (request.getAttribute("error") != null) { %>
    <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
    <% } %>

    <form action="create-order" method="post">
        <div class="row">
            <div class="col-md-8">
                <!-- Shipping Address -->
                <div class="card mb-3">
                    <div class="card-header">
                        <h5>Shipping Address</h5>
                    </div>
                    <div class="card-body">
                        <c:choose>
                            <c:when test="${not empty addresses}">
                                <c:forEach var="address" items="${addresses}">
                                    <div class="form-check">
                                        <input class="form-check-input" type="radio" name="addressId"
                                               value="<c:out value='${address.id}' />"
                                               <c:if test="${address['default']}">checked</c:if> required>
                                        <label class="form-check-label">
                                            <c:out value="${address.fullAddress}" />
                                            <c:if test="${address['default']}">
                                                <span class="badge badge-primary">Default</span>
                                            </c:if>
                                        </label>
                                    </div>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <div class="alert alert-warning">
                                    No address found. Please add an address in your profile.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <!-- Order Notes -->
                <div class="card">
                    <div class="card-header">
                        <h5>Order Notes</h5>
                    </div>
                    <div class="card-body">
                            <textarea class="form-control" name="note" rows="3"
                                      placeholder="Any special instructions for your order..."></textarea>
                    </div>
                </div>
            </div>

            <div class="col-md-4">
                <!-- Order Summary -->
                <div class="card">
                    <div class="card-header">
                        <h5>Order Summary</h5>
                    </div>
                    <div class="card-body">
                        <c:forEach var="item" items="${orderItems}">
                            <div class="d-flex justify-content-between mb-2">
                                <div>
                                    <small><c:out value="${item.book.title}" /></small><br>
                                    <small class="text-muted">Qty: <c:out value="${item.quantity}" /></small>
                                </div>
                                <div>$<c:out value="${item.subtotal}" /></div>
                            </div>
                        </c:forEach>
                        <hr>
                        <div class="d-flex justify-content-between">
                            <strong>Total: $<c:out value="${totalAmount}" /></strong>
                        </div>
                    </div>
                    <div class="card-footer">
                        <button type="submit" class="btn btn-success btn-block">Place Order</button>
                        <a href="cart" class="btn btn-secondary btn-block mt-2">Back to Cart</a>
                    </div>
                </div>
            </div>
        </div>
    </form>
</div>
</body>
</html>

