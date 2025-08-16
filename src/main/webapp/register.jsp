<%--
  Created by IntelliJ IDEA.
  User: GIAP
  Date: 16/08/2025
  Time: 21:05
  To change this template use File | Settings | File Templates.
--%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Register - Bookstore</title>
    <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.3.1/css/bootstrap.min.css">
</head>
<body>
<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-8">
            <div class="card mt-5">
                <div class="card-header">
                    <h3 class="text-center">Create Account</h3>
                </div>
                <div class="card-body">
                    <% if (request.getAttribute("error") != null) { %>
                    <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
                    <% } %>

                    <form action="register-user" method="post">
                        <div class="row">
                            <div class="col-md-6">
                                <h5>Personal Information</h5>

                                <div class="form-group">
                                    <label>Full Name *</label>
                                    <input type="text" class="form-control" name="fullName"
                                           value="<%= request.getAttribute("fullName") != null ? request.getAttribute("fullName") : "" %>" required>
                                </div>

                                <div class="form-group">
                                    <label>Email *</label>
                                    <input type="email" class="form-control" name="email"
                                           value="<%= request.getAttribute("email") != null ? request.getAttribute("email") : "" %>" required>
                                </div>

                                <div class="form-group">
                                    <label>Phone</label>
                                    <input type="text" class="form-control" name="phone"
                                           value="<%= request.getAttribute("phone") != null ? request.getAttribute("phone") : "" %>">
                                </div>

                                <div class="form-group">
                                    <label>Date of Birth</label>
                                    <input type="date" class="form-control" name="dob"
                                           value="<%= request.getAttribute("dob") != null ? request.getAttribute("dob") : "" %>">
                                </div>

                                <h5>Account Information</h5>

                                <div class="form-group">
                                    <label>Username *</label>
                                    <input type="text" class="form-control" name="username"
                                           value="<%= request.getAttribute("username") != null ? request.getAttribute("username") : "" %>" required>
                                </div>

                                <div class="form-group">
                                    <label>Password *</label>
                                    <input type="password" class="form-control" name="password" required>
                                </div>
                            </div>

                            <div class="col-md-6">
                                <h5>Address (Optional)</h5>

                                <div class="form-group">
                                    <label>House No</label>
                                    <input type="text" class="form-control" name="houseNo"
                                           value="<%= request.getAttribute("houseNo") != null ? request.getAttribute("houseNo") : "" %>">
                                </div>

                                <div class="form-group">
                                    <label>Street</label>
                                    <input type="text" class="form-control" name="street"
                                           value="<%= request.getAttribute("street") != null ? request.getAttribute("street") : "" %>">
                                </div>

                                <div class="form-group">
                                    <label>Commune</label>
                                    <input type="text" class="form-control" name="commune"
                                           value="<%= request.getAttribute("commune") != null ? request.getAttribute("commune") : "" %>">
                                </div>

                                <div class="form-group">
                                    <label>District</label>
                                    <input type="text" class="form-control" name="district"
                                           value="<%= request.getAttribute("district") != null ? request.getAttribute("district") : "" %>">
                                </div>

                                <div class="form-group">
                                    <label>Province</label>
                                    <input type="text" class="form-control" name="province"
                                           value="<%= request.getAttribute("province") != null ? request.getAttribute("province") : "" %>">
                                </div>
                            </div>
                        </div>

                        <button type="submit" class="btn btn-primary btn-block">Register</button>
                    </form>

                    <div class="text-center mt-3">
                        <a href="login">Already have an account? Login here</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>

