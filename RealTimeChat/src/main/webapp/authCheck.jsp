<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    
<%@ page import="com.chat.util.SessionUtil" %>

<%--
  Shared auth guard, included at the top of every protected JSP.
  Blocks direct access to a JSP (e.g. typing /dashboard.jsp in the
  address bar) when there is no valid logged-in session, so the
  page can only ever be reached through its owning servlet or with
  an active login.
--%>
<%
    if (!SessionUtil.isLoggedIn(request)) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>
