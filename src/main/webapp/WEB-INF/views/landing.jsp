<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="tags" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="en">
<c:set var="pageTitle" value="CareFirst Health Center | Book a specialist online" scope="request" />
<%@ include file="/WEB-INF/views/fragments/head.jspf" %>

<%-- Where "Book" goes: patients straight to booking, other signed-in users to their dashboard, visitors to sign-up. --%>
<c:choose>
    <c:when test="${not empty sessionScope.USER && sessionScope.USER.role == 'PATIENT'}">
        <c:set var="bookUrl" value="${pageContext.request.contextPath}/patient/booking" />
    </c:when>
    <c:when test="${not empty sessionScope.USER}">
        <c:set var="bookUrl" value="${pageContext.request.contextPath}${sessionScope.USER.dashboardPath}" />
    </c:when>
    <c:otherwise>
        <c:set var="bookUrl" value="${pageContext.request.contextPath}/register" />
    </c:otherwise>
</c:choose>
<c:set var="firstDoc" value="${not empty featuredDoctors ? featuredDoctors[0] : null}" />

<body class="lp">
    <a class="skip-link" href="#main">Skip to content</a>

    <header class="landing-nav">
        <a href="${pageContext.request.contextPath}/" class="brand-header lp-brand" aria-label="CareFirst home">
            <div class="brand-icon" aria-hidden="true">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"
                    stroke-linecap="round" stroke-linejoin="round"><path d="M12 5v14M5 12h14"></path></svg>
            </div>
            <div>
                <div class="brand-title">CareFirst</div>
                <div class="brand-sub">Health Center</div>
            </div>
        </a>

        <nav class="lp-nav-links" aria-label="Sections">
            <a href="#specialistsSection">Specialists</a>
            <a href="#portalsSection">How it works</a>
        </nav>

        <div class="lp-nav-actions">
            <button type="button" class="icon-btn" id="themeToggleBtn" title="Switch light or dark" aria-label="Switch light or dark theme">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                    stroke-linecap="round"><circle cx="12" cy="12" r="4.5"></circle><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"></path></svg>
            </button>
            <c:choose>
                <c:when test="${not empty sessionScope.USER}">
                    <a href="${pageContext.request.contextPath}${sessionScope.USER.dashboardPath}" class="btn btn-primary btn-sm">Open dashboard</a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/login" class="btn btn-ghost btn-sm">Sign in</a>
                    <a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-sm">Create account</a>
                </c:otherwise>
            </c:choose>
        </div>
    </header>

    <main id="main">
        <!-- Hero: what it is, for whom, one real fact, and the booking screen itself -->
        <section class="lp-hero" data-enter>
            <div class="lp-hero-copy">
                <p class="lp-eyebrow"><c:out value="${not empty banner ? banner : 'CareFirst Health Center'}" /></p>
                <h1 class="lp-title">Book a CareFirst specialist in under a minute.</h1>
                <p class="lp-lead">
                    Pick a doctor, choose one of their open slots, and get your confirmation by email.
                    Your records and prescriptions stay in one place.
                </p>
                <c:if test="${not empty overviewStats}">
                    <ul class="lp-facts" aria-label="CareFirst today">
                        <li><strong>${overviewStats.totalDoctors}</strong> doctors</li>
                        <li><strong>${overviewStats.departmentsCount}</strong> departments</li>
                        <c:if test="${overviewStats.avgClinicRating > 0}">
                            <li><strong>${overviewStats.avgClinicRating}</strong> / 5 patient rating</li>
                        </c:if>
                    </ul>
                </c:if>
                <div class="lp-actions">
                    <a href="${bookUrl}" class="btn btn-primary lp-btn-lg">Book a consultation</a>
                    <a href="#specialistsSection" class="btn btn-secondary lp-btn-lg">See the specialists</a>
                </div>
            </div>

            <%-- The patient booking screen, drawn in HTML. Decorative: the real one is behind sign-in. --%>
            <div class="lp-frame" aria-hidden="true">
                <div class="lp-frame-bar"><span></span><span></span><span></span><em>carefirst / book</em></div>
                <div class="lp-frame-body">
                    <div class="lp-doc-row">
                        <div class="lp-avatar">
                            <c:out value="${not empty firstDoc ? firstDoc.initials : 'SJ'}" />
                        </div>
                        <div>
                            <div class="lp-doc-name"><c:out value="${not empty firstDoc ? firstDoc.name : 'Dr. Sarah Jenkins'}" /></div>
                            <div class="lp-doc-meta"><c:out value="${not empty firstDoc ? firstDoc.specialization : 'Cardiology'}" /></div>
                        </div>
                        <c:if test="${not empty firstDoc}">
                            <div class="lp-fee">&#8377;<fmt:formatNumber value="${firstDoc.consultationFee}" maxFractionDigits="0" /></div>
                        </c:if>
                    </div>
                    <div class="lp-label">Open slots, Tuesday</div>
                    <div class="lp-slots">
                        <span>09:00</span><span class="taken">09:30</span><span>10:00</span>
                        <span class="picked">10:30</span><span>11:00</span><span class="taken">11:30</span>
                    </div>
                    <div class="lp-label">Reason for visit</div>
                    <div class="lp-input">Follow-up consultation</div>
                    <div class="lp-confirm">
                        <span>Tue, 10:30 · 30 min</span>
                        <b>Confirm booking</b>
                    </div>
                    <div class="lp-toast">
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M20 6 9 17l-5-5"></path></svg>
                        Confirmation sent by email
                    </div>
                </div>
            </div>
        </section>

        <!-- Specialists: the real doctors, filterable by department (app.js drives the pills) -->
        <section class="lp-section" id="specialistsSection">
            <div class="lp-section-head">
                <h2>Specialists you can book this week</h2>
                <p class="lp-sub">Every card shows the doctor's fee, rating and next open time. Filter by department.</p>
            </div>

            <div class="doc-filter-section">
                <div class="doc-filter-wrap" id="docFilterWrap" role="tablist" aria-label="Filter specialists by department">
                    <div class="doc-filter-slider" id="docFilterSlider" aria-hidden="true"></div>
                    <button type="button" class="doc-filter-pill active" data-filter="all" role="tab" aria-selected="true">All departments</button>
                    <c:forEach var="spec" items="${specializations}">
                        <button type="button" class="doc-filter-pill" data-filter="${spec.toLowerCase()}" role="tab" aria-selected="false"><c:out value="${spec}" /></button>
                    </c:forEach>
                </div>
            </div>

            <div class="doctor-portrait-grid" id="doctorGrid">
                <c:forEach var="doc" items="${featuredDoctors}" varStatus="status">
                    <tags:doctor-card doctor="${doc}" index="${status.index}" />
                </c:forEach>
                <article class="doc-card doc-card-more reveal-card" data-specialty="all" style="--i: ${featuredDoctors.size()};">
                    <div class="doc-more-icon-wrap" aria-hidden="true">
                        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                            stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="7"></circle><path d="m20 20-3.5-3.5"></path></svg>
                    </div>
                    <h3 class="doc-more-title">Browse every doctor</h3>
                    <p class="doc-more-desc">Search by name or department and see live slots once you sign in.</p>
                    <div class="doc-more-btn"><span>Open the directory</span>
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14M12 5l7 7-7 7"></path></svg>
                    </div>
                    <a href="${pageContext.request.contextPath}/login" class="doc-card-overlay-link" aria-label="Open the doctor directory"></a>
                </article>
            </div>
        </section>

        <!-- Three portals: what each person actually does in the app -->
        <section class="lp-section" id="portalsSection">
            <div class="lp-section-head">
                <h2>One record, three portals</h2>
                <p class="lp-sub">Patients, doctors and the front desk work from the same appointment and the same chart.</p>
            </div>
            <div class="lp-portals">
                <article class="lp-portal">
                    <div class="lp-portal-icon" aria-hidden="true">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2"></rect><path d="M16 2v4M8 2v4M3 10h18"></path></svg>
                    </div>
                    <h3>Patients</h3>
                    <ul>
                        <li>Book a slot with any specialist</li>
                        <li>Email reminders before the visit</li>
                        <li>Download prescriptions as PDF</li>
                    </ul>
                </article>
                <article class="lp-portal">
                    <div class="lp-portal-icon" aria-hidden="true">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path><path d="M14 2v6h6M9 15h6M12 12v6"></path></svg>
                    </div>
                    <h3>Doctors</h3>
                    <ul>
                        <li>Today's queue and weekly schedule</li>
                        <li>Write records and sign prescriptions</li>
                        <li>Start telehealth calls from the visit</li>
                    </ul>
                </article>
                <article class="lp-portal">
                    <div class="lp-portal-icon" aria-hidden="true">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3v18h18"></path><path d="m7 15 4-4 3 3 5-6"></path></svg>
                    </div>
                    <h3>Front desk</h3>
                    <ul>
                        <li>Manage doctors, patients and staff</li>
                        <li>Revenue and booking analytics</li>
                        <li>Audit log of every change</li>
                    </ul>
                </article>
            </div>
        </section>

        <!-- Close -->
        <section class="lp-close">
            <h2>Your next appointment is a few clicks away.</h2>
            <div class="lp-actions">
                <a href="${bookUrl}" class="btn btn-primary lp-btn-lg">Book a consultation</a>
                <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary lp-btn-lg">Staff sign in</a>
            </div>
        </section>
    </main>

    <footer class="lp-footer">
        <span>&copy; 2026 CareFirst Health Center</span>
        <span>Built with Jakarta Servlet 6, JSP and MySQL</span>
    </footer>

    <%@ include file="/WEB-INF/views/fragments/toast.jspf" %>
</body>
</html>
