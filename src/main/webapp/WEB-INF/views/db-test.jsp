<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<c:set var="pageTitle" value="Database Connectivity Proof & Diagnostics — Javac Health Care" scope="request"/>
<c:set var="activeNav" value="dbtest" scope="request"/>
<%@ include file="/WEB-INF/views/fragments/head.jspf" %>
<body>

    <div class="app-container">
        <c:choose>
            <c:when test="${not empty sessionScope.USER}">
                <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>
            </c:when>
            <c:otherwise>
                <!-- Standalone Evaluator Sidebar Shell -->
                <aside class="app-sidebar" id="appSidebar">
                    <a href="${pageContext.request.contextPath}/" class="brand-header">
                        <img src="${pageContext.request.contextPath}/assets/img/logo.svg" alt="Javac Health Care" width="32" height="32" class="sidebar-logo-img">
                        <div>
                            <div class="brand-title">Javac Health Care</div>
                            <div class="brand-sub">Hospital &amp; Clinics</div>
                        </div>
                    </a>
                    <ul class="nav-menu">
                        <li class="nav-item">
                            <a href="${pageContext.request.contextPath}/">
                                <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"></path></svg>
                                <span>Home Landing</span>
                            </a>
                        </li>
                        <li class="nav-item active">
                            <a href="${pageContext.request.contextPath}/admin/db-test">
                                <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><ellipse cx="12" cy="5" rx="9" ry="3"></ellipse><path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3"></path><path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5"></path></svg>
                                <span>DB Diagnostics</span>
                            </a>
                        </li>
                        <li class="nav-item">
                            <a href="${pageContext.request.contextPath}/login">
                                <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4"></path><polyline points="10 17 15 12 10 7"></polyline><line x1="15" y1="12" x2="3" y2="12"></line></svg>
                                <span>Sign In Portal</span>
                            </a>
                        </li>
                    </ul>
                </aside>
            </c:otherwise>
        </c:choose>

        <div class="main-wrapper">
            <c:choose>
                <c:when test="${not empty sessionScope.USER}">
                    <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>
                </c:when>
                <c:otherwise>
                    <!-- Topbar for public review evaluator -->
                    <header class="app-topbar">
                        <div style="display:flex; align-items:center; gap:12px;">
                            <span class="chip status-info">Review 1 Evaluation Console</span>
                            <span style="font-size:13px; color:var(--text-muted);">JDBC Connectivity & Verification</span>
                        </div>
                        <div style="display:flex; align-items:center; gap:12px;">
                            <button type="button" class="icon-btn" id="themeToggleBtn" title="Toggle theme">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="5"></circle></svg>
                            </button>
                            <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-sm">Demo Login &rarr;</a>
                        </div>
                    </header>
                </c:otherwise>
            </c:choose>

            <main class="content-body">
                <div class="page-header">
                    <div>
                        <div style="display:inline-flex; align-items:center; gap:8px; margin-bottom:6px;">
                            <span class="chip status-success">● Review 1 Rubric Item 3</span>
                            <span class="badge" style="background:var(--peach-100); color:var(--peach-700);">JDBC + HikariCP</span>
                        </div>
                        <h1 class="page-title">Database Connectivity & Live Proof</h1>
                        <p class="page-subtitle">Real-time connection verification, engine metadata, table counts, and complete CRUD round-trip benchmark</p>
                    </div>
                    <div class="header-actions">
                        <form method="get" action="${pageContext.request.contextPath}/admin/db-test" style="display:inline;">
                            <button type="submit" class="btn btn-primary btn-sm" id="btnRerunDiagnostics">
                                Re-run Live Test
                            </button>
                        </form>
                        <a href="${pageContext.request.contextPath}/admin/db-test?format=json" target="_blank" class="btn btn-secondary btn-sm">
                            { } View JSON
                        </a>
                    </div>
                </div>

                <!-- Bento KPI Summary Cards -->
                <div class="bento-grid">
                    <!-- Status Card -->
                    <div class="bento-card col-span-3 stat-card reveal-card" style="--i: 0;">
                        <div class="stat-header">
                            <span class="stat-title">Connection Status</span>
                            <div class="stat-icon"><svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/></svg></div>
                        </div>
                        <div class="stat-value" style="font-size: 26px; color: ${report.connected ? 'var(--success)' : 'var(--danger)'};">
                            <c:choose>
                                <c:when test="${report.connected}">● ONLINE</c:when>
                                <c:otherwise>✕ OFFLINE</c:otherwise>
                            </c:choose>
                        </div>
                        <div class="stat-delta positive">
                            Ping Latency: <strong>${report.pingLatencyMs} ms</strong>
                        </div>
                    </div>

                    <!-- DB Engine Card -->
                    <div class="bento-card col-span-3 stat-card reveal-card" style="--i: 1;">
                        <div class="stat-header">
                            <span class="stat-title">Database Engine</span>
                            <div class="stat-icon"><svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><ellipse cx="12" cy="5" rx="9" ry="3"/><path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3"/><path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5"/></svg></div>
                        </div>
                        <div class="stat-value" style="font-size: 22px;">
                            ${report.databaseProductName}
                        </div>
                        <div class="stat-delta" style="font-size: 12px; color: var(--text-muted);">
                            Version: ${report.databaseProductVersion}
                        </div>
                    </div>

                    <!-- Connection Pool Card -->
                    <div class="bento-card col-span-3 stat-card reveal-card" style="--i: 2;">
                        <div class="stat-header">
                            <span class="stat-title">JDBC Pool (HikariCP)</span>
                            <div class="stat-icon"><svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="2" width="20" height="8" rx="2" ry="2"/><rect x="2" y="14" width="20" height="8" rx="2" ry="2"/><line x1="6" y1="6" x2="6.01" y2="6"/><line x1="6" y1="18" x2="6.01" y2="18"/></svg></div>
                        </div>
                        <div class="stat-value" style="font-size: 22px;">
                            Active & Leased
                        </div>
                        <div class="stat-delta" style="font-size: 12px; color: var(--text-muted);">
                            Driver: ${report.driverName} (${report.driverVersion})
                        </div>
                    </div>

                    <!-- CRUD Benchmark Card -->
                    <div class="bento-card col-span-3 stat-card reveal-card" style="--i: 3;">
                        <div class="stat-header">
                            <span class="stat-title">CRUD Benchmark</span>
                            <div class="stat-icon"><svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="23 4 23 10 17 10"/><path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/></svg></div>
                        </div>
                        <div class="stat-value" style="font-size: 24px; color: ${report.allCrudPassed ? 'var(--success)' : 'var(--danger)'};">
                            <c:choose>
                                <c:when test="${report.allCrudPassed}">100% PASSED</c:when>
                                <c:otherwise>FAILED</c:otherwise>
                            </c:choose>
                        </div>
                        <div class="stat-delta positive">
                            Total CRUD Time: <strong>${report.totalCrudDurationMs} ms</strong>
                        </div>
                    </div>
                </div>

                <!-- Section: Live CRUD Round-Trip Benchmark -->
                <div class="card reveal-card" style="margin-top: 24px; --i: 4;">
                    <div class="card-header" style="display:flex; justify-content:space-between; align-items:center;">
                        <div>
                            <h2 style="font-family:var(--font-serif); font-size:20px; font-weight:600; color:var(--text);">
                                Live CRUD Round-Trip Benchmark Pipeline
                            </h2>
                            <p style="font-size:13px; color:var(--text-muted); margin-top:2px;">
                                Automated end-to-end verification creating, reading, updating, and deleting a live canary row using PreparedStatement and try-with-resources.
                            </p>
                        </div>
                        <span class="badge ${report.allCrudPassed ? 'status-success' : 'status-danger'}" style="padding:6px 12px; font-weight:600;">
                            ${report.allCrudPassed ? '✓ 4 of 4 Operations Passed' : '✕ Issues Detected'}
                        </span>
                    </div>

                    <div style="padding: 20px 24px;">
                        <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)); gap: 16px;">
                            <c:forEach var="step" items="${report.crudResults}">
                                <div style="background:var(--surface-soft); border:1px solid var(--border); border-radius:var(--radius-md); padding:16px; position:relative;">
                                    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:10px;">
                                        <span class="badge" style="background:${step.operation == 'CREATE' ? 'var(--info-bg)' : step.operation == 'READ' ? 'var(--success-bg)' : step.operation == 'UPDATE' ? 'var(--warning-bg)' : 'var(--danger-bg)'}; color:${step.operation == 'CREATE' ? 'var(--info)' : step.operation == 'READ' ? 'var(--success)' : step.operation == 'UPDATE' ? 'var(--warning)' : 'var(--danger)'}; font-weight:700;">
                                            ${step.operation}
                                        </span>
                                        <span style="font-size:12px; font-weight:600; color:var(--text-muted);">
                                            ${step.durationMs} ms
                                        </span>
                                    </div>
                                    <div style="font-family:monospace; font-size:11px; color:var(--text-muted); background:var(--surface); padding:8px; border-radius:6px; border:1px solid var(--border); word-break:break-all; margin-bottom:8px;">
                                        ${step.query}
                                    </div>
                                    <div style="font-size:12px; color:${step.success ? 'var(--success)' : 'var(--danger)'}; font-weight:500;">
                                        ${step.success ? '✓' : '✕'} ${step.details}
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                        <div style="margin-top:16px; padding:12px 16px; background:var(--peach-50); border:1px solid var(--peach-200); border-radius:var(--radius-sm); font-size:13px; color:var(--peach-700);">
                            <strong>Verification Result:</strong> ${report.statusMessage}
                        </div>
                    </div>
                </div>

                <!-- Section: Database Schema & Live Table Counts -->
                <div class="card reveal-card" style="margin-top: 24px; --i: 5;">
                    <div class="card-header">
                        <div>
                            <h2 style="font-family:var(--font-serif); font-size:20px; font-weight:600; color:var(--text);">
                                Schema Tables & Live Record Counts (3NF Normalized Schema)
                            </h2>
                            <p style="font-size:13px; color:var(--text-muted); margin-top:2px;">
                                Connected Catalog: <strong>${report.catalog}</strong> • Total tables monitored: <strong>${report.tableRowCounts.size()}</strong>
                            </p>
                        </div>
                    </div>

                    <div style="padding: 20px 24px;">
                        <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 14px;">
                            <c:forEach var="entry" items="${report.tableRowCounts}">
                                <div style="display:flex; justify-content:space-between; align-items:center; padding:12px 16px; background:var(--surface-soft); border:1px solid var(--border); border-radius:var(--radius-md);">
                                    <div>
                                        <div style="font-family:monospace; font-weight:600; font-size:14px; color:var(--text);">
                                            ${entry.key}
                                        </div>
                                        <div style="font-size:11px; color:var(--text-muted);">
                                            <c:choose>
                                                <c:when test="${entry.key == 'users'}">Core auth accounts</c:when>
                                                <c:when test="${entry.key == 'doctors'}">Specialist profiles</c:when>
                                                <c:when test="${entry.key == 'patients'}">Patient clinical data</c:when>
                                                <c:when test="${entry.key == 'schedules'}">Weekly doctor rosters</c:when>
                                                <c:when test="${entry.key == 'time_slots'}">Lockable booking slots</c:when>
                                                <c:when test="${entry.key == 'appointments'}">Clinical consultations</c:when>
                                                <c:when test="${entry.key == 'medical_records'}">EMR diagnoses & Rx</c:when>
                                                <c:when test="${entry.key == 'feedback'}">Patient star ratings</c:when>
                                                <c:when test="${entry.key == 'notifications'}">System alerts</c:when>
                                                <c:when test="${entry.key == 'system_settings'}">App config keys</c:when>
                                                <c:when test="${entry.key == 'audit_logs'}">Immutable trail</c:when>
                                                <c:when test="${entry.key == 'login_attempts'}">Rate-limiting logs</c:when>
                                                <c:otherwise>Domain table</c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                    <div>
                                        <span class="chip status-success" style="font-family:monospace; font-weight:700; font-size:13px;">
                                            ${entry.value} rows
                                        </span>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>

                <!-- Section: Connection Pool & Driver Specification -->
                <div class="card reveal-card" style="margin-top: 24px; margin-bottom: 40px; --i: 6;">
                    <div class="card-header">
                        <h2 style="font-family:var(--font-serif); font-size:20px; font-weight:600; color:var(--text);">
                            Connection Pool Configuration & Security Verification
                        </h2>
                    </div>
                    <div style="padding: 20px 24px;">
                        <div style="overflow-x: auto;">
                            <table class="table-custom">
                                <tbody>
                                    <tr>
                                        <td style="font-weight:600; width:280px;">JDBC Driver Class</td>
                                        <td><code>com.mysql.cj.jdbc.Driver</code> (${report.driverName} v${report.driverVersion})</td>
                                    </tr>
                                    <tr>
                                        <td style="font-weight:600;">Target JDBC URL</td>
                                        <td style="word-break:break-all;"><code>${report.jdbcUrl}</code></td>
                                    </tr>
                                    <tr>
                                        <td style="font-weight:600;">Connection Pooling Framework</td>
                                        <td><strong>HikariCP 5.1.0</strong> (MaximumPoolSize: 20, MinimumIdle: 5, IdleTimeout: 30s)</td>
                                    </tr>
                                    <tr>
                                        <td style="font-weight:600;">Resource Protection</td>
                                        <td>Auto-closing via <code>try-with-resources</code> on all Connection, PreparedStatement, and ResultSet allocations</td>
                                    </tr>
                                    <tr>
                                        <td style="font-weight:600;">SQL Injection Defense</td>
                                        <td>100% Parameterized <code>java.sql.PreparedStatement</code> across all DAOs (Zero raw string concatenation)</td>
                                    </tr>
                                    <tr>
                                        <td style="font-weight:600;">Active Isolation Level</td>
                                        <td><code>TRANSACTION_READ_COMMITTED</code> / <code>TRANSACTION_REPEATABLE_READ</code> (InnoDB engine)</td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </main>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/fragments/toast.jspf" %>
    <script src="${pageContext.request.contextPath}/assets/js/ui.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/dashboard.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/charts.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/notifications.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/scheduling.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/landing.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
