<%@ tag description="Featured Specialist Doctor Portrait Card" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ attribute name="doctor" type="com.healthcare.model.Doctor" required="true" %>
<%@ attribute name="index" type="java.lang.Integer" required="false" %>

<c:choose>
    <c:when test="${not empty sessionScope.USER && sessionScope.USER.role == 'PATIENT'}">
        <c:set var="bookUrl" value="${pageContext.request.contextPath}/patient/booking?doctorId=${doctor.id}" />
    </c:when>
    <c:when test="${not empty sessionScope.USER}">
        <c:set var="bookUrl" value="${pageContext.request.contextPath}${sessionScope.USER.dashboardPath}" />
    </c:when>
    <c:otherwise>
        <c:set var="bookUrl" value="${pageContext.request.contextPath}/login" />
    </c:otherwise>
</c:choose>

<article class="doc-card reveal-card theme-${doctor.specialtyTheme}" data-specialty="${doctor.specialization.toLowerCase()}" style="--i: ${empty index ? 0 : index};">
    <!-- Top Media Area (~45% height) -->
    <div class="doc-media-panel theme-${doctor.specialtyTheme}">
        <div class="doc-media-blob"></div>

        <c:choose>
            <c:when test="${not empty doctor.photoUrl}">
                <img src="${doctor.photoUrl}" alt="<c:out value="${doctor.name}" />" class="doc-media-photo" loading="lazy">
            </c:when>
            <c:otherwise>
                <div class="doc-avatar-initials" aria-hidden="true">
                    <c:out value="${doctor.initials}" />
                </div>
            </c:otherwise>
        </c:choose>

        <!-- Floating Rating Pill -->
        <div class="doc-rating-pill">
            <span class="doc-star" aria-hidden="true">&#9733;</span>
            <span class="doc-score">
                <fmt:formatNumber value="${doctor.rating}" minFractionDigits="1" maxFractionDigits="1" />
            </span>
            <span class="doc-reviews">
                <c:choose>
                    <c:when test="${doctor.reviewCount == 0}">New</c:when>
                    <c:when test="${doctor.reviewCount == 1}">· 1 review</c:when>
                    <c:otherwise>· ${doctor.reviewCount} reviews</c:otherwise>
                </c:choose>
            </span>
        </div>

        <!-- Specialty Chip overlapping bottom edge of media panel -->
        <div class="doc-specialty-chip theme-${doctor.specialtyTheme}">
            <c:out value="${doctor.specialization}" />
        </div>
    </div>

    <!-- Card Content Area -->
    <div class="doc-card-body">
        <div class="doc-header-info">
            <h3 class="doc-name"><c:out value="${doctor.name}" /></h3>
            <div class="doc-creds">
                <span class="doc-exp">${doctor.experienceYears} yrs experience</span>
                <span class="doc-creds-sep">&middot;</span>
                <span class="doc-qual"><c:out value="${doctor.qualifications}" /></span>
            </div>
        </div>

        <p class="doc-bio" title="<c:out value="${doctor.bio}" />">
            <c:out value="${doctor.bio}" />
        </p>

        <!-- Availability Chip -->
        <div class="doc-availability">
            <c:choose>
                <c:when test="${doctor.hasNextSlot}">
                    <span class="avail-indicator available" aria-hidden="true"></span>
                    <span class="avail-label">Next: <strong><c:out value="${doctor.nextAvailableSlot}" /></strong></span>
                </c:when>
                <c:otherwise>
                    <span class="avail-indicator booked" aria-hidden="true"></span>
                    <span class="avail-label booked">Fully booked this week</span>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- Footer Row: Fee + Expanding Book Button -->
        <div class="doc-card-footer">
            <div class="doc-fee-group">
                <div class="doc-fee">&#8377;<fmt:formatNumber value="${doctor.consultationFee}" minFractionDigits="0" maxFractionDigits="0" /></div>
                <div class="doc-fee-sub">per visit</div>
            </div>

            <div class="doc-cta-btn" aria-hidden="true">
                <span class="doc-cta-text">Book</span>
                <span class="doc-cta-arrow">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                        <line x1="5" y1="12" x2="19" y2="12"></line>
                        <polyline points="12 5 19 12 12 19"></polyline>
                    </svg>
                </span>
            </div>
        </div>
    </div>

    <!-- Whole card clickable for accessibility & direct touch -->
    <a href="${bookUrl}" class="doc-card-overlay-link" aria-label="Book consultation with <c:out value="${doctor.name}" /> - <c:out value="${doctor.specialization}" />"></a>
</article>
