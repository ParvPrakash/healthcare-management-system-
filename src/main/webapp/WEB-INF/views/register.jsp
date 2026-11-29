<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<c:set var="pageTitle" value="Register Patient — Javac Health Care" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/head.jspf" %>
<body class="auth-page">

    <div class="auth-split-wrapper" style="max-width: 1040px;">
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
                    <h3>New Patient Registration</h3>
                    <p>Create your Javac Health Care patient record to schedule consultations with senior specialists, manage prescriptions, and access verified hospital test reports online.</p>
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
        <div class="auth-panel-form" style="flex: 1.35;">
            <h1 class="auth-form-title">Create Account</h1>
            <p class="auth-form-sub">Enter your details to register as a new patient</p>

            <c:if test="${not empty errorMessage}">
                <div class="toast toast-error" style="position: static; margin-bottom: 20px; width: 100%; animation: none;">
                    <span class="toast-icon">✕</span>
                    <span class="toast-msg"><c:out value="${errorMessage}" /></span>
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/register" method="post" id="registerForm">
                <input type="hidden" name="csrfToken" value="${csrfToken}">

                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px;">
                    <div class="form-group">
                        <label class="form-label" for="regName">Full Legal Name *</label>
                        <input type="text" id="regName" name="name" class="form-control" placeholder="e.g. Eleanor Vance" value="${patient.name}" required>
                        <c:if test="${not empty fieldErrors.name}">
                            <span class="form-error-msg">${fieldErrors.name}</span>
                        </c:if>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="regEmail">Email Address *</label>
                        <input type="email" id="regEmail" name="email" class="form-control" placeholder="eleanor@example.com" value="${patient.email}" required>
                        <c:if test="${not empty fieldErrors.email}">
                            <span class="form-error-msg">${fieldErrors.email}</span>
                        </c:if>
                    </div>
                </div>

                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px;">
                    <div class="form-group">
                        <label class="form-label" for="regPassword">Password *</label>
                        <input type="password" id="regPassword" name="password" class="form-control" placeholder="Min 6 characters" required>
                        <c:if test="${not empty fieldErrors.password}">
                            <span class="form-error-msg">${fieldErrors.password}</span>
                        </c:if>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="regPhone">Phone Number *</label>
                        <input type="tel" id="regPhone" name="phone" class="form-control" placeholder="+91 98765 43210" value="${patient.phone}" required>
                        <c:if test="${not empty fieldErrors.phone}">
                            <span class="form-error-msg">${fieldErrors.phone}</span>
                        </c:if>
                    </div>
                </div>

                <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 16px;">
                    <div class="form-group">
                        <label class="form-label" for="regAge">Age</label>
                        <input type="number" id="regAge" name="age" class="form-control" min="0" max="130" placeholder="e.g. 32" value="${patient.age}">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="regGender">Gender</label>
                        <select id="regGender" name="gender" class="form-control">
                            <option value="FEMALE" ${patient.gender == 'FEMALE' ? 'selected' : ''}>Female</option>
                            <option value="MALE" ${patient.gender == 'MALE' ? 'selected' : ''}>Male</option>
                            <option value="OTHER" ${patient.gender == 'OTHER' ? 'selected' : ''}>Other</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="regBlood">Blood Group</label>
                        <select id="regBlood" name="bloodGroup" class="form-control">
                            <option value="">Unknown</option>
                            <option value="A+" ${patient.bloodGroup == 'A+' ? 'selected' : ''}>A+</option>
                            <option value="A-" ${patient.bloodGroup == 'A-' ? 'selected' : ''}>A-</option>
                            <option value="B+" ${patient.bloodGroup == 'B+' ? 'selected' : ''}>B+</option>
                            <option value="B-" ${patient.bloodGroup == 'B-' ? 'selected' : ''}>B-</option>
                            <option value="AB+" ${patient.bloodGroup == 'AB+' ? 'selected' : ''}>AB+</option>
                            <option value="AB-" ${patient.bloodGroup == 'AB-' ? 'selected' : ''}>AB-</option>
                            <option value="O+" ${patient.bloodGroup == 'O+' ? 'selected' : ''}>O+</option>
                            <option value="O-" ${patient.bloodGroup == 'O-' ? 'selected' : ''}>O-</option>
                        </select>
                    </div>
                </div>

                <div class="form-group">
                    <label class="form-label" for="regAddress">Residential Address</label>
                    <input type="text" id="regAddress" name="address" class="form-control" placeholder="123 Blossom Way, Bengaluru, KA 560001" value="${patient.address}">
                </div>

                <div class="form-group">
                    <label class="form-label" for="regEmergency">Emergency Contact (Name &amp; Phone)</label>
                    <input type="text" id="regEmergency" name="emergencyContact" class="form-control" placeholder="e.g. Arthur Vance (+91 98765 00000)" value="${patient.emergencyContact}">
                </div>

                <button type="submit" class="btn btn-primary" style="width: 100%; margin-top: 10px; padding: 12px;">
                    Complete Registration
                </button>
            </form>

            <div style="text-align: center; margin-top: 24px; font-size: 0.88rem; color: var(--text-muted);">
                Already have an account? <a href="${pageContext.request.contextPath}/login" style="color: var(--blue-700); font-weight: 600; text-decoration: none;">Sign In</a>
            </div>
            <div style="text-align: center; margin-top: 12px; font-size: 0.82rem;">
                <a href="${pageContext.request.contextPath}/" style="color: var(--text-muted); text-decoration: none;">Back to Home</a>
            </div>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/fragments/toast.jspf" %>
</body>
</html>
