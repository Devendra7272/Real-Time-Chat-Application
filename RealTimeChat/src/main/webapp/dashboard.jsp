<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%@ include file="authCheck.jsp" %>	
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard | RealTimeChat</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/dashboard.css" rel="stylesheet">
</head>
<body>
    <c:set var="userName" value="${sessionScope.userName}" scope="request"/>
    <c:set var="userImage" value="${sessionScope.userImage}" scope="request"/>
    <jsp:include page="navbar.jsp"/>

    <div class="app-layout">
        <jsp:include page="sidebar.jsp"/>

        <main class="app-main">
            <div class="welcome-banner animate-fade-in">
                <h4 class="fw-bold mb-1">Welcome back, ${currentUser.fullName}! 👋</h4>
                <p class="mb-0 text-muted">Here's what's happening in your conversations today.</p>
            </div>

            <div class="row g-4 mt-1">
                <!-- Recent Chats -->
                <div class="col-lg-4" id="recent">
                    <div class="card dashboard-card">
                        <div class="card-header"><i class="fa-solid fa-clock-rotate-left me-2"></i>Recent Chats</div>
                        <div class="card-body p-0">
                            <ul class="list-group list-group-flush">
                                <c:forEach var="chat" items="${recentChats}">
                                    <a href="${pageContext.request.contextPath}/chat?userId=${chat.senderId == currentUser.id ? chat.receiverId : chat.senderId}"
                                       class="list-group-item list-group-item-action d-flex align-items-center gap-3">
                                        <img src="${pageContext.request.contextPath}${chat.senderImage}" class="chat-avatar-sm">
                                        <div class="flex-grow-1">
                                            <div class="fw-semibold">${chat.senderName}</div>
                                            <small class="text-muted">${chat.message}</small>
                                        </div>
                                    </a>
                                </c:forEach>
                                <c:if test="${empty recentChats}">
                                    <li class="list-group-item text-muted text-center py-4">No recent conversations yet.</li>
                                </c:if>
                            </ul>
                        </div>
                    </div>
                </div>

                <!-- Online / Offline Users -->
                <div class="col-lg-8" id="online">
                    <div class="card dashboard-card">
                        <div class="card-header d-flex justify-content-between align-items-center">
                            <span><i class="fa-solid fa-users me-2"></i>All Users</span>
                            <input type="text" id="userFilterInput" class="form-control form-control-sm w-auto" placeholder="Filter users...">
                        </div>
                        <div class="card-body">
                            <div class="row g-3" id="userGrid">
                                <c:forEach var="user" items="${allUsers}">
                                    <div class="col-md-6 user-card-wrapper" data-name="${fn:toLowerCase(user.fullName)}">
                                        <a href="${pageContext.request.contextPath}/chat?userId=${user.id}" class="user-card text-decoration-none">
                                            <div class="position-relative">
                                                <img src="${pageContext.request.contextPath}${user.profileImage}" class="chat-avatar-md">
                                                <span class="status-dot ${user.status == 'ONLINE' ? 'online' : 'offline'}"></span>
                                            </div>
                                            <div class="ms-3">
                                                <div class="fw-semibold text-dark">${user.fullName}</div>
                                                <small class="${user.status == 'ONLINE' ? 'text-success' : 'text-muted'}">
                                                    ${user.status == 'ONLINE' ? '🟢 Online' : '⚪ Offline'}
                                                </small>
                                            </div>
                                        </a>
                                    </div>
                                </c:forEach>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>

    <jsp:include page="footer.jsp"/>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>const CONTEXT_PATH = "${pageContext.request.contextPath}";</script>
    <script src="${pageContext.request.contextPath}/js/search.js"></script>
    <script src="${pageContext.request.contextPath}/js/notification.js"></script>
    <script>
        document.getElementById('userFilterInput').addEventListener('input', function (e) {
            const term = e.target.value.toLowerCase();
            document.querySelectorAll('.user-card-wrapper').forEach(card => {
                card.style.display = card.dataset.name.includes(term) ? '' : 'none';
            });
        });
    </script>
</body>
</html>
