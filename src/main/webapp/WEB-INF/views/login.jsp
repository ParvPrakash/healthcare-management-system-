<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<c:set var="pageTitle" value="Sign In — Javac Health Care" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/head.jspf" %>
<body class="auth-page">

    <div class="auth-split-wrapper">
        <!-- Left Panel: Hospital Brand & Trust -->
        <div class="auth-panel-brand">
            <div>
                <a href="${pageContext.request.contextPath}/" class="auth-brand-head">
                    <img src="${pageContext.request.contextPath}/assets/img/logo.svg" alt="Javac Health Care" width="56" height="56" class="auth-brand-logo-img">
                    <div>
                        <div class="auth-brand-title">Javac Health Care</div>
                        <div class="auth-brand-sub">Hospital &amp; Clinics</div>
                    </div>
                </a>

                <div class="auth-brand-copy">
                    <h3>Clinical care you can trust</h3>
                    <p>Access your health records, view lab reports, communicate with your medical specialists, and manage your OPD appointments seamlessly.</p>
                </div>
            </div>

            <!-- Trust features in left panel -->
            <div class="auth-trust-list">
                <div class="auth-trust-item">
                    <div class="auth-trust-icon">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>
                    </div>
                    <div>
                        <div class="auth-trust-label">NABH Accredited Facility</div>
                        <div class="auth-trust-desc">Certified clinical standards &amp; patient safety</div>
                    </div>
                </div>
                <div class="auth-trust-item">
                    <div class="auth-trust-icon">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                    </div>
                    <div>
                        <div class="auth-trust-label">Confidential &amp; Encrypted</div>
                        <div class="auth-trust-desc">ABDM &amp; HIPAA-compliant digital records</div>
                    </div>
                </div>
                <div class="auth-trust-item">
                    <div class="auth-trust-icon">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
                    </div>
                    <div>
                        <div class="auth-trust-label">Direct OPD Scheduling</div>
                        <div class="auth-trust-desc">Real-time availability with verified specialists</div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Right Panel: White Form -->
        <div class="auth-panel-form">
            <h1 class="auth-form-title">Sign In</h1>
            <p class="auth-form-sub">Sign in to access your clinic portal</p>

            <c:if test="${not empty errorMessage}">
                <div class="toast toast-error" style="position: static; margin-bottom: 20px; width: 100%; animation: none;">
                    <span class="toast-icon">✕</span>
                    <span class="toast-msg"><c:out value="${errorMessage}" /></span>
                </div>
            </c:if>

            <c:if test="${param.loggedOut == 'true'}">
                <div class="toast toast-info" style="position: static; margin-bottom: 20px; width: 100%; animation: none;">
                    <span class="toast-icon">ℹ</span>
                    <span class="toast-msg">You have been logged out securely.</span>
                </div>
            </c:if>

            <c:if test="${param.welcome == 'true'}">
                <div class="toast toast-success" style="position: static; margin-bottom: 20px; width: 100%; animation: none;">
                    <span class="toast-icon">✓</span>
                    <span class="toast-msg">Registration completed! Please sign in.</span>
                </div>
            </c:if>

            <!-- Quick Fill Demo Accounts -->
            <div style="margin-bottom: 20px;">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
                    <span style="font-size: 0.74rem; font-weight: 700; color: var(--blue-700); letter-spacing: 0.04em;">
                        Quick Demo Credentials:
                    </span>
                    <span style="font-size: 0.72rem; color: var(--text-muted);">Click to auto-fill</span>
                </div>
                <div class="auth-demo-grid">
                    <button type="button" class="auth-demo-btn" onclick="fillDemo('admin@carefirst.com', 'Admin@123')">
                        <strong>Admin</strong><br>
                        <span style="font-size:0.72rem; color:var(--text-muted);">admin@carefirst.com</span><br>
                        <span style="font-size:0.68rem; color:var(--blue-600); font-weight:600;">Admin@123</span>
                    </button>
                    <button type="button" class="auth-demo-btn" onclick="fillDemo('doctor.sarah@carefirst.com', 'Doctor@123')">
                        <strong>Doctor</strong><br>
                        <span style="font-size:0.72rem; color:var(--text-muted);">doctor.sarah@carefirst.com</span><br>
                        <span style="font-size:0.68rem; color:var(--blue-600); font-weight:600;">Doctor@123</span>
                    </button>
                    <button type="button" class="auth-demo-btn" onclick="fillDemo('john.doe@example.com', 'Patient@123')">
                        <strong>Patient</strong><br>
                        <span style="font-size:0.72rem; color:var(--text-muted);">john.doe@example.com</span><br>
                        <span style="font-size:0.68rem; color:var(--blue-600); font-weight:600;">Patient@123</span>
                    </button>
                </div>
            </div>

            <form action="${pageContext.request.contextPath}/login" method="post" id="loginForm">
                <input type="hidden" name="csrfToken" value="${csrfToken}">

                <div class="form-group">
                    <label class="form-label" for="loginEmail">Email Address</label>
                    <input type="email" id="loginEmail" name="email" class="form-control" placeholder="name@carefirst.com" value="${email}" required autocomplete="email">
                </div>

                <div class="form-group">
                    <div style="display: flex; justify-content: space-between; align-items: center;">
                        <label class="form-label" for="loginPassword">Password</label>
                    </div>
                    <input type="password" id="loginPassword" name="password" class="form-control" placeholder="••••••••" required autocomplete="current-password">
                </div>

                <button type="submit" class="btn btn-primary" style="width: 100%; margin-top: 10px; padding: 12px;">
                    Sign In
                </button>
            </form>

            <div style="text-align: center; margin-top: 24px; font-size: 0.88rem; color: var(--text-muted);">
                Don't have an account? <a href="${pageContext.request.contextPath}/register" style="color: var(--blue-700); font-weight: 600; text-decoration: none;">Register as Patient</a>
            </div>
            <div style="text-align: center; margin-top: 12px; font-size: 0.82rem;">
                <a href="${pageContext.request.contextPath}/" style="color: var(--text-muted); text-decoration: none;">Back to Home</a>
            </div>
        </div>
    </div>

    <script>
        function fillDemo(email, pass) {
            document.getElementById('loginEmail').value = email;
            document.getElementById('loginPassword').value = pass;
        }
    </script>

    <%@ include file="/WEB-INF/views/fragments/toast.jspf" %>
</body>
</html>
