<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
	
<div class="app-sidebar">
    <ul class="nav flex-column">
        <li class="nav-item">
            <a class="nav-link" href="${pageContext.request.contextPath}/dashboard">
                <i class="fa-solid fa-gauge me-2"></i> Dashboard
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link" href="${pageContext.request.contextPath}/dashboard#recent">
                <i class="fa-solid fa-message me-2"></i> Recent Chats
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link" href="${pageContext.request.contextPath}/dashboard#online">
                <i class="fa-solid fa-users me-2"></i> Online Users
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link" href="${pageContext.request.contextPath}/profile">
                <i class="fa-solid fa-id-card me-2"></i> My Profile
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link text-danger" href="${pageContext.request.contextPath}/logout">
                <i class="fa-solid fa-right-from-bracket me-2"></i> Logout
            </a>
        </li>
    </ul>
</div>
