<%--
  Created by IntelliJ IDEA.
  User: GIAP
  Date: 16/08/2025
  Time: 21:09
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page import="com.storebook.model.Customer" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Search Books - Bookstore</title>
    <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.3.1/css/bootstrap.min.css">
</head>
<body>
<% Customer customer = (Customer) session.getAttribute("customer"); %>

<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <a class="navbar-brand" href="#">Bookstore</a>
    <div class="navbar-nav ml-auto">
        <span class="navbar-text mr-3">Welcome, <%= customer.getFullName() %></span>
        <a class="nav-link" href="dashboard">Dashboard</a>
        <a class="nav-link" href="cart">Cart</a>
        <a class="nav-link" href="my-orders">My Orders</a>
        <a class="nav-link" href="logout">Logout</a>
    </div>
</nav>

<div class="container mt-4">
    <div class="row">
        <div class="col-md-12">
            <h2>Search Books</h2>

            <!-- Search Form -->
            <form action="search-books" method="get" class="mb-4">
                <div class="input-group">
                    <input type="text" class="form-control" name="keyword"
                           placeholder="Search by title, author, or category..."
                           value="<c:out value='${keyword}' />">
                    <div class="input-group-append">
                        <button class="btn btn-primary" type="submit">Search</button>
                        <a href="books" class="btn btn-secondary">Show All</a>
                    </div>
                </div>
            </form>

            <!-- Book Results -->
            <div class="row">
                <c:choose>
                    <c:when test="${not empty books}">
                        <c:forEach var="book" items="${books}">
                            <div class="col-md-4 mb-3">
                                <div class="card">
                                    <div class="card-body">
                                        <h5 class="card-title"><c:out value="${book.title}" /></h5>
                                        <p class="card-text">
                                            <strong>Author:</strong> <c:out value="${book.author}" /><br>
                                            <strong>Category:</strong> <c:out value="${book.category}" /><br>
                                            <strong>Price:</strong> $<c:out value="${book.price}" />
                                        </p>
                                        <form action="add-to-cart" method="post" class="d-flex">
                                            <input type="hidden" name="bookId" value="<c:out value='${book.id}' />">
                                            <input type="number" name="quantity" value="1" min="1" max="10" class="form-control mr-2" style="width: 80px;">
                                            <button type="submit" class="btn btn-success">Add to Cart</button>
                                        </form>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="col-12">
                            <div class="alert alert-info">
                                <c:choose>
                                    <c:when test="${not empty keyword}">
                                        No books found matching "<c:out value='${keyword}' />".
                                    </c:when>
                                    <c:otherwise>
                                        No books available.
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>
</body>
</html>

