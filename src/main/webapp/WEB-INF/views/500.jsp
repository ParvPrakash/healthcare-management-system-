<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<c:set var="pageTitle" value="Internal Server Error (500) — Javac Health Care" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/head.jspf" %>
<body class="auth-page">
    <div class="auth-card" style="text-align: center; max-width: 520px; background: var(--surface); padding: 40px 32px; border-radius: var(--radius-xl); border: 1px solid var(--border-cool); box-shadow: var(--shadow-md);">
        <div style="display: flex; align-items: center; justify-content: center; gap: 10px; margin-bottom: 24px;">
            <img src="${pageContext.request.contextPath}/assets/img/logo.svg" alt="Javac Health Care" width="40" height="40">
            <span style="font-family: var(--font-heading); font-size: 1.4rem; font-weight: 700; color: var(--blue-800);">Javac Health Care</span>
        </div>
        <div style="font-size: 3.8rem; font-family: var(--font-heading); font-weight: 700; color: var(--danger); margin-bottom: 8px; line-height: 1;">
            500
        </div>
        <h2 style="margin-bottom: 12px; font-size: 1.35rem;">System Service Interrupted</h2>
        <p style="color: var(--text-muted); font-size: 0.92rem; margin-bottom: 24px; line-height: 1.6;">
            An unexpected error occurred during processing. Our automated clinical audit logger has recorded this incident for review.
        </p>

        <c:if test="${not empty errorMessage}">
            <div style="background: var(--surface-soft); border: 1px solid var(--border); padding: 12px; border-radius: var(--radius-sm); font-size: 0.82rem; font-family: monospace; color: var(--danger); margin-bottom: 24px; text-align: left; word-break: break-all;">
                <c:out value="${errorMessage}" />
            </div>
        </c:if>

        <div style="display: flex; gap: 12px; justify-content: center;">
            <button type="button" onclick="history.back()" class="btn btn-secondary">Go Back</button>
            <a href="${pageContext.request.contextPath}/" class="btn btn-primary">Return to Home</a>
        </div>
    </div>
</body>
</html>
