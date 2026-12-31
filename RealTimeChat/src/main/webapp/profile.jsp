<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%@ include file="authCheck.jsp" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Profile | RealTimeChat</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/dashboard.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="navbar.jsp"/>

    <div class="app-layout">
        <jsp:include page="sidebar.jsp"/>

        <main class="app-main">
            <div class="card dashboard-card mx-auto profile-card animate-fade-in">
                <div class="card-body text-center">
                    <div class="position-relative d-inline-block">
                        <img src="${pageContext.request.contextPath}${currentUser.profileImage}" class="profile-avatar" id="profilePreview">
                        <label for="profileImageInput" class="avatar-edit-btn">
                            <i class="fa-solid fa-camera"></i>
                        </label>
                        <input type="file" id="profileImageInput" class="d-none" accept=".jpg,.jpeg,.png,.gif">
                    </div>

                    <% if (request.getAttribute("error") != null) { %>
                        <div class="alert alert-danger mt-3 py-2"><%= request.getAttribute("error") %></div>
                    <% } %>

                    <form id="profileForm" action="${pageContext.request.contextPath}/profile" method="post" class="mt-4 text-start">
                        <div class="mb-3">
                            <label class="form-label">Full Name</label>
                            <input type="text" class="form-control" name="fullName" value="${currentUser.fullName}" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Email</label>
                            <input type="email" class="form-control" value="${currentUser.email}" disabled>
                            <small class="text-muted">Email cannot be changed.</small>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Status</label>
                            <input type="text" class="form-control" value="${currentUser.status}" disabled>
                        </div>
                        <button type="submit" class="btn btn-success rounded-pill w-100">Save Changes</button>
                    </form>
                </div>
            </div>
        </main>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>const CONTEXT_PATH = "${pageContext.request.contextPath}";</script>
    <script>
        document.getElementById('profileImageInput').addEventListener('change', function (e) {
            const file = e.target.files[0];
            if (!file) return;
            const formData = new FormData();
            formData.append('file', file);
            formData.append('type', 'profile');
            fetch(CONTEXT_PATH + '/upload', { method: 'POST', body: formData })
                .then(res => res.json())
                .then(data => {
                    if (data.success) {
                        document.getElementById('profilePreview').src = CONTEXT_PATH + data.path;
                    } else {
                        alert(data.error || 'Upload failed.');
                    }
                });
        });
    </script>
</body>
</html>
