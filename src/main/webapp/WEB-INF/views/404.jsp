<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<c:set var="pageTitle" value="Page Not Found (404) — Javac Health Care" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/head.jspf" %>
<body class="auth-page">
    <div class="auth-card" style="text-align: center; max-width: 480px; background: var(--surface); padding: 40px 32px; border-radius: var(--radius-xl); border: 1px solid var(--border-cool); box-shadow: var(--shadow-md);">
        <div style="display: flex; align-items: center; justify-content: center; gap: 10px; margin-bottom: 24px;">
            <img src="${pageContext.request.contextPath}/assets/img/logo.svg" alt="Javac Health Care" width="40" height="40">
            <span style="font-family: var(--font-heading); font-size: 1.4rem; font-weight: 700; color: var(--blue-800);">Javac Health Care</span>
        </div>
        <div style="font-size: 3.8rem; font-family: var(--font-heading); font-weight: 700; color: var(--peach-600); margin-bottom: 8px; line-height: 1;">
            404
        </div>
        <h2 style="margin-bottom: 12px; font-size: 1.35rem;">Page Not Found</h2>
        <p style="color: var(--text-muted); font-size: 0.92rem; margin-bottom: 28px; line-height: 1.6;">
            The clinical record, appointment link, or page you requested cannot be found or has been relocated.
        </p>
        <div style="display: flex; gap: 12px; justify-content: center;">
            <a href="${pageContext.request.contextPath}/" class="btn btn-secondary">Home Page</a>
            <c:if test="${not empty sessionScope.USER}">
                <a href="${pageContext.request.contextPath}${sessionScope.USER.dashboardPath}" class="btn btn-primary">My Dashboard</a>
            </c:if>
        </div>
    </div>
</body>
</html>
