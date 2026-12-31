<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
	
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | RealTimeChat</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/login.css" rel="stylesheet">
</head>
<body class="auth-body">
    <div class="auth-wrapper">
        <div class="auth-card animate-fade-in">
            <div class="text-center mb-4">
                <i class="fa-solid fa-comments auth-logo"></i>
                <h3 class="fw-bold mt-2">Welcome Back</h3>
                <p class="text-muted">Login to continue chatting</p>
            </div>

            <% if (request.getAttribute("error") != null) { %>
                <div class="alert alert-danger py-2"><%= request.getAttribute("error") %></div>
            <% } %>
            <% if (request.getAttribute("success") != null) { %>
                <div class="alert alert-success py-2"><%= request.getAttribute("success") %></div>
            <% } %>

            <form id="loginForm" action="${pageContext.request.contextPath}/login" method="post" novalidate>
                <div class="mb-3">
                    <label class="form-label">Email address</label>
                    <input type="email" class="form-control" name="email" id="email" placeholder="you@example.com" required>
                    <div class="invalid-feedback" id="emailError"></div>
                </div>
                <div class="mb-3">
                    <label class="form-label">Password</label>
                    <input type="password" class="form-control" name="password" id="password" placeholder="Enter your password" required>
                    <div class="invalid-feedback" id="passwordError"></div>
                </div>
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <div class="form-check">
                        <input class="form-check-input" type="checkbox" name="rememberMe" id="rememberMe">
                        <label class="form-check-label" for="rememberMe">Remember me</label>
                    </div>
                </div>
                <button type="submit" class="btn btn-success w-100 rounded-pill py-2">Login</button>
            </form>

            <p class="text-center mt-4 mb-0">
                Don't have an account? <a href="${pageContext.request.contextPath}/register.jsp" class="link-success fw-semibold">Register</a>
            </p>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
    <script>
        document.addEventListener('DOMContentLoaded', function () {
            var remembered = document.cookie.split('; ').find(row => row.startsWith('rememberEmail='));
            if (remembered) {
                document.getElementById('email').value = decodeURIComponent(remembered.split('=')[1]);
                document.getElementById('rememberMe').checked = true;
            }
            attachLoginValidation();
        });
    </script>
</body>
</html>
