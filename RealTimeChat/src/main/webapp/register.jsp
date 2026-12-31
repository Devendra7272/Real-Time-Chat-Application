<%@  page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
	
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register | RealTimeChat</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/login.css" rel="stylesheet">
</head>
<body class="auth-body">
    <div class="auth-wrapper">
        <div class="auth-card animate-fade-in">
            <div class="text-center mb-4">
                <i class="fa-solid fa-user-plus auth-logo"></i>
                <h3 class="fw-bold mt-2">Create Account</h3>
                <p class="text-muted">Join RealTimeChat in seconds</p>
            </div>

            <% if (request.getAttribute("error") != null) { %>
                <div class="alert alert-danger py-2"><%= request.getAttribute("error") %></div>
            <% } %>

            <form id="registerForm" action="${pageContext.request.contextPath}/register" method="post" novalidate>
                <div class="mb-3">
                    <label class="form-label">Full Name</label>
                    <input type="text" class="form-control" name="fullName" id="fullName" placeholder="John Doe" required>
                    <div class="invalid-feedback" id="fullNameError"></div>
                </div>
                <div class="mb-3">
                    <label class="form-label">Email address</label>
                    <input type="email" class="form-control" name="email" id="email" placeholder="you@example.com" required>
                    <div class="invalid-feedback" id="emailError"></div>
                </div>
                <div class="mb-3">
                    <label class="form-label">Password</label>
                    <input type="password" class="form-control" name="password" id="password" placeholder="At least 8 characters" required>
                    <div class="invalid-feedback" id="passwordError"></div>
                    <small class="text-muted">Must include uppercase, lowercase, a number and a special character.</small>
                </div>
                <div class="mb-3">
                    <label class="form-label">Confirm Password</label>
                    <input type="password" class="form-control" name="confirmPassword" id="confirmPassword" placeholder="Re-enter password" required>
                    <div class="invalid-feedback" id="confirmPasswordError"></div>
                </div>
                <button type="submit" class="btn btn-success w-100 rounded-pill py-2">Register</button>
            </form>

            <p class="text-center mt-4 mb-0">
                Already have an account? <a href="${pageContext.request.contextPath}/login.jsp" class="link-success fw-semibold">Login</a>
            </p>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
    <script>
        document.addEventListener('DOMContentLoaded', attachRegisterValidation);
    </script>
</body>
</html>
