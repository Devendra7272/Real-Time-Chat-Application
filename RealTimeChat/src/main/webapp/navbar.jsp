<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
	
<nav class="navbar navbar-expand-lg app-navbar sticky-top">
    <div class="container-fluid px-4">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">
            <i class="fa-solid fa-comments"></i> RealTimeChat
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNavbar">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="mainNavbar">
            <div class="ms-auto d-flex align-items-center gap-3">
                <div class="input-group search-box">
                    <span class="input-group-text bg-white border-0"><i class="fa-solid fa-magnifying-glass"></i></span>
                    <input type="text" id="globalSearchInput" class="form-control border-0" placeholder="Search users...">
                </div>
                <div class="position-relative">
                    <a href="#" id="notificationBell" class="text-white fs-5">
                        <i class="fa-solid fa-bell"></i>
                        <span id="notificationBadge" class="badge rounded-pill bg-danger notif-badge d-none">0</span>
                    </a>
                </div>
                <div class="dropdown">
                    <a class="d-flex align-items-center text-white text-decoration-none dropdown-toggle" href="#"
                       data-bs-toggle="dropdown">
                        <img src="${pageContext.request.contextPath}${sessionScope.userImage}" class="navbar-avatar me-2" alt="avatar">
                        <span>${sessionScope.userName}</span>
                    </a>
                    <ul class="dropdown-menu dropdown-menu-end">
                        <li><a class="dropdown-item" href="${pageContext.request.contextPath}/profile"><i class="fa-solid fa-user me-2"></i>Profile</a></li>
                        <li><hr class="dropdown-divider"></li>
                        <li><a class="dropdown-item text-danger" href="${pageContext.request.contextPath}/logout"><i class="fa-solid fa-right-from-bracket me-2"></i>Logout</a></li>
                    </ul>
                </div>
            </div>
        </div>
    </div>
</nav>
<div id="globalSearchResults" class="search-results-dropdown d-none"></div>