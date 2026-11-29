<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!DOCTYPE html>
        <html lang="en">
        <c:set var="pageTitle" value="Application Notice — Javac Health Care" scope="request" />
        <%@ include file="/WEB-INF/views/fragments/head.jspf" %>

            <body class="auth-page">
                <div class="auth-card"
                    style="text-align: center; max-width: 500px; background: var(--surface); padding: 40px 32px; border-radius: var(--radius-xl); border: 1px solid var(--border-cool); box-shadow: var(--shadow-md);">
                    <div
                        style="display: flex; align-items: center; justify-content: center; gap: 10px; margin-bottom: 24px;">
                        <img src="${pageContext.request.contextPath}/assets/img/logo.svg" alt="Javac Health Care"
                            width="40" height="40">
                        <span
                            style="font-family: var(--font-heading); font-size: 1.4rem; font-weight: 700; color: var(--blue-800);">Javac
                            Health Care</span>
                    </div>
                    <div style="margin-bottom: 16px;"><svg width="48" height="48" viewBox="0 0 24 24" fill="none"
                            stroke="var(--danger)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path
                                d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z" />
                            <line x1="12" y1="9" x2="12" y2="13" />
                            <line x1="12" y1="17" x2="12.01" y2="17" />
                        </svg></div>
                    <h2 style="margin-bottom: 12px; font-size: 1.35rem;">Clinical Notice</h2>
                    <p style="color: var(--text-muted); font-size: 0.92rem; margin-bottom: 24px; line-height: 1.6;">
                        <c:out
                            value="${not empty errorMessage ? errorMessage : 'The requested action could not be completed.'}" />
                    </p>
                    <div style="display: flex; gap: 12px; justify-content: center;">
                        <button type="button" onclick="history.back()" class="btn btn-secondary">Go Back</button>
                        <a href="${pageContext.request.contextPath}/" class="btn btn-primary">Return to Home</a>
                    </div>
                </div>
            </body>

        </html>