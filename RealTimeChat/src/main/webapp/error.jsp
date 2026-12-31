<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
	
	<%@ page isErrorPage="true" %> 
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Something went wrong | RealTimeChat</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body class="error-body">
    <div class="error-wrapper text-center">
        <h1 class="display-1 fw-bold text-danger">Oops!</h1>
        <p class="fs-5">An unexpected error occurred while processing your request.</p>
        <p class="text-muted small">Please try again, or contact support if the problem persists.</p>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-success rounded-pill px-4 mt-3">Go to Dashboard</a>
    </div>
</body>
</html>
