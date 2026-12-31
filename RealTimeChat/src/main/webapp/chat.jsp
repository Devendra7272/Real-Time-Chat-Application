<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>

<%@ include file="authCheck.jsp"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Chat with ${otherUser.fullName} | RealTimeChat</title>
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
	rel="stylesheet">
<link
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css"
	rel="stylesheet">
<link href="${pageContext.request.contextPath}/css/style.css"
	rel="stylesheet">
<link href="${pageContext.request.contextPath}/css/chat.css"
	rel="stylesheet">
</head>
<body>
	<jsp:include page="navbar.jsp" />

	<div class="app-layout">
		<jsp:include page="sidebar.jsp" />

		<main class="app-main p-0">
			<div class="chat-window">
				<!-- Chat Header -->
				<div class="chat-header">
					<a href="${pageContext.request.contextPath}/dashboard"
						class="back-btn d-lg-none"> <i class="fa-solid fa-arrow-left"></i>
					</a> <img
						src="${pageContext.request.contextPath}${otherUser.profileImage}"
						class="chat-avatar-md">
					<div class="ms-3 flex-grow-1">
						<div class="fw-bold">${otherUser.fullName}</div>
						<small id="statusText"
							class="${otherUser.status == 'ONLINE' ? 'text-success' : 'text-white-50'}">
							<span id="typingIndicator" class="d-none">typing...</span> <span
							id="statusLabel">${otherUser.status == 'ONLINE' ? '🟢 Online' : '⚪ Offline'}</span>
						</small>
					</div>
					<div class="input-group message-search-box d-none d-md-flex">
						<input type="text" id="messageSearchInput"
							class="form-control form-control-sm"
							placeholder="Search messages..."> <span
							class="input-group-text"><i
							class="fa-solid fa-magnifying-glass"></i></span>
					</div>
				</div>

				<!-- Messages -->
				<div class="chat-body" id="chatBody">
					<c:forEach var="msg" items="${history}">
						<div
							class="message-row ${msg.senderId == currentUser.id ? 'sent' : 'received'}"
							data-message-id="${msg.id}">
							<div class="message-bubble">
								<c:if test="${not empty msg.filePath}">
									<a href="${pageContext.request.contextPath}${msg.filePath}"
										target="_blank" class="d-block mb-1 file-attachment"> <i
										class="fa-solid fa-paperclip me-1"></i>Attachment
									</a>
								</c:if>
								<span class="message-text">${msg.message}</span>
								<div class="message-meta">
									<c:if test="${msg.edited}">
										<span class="edited-tag">edited</span>
									</c:if>
									<span class="message-time">${msg.formattedTime}</span>
									<c:if test="${msg.senderId == currentUser.id}">
										<span class="msg-actions ms-2"> <i
											class="fa-solid fa-pen edit-msg-btn" title="Edit"></i> <i
											class="fa-solid fa-trash delete-msg-btn" title="Delete"></i>
										</span>
									</c:if>
								</div>
							</div>
						</div>
					</c:forEach>
				</div>

				<!-- Composer -->
				<div class="chat-footer">
					<button class="icon-btn" id="emojiBtn">
						<i class="fa-regular fa-face-smile"></i>
					</button>
					<div id="emojiPicker" class="emoji-picker d-none"></div>
					<button class="icon-btn" id="attachBtn">
						<i class="fa-solid fa-paperclip"></i>
					</button>
					<input type="file" id="fileInput" class="d-none"
						accept=".jpg,.jpeg,.png,.gif,.pdf,.doc,.docx,.txt,.xlsx,.pptx">
					<input type="text" id="messageInput" class="form-control"
						placeholder="Type a message...">
					<button class="icon-btn send-btn" id="sendBtn">
						<i class="fa-solid fa-paper-plane"></i>
					</button>
				</div>
			</div>
		</main>
	</div>

	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
	
	<script>
    const CONTEXT_PATH = "${pageContext.request.contextPath}";
    const CURRENT_USER_ID = ${currentUser.id};
    const OTHER_USER_ID = ${otherUser.id};
	</script>
	
	<script src="${pageContext.request.contextPath}/js/typing.js"></script>
	<script src="${pageContext.request.contextPath}/js/search.js"></script>
	<script src="${pageContext.request.contextPath}/js/chat.js"></script>
</body>
</html>
