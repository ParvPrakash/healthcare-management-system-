<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
            <%@ taglib prefix="tags" tagdir="/WEB-INF/tags" %>
                <!DOCTYPE html>
                <html lang="en">
                <c:set var="pageTitle" value="Javac Health Care — Modern Compassionate Care" scope="request" />
                <%@ include file="/WEB-INF/views/fragments/head.jspf" %>

                    <body>
                        <div class="bg-blob-1"></div>
                        <div class="bg-blob-2"></div>

                        <!-- Public Landing Navbar -->
                        <header class="landing-nav">
                            <a href="${pageContext.request.contextPath}/" class="brand-header"
                                style="border:none; margin:0; padding:0;">
                                <div class="brand-icon">
                                    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                        stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                                        <path d="M12 2v20M2 12h20"></path>
                                    </svg>
                                </div>
                                <div>
                                    <div class="brand-title">Javac Health Care</div>
                                    <div class="brand-sub">Healthcare OS</div>
                                </div>
                            </a>

                            <div style="display: flex; align-items: center; gap: 20px;">
                                <button type="button" class="icon-btn" id="themeToggleBtn" title="Toggle theme"
                                    aria-label="Toggle theme">
                                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                        stroke-width="2">
                                        <circle cx="12" cy="12" r="5"></circle>
                                        <line x1="12" y1="1" x2="12" y2="3"></line>
                                        <line x1="12" y1="21" x2="12" y2="23"></line>
                                        <line x1="4.22" y1="4.22" x2="5.64" y2="5.64"></line>
                                        <line x1="18.36" y1="18.36" x2="19.78" y2="19.78"></line>
                                        <line x1="1" y1="12" x2="3" y2="12"></line>
                                        <line x1="21" y1="12" x2="23" y2="12"></line>
                                        <line x1="4.22" y1="19.78" x2="5.64" y2="18.36"></line>
                                        <line x1="18.36" y1="5.64" x2="19.78" y2="4.22"></line>
                                    </svg>
                                </button>

                                <c:choose>
                                    <c:when test="${not empty sessionScope.USER}">
                                        <a href="${pageContext.request.contextPath}${sessionScope.USER.dashboardPath}"
                                            class="btn btn-primary btn-sm">
                                            Go to Dashboard &rarr;
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <a href="${pageContext.request.contextPath}/login"
                                            class="btn btn-secondary btn-sm">Sign In</a>
                                        <a href="${pageContext.request.contextPath}/register"
                                            class="btn btn-primary btn-sm">Create Account</a>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </header>

                        <!-- Hero Section -->
                        <main>
                            <section class="landing-hero reveal-card" style="--i: 0;">
                                <div class="hero-pill">

                                    <span>${not empty banner ? banner : 'Compassionate Healthcare Reimagined'}</span>
                                </div>
                                <h1 class="hero-title">
                                    World-class clinical expertise,<br>
                                    <span>effortlessly scheduled.</span>
                                </h1>
                                <p class="hero-subtitle">
                                    ${not empty tagline ? tagline : 'Experience personalized medicine, certified
                                    specialist doctors, zero waiting lines, and instant digital medical records all in
                                    one warm, secure platform.'}
                                </p>
                                <div class="hero-actions">
                                    <a href="${pageContext.request.contextPath}/register" class="btn btn-primary"
                                        style="padding: 14px 28px; font-size: 1rem;">
                                        Book Consultation Now
                                    </a>
                                    <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary"
                                        style="padding: 14px 28px; font-size: 1rem;">
                                        Explore Demo Portals
                                    </a>
                                </div>

                                <!-- Bento Stats Ribbon -->
                                <div class="bento-grid" style="margin-top: 60px; text-align: left;">
                                    <div class="bento-card col-span-3 stat-card">
                                        <div class="stat-header">
                                            <span class="stat-title">Board Certified</span>
                                            <div class="stat-icon"><svg width="20" height="20" viewBox="0 0 24 24"
                                                    fill="none" stroke="currentColor" stroke-width="2"
                                                    stroke-linecap="round" stroke-linejoin="round">
                                                    <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
                                                    <circle cx="9" cy="7" r="4" />
                                                    <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
                                                    <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                                </svg></div>
                                        </div>
                                        <div class="stat-value"><span data-counter="18">0</span>+</div>
                                        <div class="stat-delta positive">Top tier specialists</div>
                                    </div>

                                    <div class="bento-card col-span-3 stat-card">
                                        <div class="stat-header">
                                            <span class="stat-title">Happy Patients</span>
                                            <div class="stat-icon"><svg width="20" height="20" viewBox="0 0 24 24"
                                                    fill="none" stroke="currentColor" stroke-width="2"
                                                    stroke-linecap="round" stroke-linejoin="round">
                                                    <path
                                                        d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" />
                                                </svg></div>
                                        </div>
                                        <div class="stat-value"><span data-counter="2400">0</span>+</div>
                                        <div class="stat-delta positive">98.4% satisfaction rate</div>
                                    </div>

                                    <div class="bento-card col-span-3 stat-card">
                                        <div class="stat-header">
                                            <span class="stat-title">Avg. Wait Time</span>
                                            <div class="stat-icon"><svg width="20" height="20" viewBox="0 0 24 24"
                                                    fill="none" stroke="currentColor" stroke-width="2"
                                                    stroke-linecap="round" stroke-linejoin="round">
                                                    <circle cx="12" cy="12" r="10" />
                                                    <polyline points="12 6 12 12 16 14" />
                                                </svg></div>
                                        </div>
                                        <div class="stat-value">&lt; <span data-counter="5">0</span>m</div>
                                        <div class="stat-delta positive">Real-time scheduling</div>
                                    </div>

                                    <div class="bento-card col-span-3 stat-card">
                                        <div class="stat-header">
                                            <span class="stat-title">Digital EMR</span>
                                            <div class="stat-icon"><svg width="20" height="20" viewBox="0 0 24 24"
                                                    fill="none" stroke="currentColor" stroke-width="2"
                                                    stroke-linecap="round" stroke-linejoin="round">
                                                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                                                    <path d="M7 11V7a5 5 0 0 1 10 0v4" />
                                                </svg></div>
                                        </div>
                                        <div class="stat-value">100%</div>
                                        <div class="stat-delta positive">HIPAA-ready security</div>
                                    </div>
                                </div>
                            </section>

                            <!-- Featured Specialists Section -->
                            <section class="content-body" style="padding-top: 48px; scroll-margin-top: 80px;"
                                id="specialistsSection">
                                <div class="page-header"
                                    style="text-align: center; justify-content: center; margin-bottom: 24px;">
                                    <div>
                                        <h2
                                            style="font-family: 'Fraunces', serif; font-size: 2.3rem; font-weight: 600; margin-bottom: 8px;">
                                            Featured Specialists</h2>
                                        <p class="page-subtitle"
                                            style="font-size: 1.05rem; max-width: 620px; margin: 0 auto;">
                                            Meet our acclaimed clinical specialists across cardiology, neurology,
                                            pediatrics, and more.
                                        </p>
                                    </div>
                                </div>

                                <!-- Filter Pills Row with Sliding Peach Indicator -->
                                <div class="doc-filter-section">
                                    <div class="doc-filter-wrap" id="docFilterWrap" role="tablist"
                                        aria-label="Filter specialists by department">
                                        <div class="doc-filter-slider" id="docFilterSlider" aria-hidden="true"></div>
                                        <button type="button" class="doc-filter-pill active" data-filter="all"
                                            role="tab" aria-selected="true">
                                            All Specialists
                                        </button>
                                        <c:forEach var="spec" items="${specializations}">
                                            <button type="button" class="doc-filter-pill"
                                                data-filter="${spec.toLowerCase()}" role="tab" aria-selected="false">
                                                <c:out value="${spec}" />
                                            </button>
                                        </c:forEach>
                                    </div>
                                </div>

                                <!-- Doctor Portrait Cards Grid (3 col desktop, 2 col tablet, 1 col mobile) -->
                                <div class="doctor-portrait-grid" id="doctorGrid">
                                    <c:forEach var="doc" items="${featuredDoctors}" varStatus="status">
                                        <tags:doctor-card doctor="${doc}" index="${status.index}" />
                                    </c:forEach>

                                    <!-- "View all doctors ->" tile filling the grid (avoids 4+1 orphan card) -->
                                    <article class="doc-card doc-card-more reveal-card" data-specialty="all"
                                        style="--i: ${featuredDoctors.size()};">
                                        <div class="doc-more-icon-wrap" aria-hidden="true">
                                            <svg width="28" height="28" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"></path>
                                                <circle cx="9" cy="7" r="4"></circle>
                                                <line x1="19" y1="8" x2="19" y2="14"></line>
                                                <line x1="22" y1="11" x2="16" y2="11"></line>
                                            </svg>
                                        </div>
                                        <h3 class="doc-more-title">View All Specialists</h3>
                                        <p class="doc-more-desc">
                                            Explore our entire medical directory, consult fees, qualifications, and live
                                            slot schedules.
                                        </p>
                                        <div class="doc-more-btn">
                                            <span>Browse Full Directory</span>
                                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <line x1="5" y1="12" x2="19" y2="12"></line>
                                                <polyline points="12 5 19 12 12 19"></polyline>
                                            </svg>
                                        </div>
                                        <a href="${pageContext.request.contextPath}/login" class="doc-card-overlay-link"
                                            aria-label="View all doctors and specialist catalog"></a>
                                    </article>
                                </div>
                            </section>

                            <!-- Services & Features Bento -->
                            <section class="content-body" style="padding-top: 40px; padding-bottom: 40px;">
                                <div class="page-header"
                                    style="text-align: center; justify-content: center; margin-bottom: 36px;">
                                    <div>
                                        <h2 style="font-size: 2.2rem; margin-bottom: 8px;">Comprehensive Care,
                                            End-to-End</h2>
                                        <p class="page-subtitle" style="font-size: 1rem;">
                                            Designed for clinicians, administrators, and patients alike.
                                        </p>
                                    </div>
                                </div>

                                <div class="bento-grid">
                                    <div class="bento-card col-span-4">
                                        <div style="margin-bottom: 12px;"><svg width="24" height="24"
                                                viewBox="0 0 24 24" fill="none" stroke="var(--peach-600)"
                                                stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
                                                <line x1="16" y1="2" x2="16" y2="6" />
                                                <line x1="8" y1="2" x2="8" y2="6" />
                                                <line x1="3" y1="10" x2="21" y2="10" />
                                            </svg></div>
                                        <h3 style="margin-bottom: 8px;">Concurrent Slot Lock Safety</h3>
                                        <p style="font-size: 0.88rem; color: var(--text-muted); line-height: 1.6;">
                                            High-concurrency distributed lock ensures double-booking is impossible even
                                            during peak appointment surges.
                                        </p>
                                    </div>

                                    <div class="bento-card col-span-4">
                                        <div style="margin-bottom: 12px;"><svg width="24" height="24"
                                                viewBox="0 0 24 24" fill="none" stroke="var(--peach-600)"
                                                stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                <line x1="18" y1="20" x2="18" y2="10" />
                                                <line x1="12" y1="20" x2="12" y2="4" />
                                                <line x1="6" y1="20" x2="6" y2="14" />
                                            </svg></div>
                                        <h3 style="margin-bottom: 8px;">Real-Time Clinical Analytics</h3>
                                        <p style="font-size: 0.88rem; color: var(--text-muted); line-height: 1.6;">
                                            Executive dashboards tracking clinic throughput, doctor ratings, revenue
                                            projections, and patient trends.
                                        </p>
                                    </div>

                                    <div class="bento-card col-span-4">
                                        <div style="margin-bottom: 12px;"><svg width="24" height="24"
                                                viewBox="0 0 24 24" fill="none" stroke="var(--peach-600)"
                                                stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                <path
                                                    d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2" />
                                                <rect x="8" y="2" width="8" height="4" rx="1" ry="1" />
                                            </svg></div>
                                        <h3 style="margin-bottom: 8px;">Digital EHR & Prescriptions</h3>
                                        <p style="font-size: 0.88rem; color: var(--text-muted); line-height: 1.6;">
                                            Structured patient medical records, vitals tracking (BP, heart rate, temp),
                                            and instant printable prescriptions.
                                        </p>
                                    </div>
                                </div>
                            </section>

                            <!-- Clinical Excellence Services Bento Grid (FDHS-grade) -->
                            <section class="services-section" id="servicesSection">
                                <div class="services-header">
                                    <span class="specialists-eyebrow">Centers of Clinical Excellence</span>
                                    <h2 class="services-title">Specialized Care Programs</h2>
                                    <p class="services-subtitle">
                                        Integrated multidisciplinary departments equipped with cutting-edge medical
                                        diagnostic
                                        technologies and board-certified teams.
                                    </p>
                                </div>

                                <div class="services-bento-grid">
                                    <!-- Service 1: Cardiology -->
                                    <div class="service-card cardiology">
                                        <div class="service-icon-box">
                                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <path
                                                    d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z">
                                                </path>
                                            </svg>
                                        </div>
                                        <h3 class="service-name">Cardiology &amp; Vascular Institute</h3>
                                        <p class="service-desc">
                                            Advanced cardiovascular diagnostics, preventive lipid clinics,
                                            ECG/Echocardiography, and
                                            comprehensive arrhythmia management.
                                        </p>
                                        <ul class="service-features-list">
                                            <li><span>✓</span> Digital Stress ECG &amp; Holter Monitoring</li>
                                            <li><span>✓</span> Hypertension &amp; Heart Failure Management</li>
                                            <li><span>✓</span> Non-Invasive Vascular Screening</li>
                                        </ul>
                                        <div class="service-footer-cta">
                                            <span>Consult Cardiologist</span>
                                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5">
                                                <line x1="5" y1="12" x2="19" y2="12"></line>
                                                <polyline points="12 5 19 12 12 19"></polyline>
                                            </svg>
                                        </div>
                                        <a href="${pageContext.request.contextPath}/register"
                                            class="doc-card-overlay-link" aria-label="Book cardiology consultation"></a>
                                    </div>

                                    <!-- Service 2: Dermatology -->
                                    <div class="service-card dermatology">
                                        <div class="service-icon-box">
                                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <path d="M12 2a7 7 0 0 0-7 7c0 5 7 13 7 13s7-8 7-13a7 7 0 0 0-7-7z">
                                                </path>
                                                <circle cx="12" cy="9" r="2.5"></circle>
                                            </svg>
                                        </div>
                                        <h3 class="service-name">Dermatology &amp; Aesthetic Medicine</h3>
                                        <p class="service-desc">
                                            Medical dermatological treatments for eczema, acne scars, psoriasis, and
                                            precision laser
                                            aesthetics by senior dermatologists.
                                        </p>
                                        <ul class="service-features-list">
                                            <li><span>✓</span> High-Resolution Dermoscopy &amp; Biopsy</li>
                                            <li><span>✓</span> Pediatric &amp; Adult Skin Allergy Care</li>
                                            <li><span>✓</span> Non-Invasive Laser Therapy</li>
                                        </ul>
                                        <div class="service-footer-cta">
                                            <span>Consult Dermatologist</span>
                                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5">
                                                <line x1="5" y1="12" x2="19" y2="12"></line>
                                                <polyline points="12 5 19 12 12 19"></polyline>
                                            </svg>
                                        </div>
                                        <a href="${pageContext.request.contextPath}/register"
                                            class="doc-card-overlay-link"
                                            aria-label="Book dermatology consultation"></a>
                                    </div>

                                    <!-- Service 3: Neurology -->
                                    <div class="service-card neurology">
                                        <div class="service-icon-box">
                                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <circle cx="12" cy="12" r="10"></circle>
                                                <path d="M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20"></path>
                                                <path d="M2 12h20"></path>
                                            </svg>
                                        </div>
                                        <h3 class="service-name">Neurology &amp; Brain Health</h3>
                                        <p class="service-desc">
                                            Dedicated diagnosis and long-term care plans for chronic migraines, sleep
                                            disorders,
                                            epilepsy, and neurodegenerative conditions.
                                        </p>
                                        <ul class="service-features-list">
                                            <li><span>✓</span> Digital EEG &amp; Nerve Conduction Studies</li>
                                            <li><span>✓</span> Headache &amp; Migraine Specialized Clinic</li>
                                            <li><span>✓</span> Memory &amp; Cognitive Wellness Screening</li>
                                        </ul>
                                        <div class="service-footer-cta">
                                            <span>Consult Neurologist</span>
                                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5">
                                                <line x1="5" y1="12" x2="19" y2="12"></line>
                                                <polyline points="12 5 19 12 12 19"></polyline>
                                            </svg>
                                        </div>
                                        <a href="${pageContext.request.contextPath}/register"
                                            class="doc-card-overlay-link" aria-label="Book neurology consultation"></a>
                                    </div>

                                    <!-- Service 4: Pediatrics -->
                                    <div class="service-card pediatrics">
                                        <div class="service-icon-box">
                                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <path d="M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18z"></path>
                                                <path d="M8 14s1.5 2 4 2 4-2 4-2"></path>
                                                <line x1="9" y1="9" x2="9.01" y2="9"></line>
                                                <line x1="15" y1="9" x2="15.01" y2="9"></line>
                                            </svg>
                                        </div>
                                        <h3 class="service-name">Pediatrics &amp; Child Wellness</h3>
                                        <p class="service-desc">
                                            Compassionate pediatricians offering routine developmental screening,
                                            WHO-schedule
                                            immunizations, and child nutrition guidance.
                                        </p>
                                        <ul class="service-features-list">
                                            <li><span>✓</span> Complete Child Vaccination Packages</li>
                                            <li><span>✓</span> Growth &amp; Milestone Developmental Tracking</li>
                                            <li><span>✓</span> Pediatric Acute Illness Triage</li>
                                        </ul>
                                        <div class="service-footer-cta">
                                            <span>Consult Pediatrician</span>
                                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5">
                                                <line x1="5" y1="12" x2="19" y2="12"></line>
                                                <polyline points="12 5 19 12 12 19"></polyline>
                                            </svg>
                                        </div>
                                        <a href="${pageContext.request.contextPath}/register"
                                            class="doc-card-overlay-link" aria-label="Book pediatric consultation"></a>
                                    </div>

                                    <!-- Service 5: Orthopedics -->
                                    <div class="service-card orthopedics">
                                        <div class="service-icon-box">
                                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <path d="M18 6L6 18M6 6l12 12"></path>
                                                <circle cx="12" cy="12" r="3"></circle>
                                            </svg>
                                        </div>
                                        <h3 class="service-name">Orthopedics &amp; Sports Care</h3>
                                        <p class="service-desc">
                                            Restoring mobility through advanced joint preservation, arthroscopy,
                                            fracture care, and
                                            tailored physical therapy programs.
                                        </p>
                                        <ul class="service-features-list">
                                            <li><span>✓</span> Knee, Hip &amp; Shoulder Arthroscopy</li>
                                            <li><span>✓</span> Sports Injury &amp; Ligament Rehabilitation</li>
                                            <li><span>✓</span> Arthritis &amp; Spine Health Protocols</li>
                                        </ul>
                                        <div class="service-footer-cta">
                                            <span>Consult Orthopedic</span>
                                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5">
                                                <line x1="5" y1="12" x2="19" y2="12"></line>
                                                <polyline points="12 5 19 12 12 19"></polyline>
                                            </svg>
                                        </div>
                                        <a href="${pageContext.request.contextPath}/register"
                                            class="doc-card-overlay-link" aria-label="Book orthopedic consultation"></a>
                                    </div>

                                    <!-- Service 6: Diagnostics -->
                                    <div class="service-card diagnostics">
                                        <div class="service-icon-box">
                                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z">
                                                </path>
                                                <polyline points="14 2 14 8 20 8"></polyline>
                                                <line x1="12" y1="18" x2="12" y2="12"></line>
                                                <line x1="9" y1="15" x2="15" y2="15"></line>
                                            </svg>
                                        </div>
                                        <h3 class="service-name">24/7 Digital Diagnostics &amp; Lab</h3>
                                        <p class="service-desc">
                                            Fully automated biochemistry, digital radiography, ultrasound, and instant
                                            cloud
                                            delivery of pathology lab reports.
                                        </p>
                                        <ul class="service-features-list">
                                            <li><span>✓</span> Same-Day NABL Accredited Blood Panels</li>
                                            <li><span>✓</span> Ultra-Low Dose Digital X-Ray &amp; Sonography</li>
                                            <li><span>✓</span> Direct Sync to Patient Digital EHR</li>
                                        </ul>
                                        <div class="service-footer-cta">
                                            <span>View Lab Tests</span>
                                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5">
                                                <line x1="5" y1="12" x2="19" y2="12"></line>
                                                <polyline points="12 5 19 12 12 19"></polyline>
                                            </svg>
                                        </div>
                                        <a href="${pageContext.request.contextPath}/register"
                                            class="doc-card-overlay-link" aria-label="Explore diagnostic services"></a>
                                    </div>
                                </div>
                            </section>

                            <!-- Patient Reviews & Clinical Outcomes (FDHS-grade Carousel) -->
                            <section class="reviews-section" id="reviewsSection">
                                <div class="reviews-header">
                                    <span class="specialists-eyebrow">Real Experiences &amp; Outcomes</span>
                                    <h2 class="reviews-title">Trusted by Thousands of Families</h2>
                                    <p class="reviews-subtitle">
                                        Discover why patients rate Javac Health Care 4.9/5 stars for medical rigor,
                                        prompt scheduling, and
                                        warm, attentive care.
                                    </p>
                                </div>

                                <div class="carousel-container">
                                    <div class="carousel-track" id="reviewsTrack">
                                        <!-- Slide 1 -->
                                        <div class="carousel-slide">
                                            <div class="review-card">
                                                <div class="review-stars" aria-label="5 out of 5 stars">
                                                    ★★★★★
                                                </div>
                                                <blockquote class="review-quote">
                                                    &ldquo;Dr. Sharma spent a full 40 minutes reviewing my cardiac
                                                    history. For the
                                                    first time in years, I left a hospital feeling heard, reassured, and
                                                    with a
                                                    crystal-clear treatment roadmap. The zero-wait check-in was
                                                    unbelievable.&rdquo;
                                                </blockquote>
                                                <div class="review-author-wrap">
                                                    <div class="review-avatar">RK</div>
                                                    <div class="review-author-info">
                                                        <div class="review-name">Rajesh Khanna</div>
                                                        <div class="review-role">Patient &bull; Preventive Cardiology
                                                            Care</div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>

                                        <!-- Slide 2 -->
                                        <div class="carousel-slide">
                                            <div class="review-card">
                                                <div class="review-stars" aria-label="5 out of 5 stars">
                                                    ★★★★★
                                                </div>
                                                <blockquote class="review-quote">
                                                    &ldquo;Booking Dr. Priya Patel for my daughter took less than 30
                                                    seconds online.
                                                    The pediatric clinic was immaculate, the doctor was so gentle, and
                                                    our
                                                    prescription arrived on my phone before we even walked to our
                                                    car.&rdquo;
                                                </blockquote>
                                                <div class="review-author-wrap">
                                                    <div class="review-avatar">AM</div>
                                                    <div class="review-author-info">
                                                        <div class="review-name">Ananya Mukherjee</div>
                                                        <div class="review-role">Parent &bull; Pediatrics &amp;
                                                            Immunization</div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>

                                        <!-- Slide 3 -->
                                        <div class="carousel-slide">
                                            <div class="review-card">
                                                <div class="review-stars" aria-label="5 out of 5 stars">
                                                    ★★★★★
                                                </div>
                                                <blockquote class="review-quote">
                                                    &ldquo;After struggling with chronic migraine episodes for months,
                                                    Dr. Arvind
                                                    Rao properly diagnosed the root trigger and tailored my medication.
                                                    My quality
                                                    of life has completely turned around. Truly world-class medical
                                                    staff.&rdquo;
                                                </blockquote>
                                                <div class="review-author-wrap">
                                                    <div class="review-avatar">SM</div>
                                                    <div class="review-author-info">
                                                        <div class="review-name">Sunita Menon</div>
                                                        <div class="review-role">Patient &bull; Neurological
                                                            Rehabilitation</div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>

                                    <!-- Navigation Controls -->
                                    <div class="carousel-controls">
                                        <button type="button" class="carousel-btn" id="reviewsPrevBtn"
                                            aria-label="Previous review">
                                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <polyline points="15 18 9 12 15 6"></polyline>
                                            </svg>
                                        </button>
                                        <div class="carousel-dots" id="reviewsDots" role="tablist"
                                            aria-label="Review slide indicators">
                                            <button type="button" class="carousel-dot active" data-index="0" role="tab"
                                                aria-selected="true" aria-label="Slide 1"></button>
                                            <button type="button" class="carousel-dot" data-index="1" role="tab"
                                                aria-selected="false" aria-label="Slide 2"></button>
                                            <button type="button" class="carousel-dot" data-index="2" role="tab"
                                                aria-selected="false" aria-label="Slide 3"></button>
                                        </div>
                                        <button type="button" class="carousel-btn" id="reviewsNextBtn"
                                            aria-label="Next review">
                                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <polyline points="9 18 15 12 9 6"></polyline>
                                            </svg>
                                        </button>
                                    </div>
                                </div>
                            </section>

                            <!-- The Javac Health Care Advantage (4 Pillars) -->
                            <section class="advantage-section" id="advantageSection">
                                <div class="advantage-header">
                                    <span class="specialists-eyebrow">The Javac Health Care Standard</span>
                                    <h2 class="advantage-title">Healthcare Built Around You</h2>
                                    <p class="advantage-subtitle">
                                        We eliminated the friction, long waiting lines, and surprise bills that make
                                        traditional
                                        hospital visits frustrating.
                                    </p>
                                </div>

                                <div class="advantage-grid">
                                    <div class="advantage-card">
                                        <div class="advantage-icon">
                                            <svg width="26" height="26" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <circle cx="12" cy="12" r="10"></circle>
                                                <polyline points="12 6 12 12 16 14"></polyline>
                                            </svg>
                                        </div>
                                        <h3 class="advantage-name">Zero-Waiting Guarantee</h3>
                                        <p class="advantage-desc">
                                            Our distributed queue and live scheduling slot engine ensure you are seen by
                                            your
                                            specialist within 5 minutes of your appointment time.
                                        </p>
                                    </div>

                                    <div class="advantage-card">
                                        <div class="advantage-icon">
                                            <svg width="26" height="26" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <line x1="12" y1="1" x2="12" y2="23"></line>
                                                <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path>
                                            </svg>
                                        </div>
                                        <h3 class="advantage-name">Transparent Flat Pricing</h3>
                                        <p class="advantage-desc">
                                            Every consultation fee and lab test price is clearly displayed upfront. No
                                            hidden
                                            facility charges, no unexpected administrative add-ons.
                                        </p>
                                    </div>

                                    <div class="advantage-card">
                                        <div class="advantage-icon">
                                            <svg width="26" height="26" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z">
                                                </path>
                                                <polyline points="14 2 14 8 20 8"></polyline>
                                                <line x1="16" y1="13" x2="8" y2="13"></line>
                                                <line x1="16" y1="17" x2="8" y2="17"></line>
                                                <polyline points="10 9 9 9 8 9"></polyline>
                                            </svg>
                                        </div>
                                        <h3 class="advantage-name">100% Digital Health Records</h3>
                                        <p class="advantage-desc">
                                            Access doctor notes, prescriptions, lab results, and vitals anytime from
                                            your private
                                            patient portal on your phone or desktop.
                                        </p>
                                    </div>

                                    <div class="advantage-card">
                                        <div class="advantage-icon">
                                            <svg width="26" height="26" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>
                                            </svg>
                                        </div>
                                        <h3 class="advantage-name">NABH &amp; HIPAA Compliant</h3>
                                        <p class="advantage-desc">
                                            Your medical and personal data is encrypted at rest and in transit with
                                            bank-grade
                                            256-bit AES encryption and strict role security.
                                        </p>
                                    </div>
                                </div>
                            </section>

                            <!-- Call to Action Banner -->
                            <section class="content-body" style="padding: 20px 24px 80px;">
                                <div class="bento-card col-span-12"
                                    style="background: linear-gradient(135deg, var(--surface-soft), var(--peach-100)); text-align: center; padding: 56px 24px; border-color: var(--peach-300);">
                                    <h2 style="font-size: 2.3rem; margin-bottom: 12px; font-family: 'Fraunces', serif;">
                                        Ready to
                                        experience modern healthcare?</h2>
                                    <p
                                        style="color: var(--text-muted); max-width: 620px; margin: 0 auto 32px; font-size: 1.05rem; line-height: 1.6;">
                                        Book your specialist consultation online in seconds, or sign in to your digital
                                        health
                                        portal to manage your medical history.
                                    </p>
                                    <div style="display: flex; gap: 16px; justify-content: center; flex-wrap: wrap;">
                                        <a href="${pageContext.request.contextPath}/register" class="btn btn-primary"
                                            style="padding: 14px 32px; font-size: 1rem;">
                                            Create Patient Account
                                        </a>
                                        <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary"
                                            style="padding: 14px 32px; font-size: 1rem;">
                                            Doctor &amp; Staff Login
                                        </a>
                                    </div>
                                </div>
                            </section>
                        </main>

                        <!-- FDHS-Grade 4-Column Clinical Footer -->
                        <footer class="clinical-footer" id="clinicInfoSection">
                            <div class="footer-top-grid">
                                <!-- Col 1: Brand & Emergency Hotline -->
                                <div class="footer-brand-col">
                                    <a href="${pageContext.request.contextPath}/" class="brand-header"
                                        style="border:none; margin:0; padding:0;">
                                        <div class="brand-icon">
                                            <svg width="22" height="22" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <path d="M12 2v20M2 12h20"></path>
                                            </svg>
                                        </div>
                                        <div>
                                            <div class="brand-title">Javac Health Care</div>
                                            <div class="brand-sub">Healthcare OS</div>
                                        </div>
                                    </a>
                                    <p>
                                        Committed to accessible, compassionate, and evidence-based specialty medicine
                                        with zero
                                        wait times and complete patient dignity.
                                    </p>
                                    <div class="footer-emergency-box">
                                        <span class="emergency-dot" aria-hidden="true"></span>
                                        <div>
                                            <div
                                                style="font-size: 0.76rem; font-weight: 700; text-transform: uppercase; letter-spacing: 0.05em; color: var(--peach-700);">
                                                24/7 Clinical Emergency</div>
                                            <a href="tel:18002273347"
                                                style="font-size: 0.96rem; font-weight: 700; color: var(--text); text-decoration: none;">1-800-CARE-DOC</a>
                                        </div>
                                    </div>
                                </div>

                                <!-- Col 2: Clinical Centers -->
                                <div>
                                    <h4 class="footer-col-title">Clinical Centers</h4>
                                    <ul class="footer-nav-list">
                                        <li><a href="#servicesSection">Cardiology &amp; Vascular Care</a></li>
                                        <li><a href="#servicesSection">Dermatology &amp; Skin Health</a></li>
                                        <li><a href="#servicesSection">Neurology &amp; Brain Health</a></li>
                                        <li><a href="#servicesSection">Pediatrics &amp; Child Wellness</a></li>
                                        <li><a href="#servicesSection">Orthopedics &amp; Sports Care</a></li>
                                        <li><a href="#servicesSection">Diagnostic Pathology &amp; Imaging</a></li>
                                    </ul>
                                </div>

                                <!-- Col 3: Patient Resources -->
                                <div>
                                    <h4 class="footer-col-title">Patient Resources</h4>
                                    <ul class="footer-nav-list">
                                        <li><a href="#specialistsSection">Find a Doctor</a></li>
                                        <li><a href="${pageContext.request.contextPath}/register">Book an
                                                Appointment</a></li>
                                        <li><a href="${pageContext.request.contextPath}/login">Patient Portal Login</a>
                                        </li>
                                        <li><a href="${pageContext.request.contextPath}/login">Doctor &amp; Staff
                                                Login</a></li>
                                        <li><a href="#advantageSection">Why Choose Javac Health Care</a></li>
                                        <li><a href="#reviewsSection">Patient Outcomes &amp; Reviews</a></li>
                                    </ul>
                                </div>

                                <!-- Col 4: Hospital Hours & Location -->
                                <div>
                                    <h4 class="footer-col-title">Hours &amp; Location</h4>
                                    <div class="footer-info-item">
                                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none"
                                            stroke="currentColor" stroke-width="2">
                                            <circle cx="12" cy="12" r="10"></circle>
                                            <polyline points="12 6 12 12 16 14"></polyline>
                                        </svg>
                                        <div>
                                            <strong>Outpatient Clinics:</strong><br>
                                            Mon – Sat: 8:00 AM – 9:00 PM<br>
                                            Sunday: 9:00 AM – 2:00 PM
                                        </div>
                                    </div>
                                    <div class="footer-info-item">
                                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none"
                                            stroke="currentColor" stroke-width="2">
                                            <path d="M12 2v20M2 12h20"></path>
                                        </svg>
                                        <div>
                                            <strong>Emergency &amp; Trauma:</strong><br>
                                            Open 24 Hours &bull; 7 Days a Week
                                        </div>
                                    </div>
                                    <div class="footer-info-item">
                                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none"
                                            stroke="currentColor" stroke-width="2">
                                            <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                                            <circle cx="12" cy="10" r="3"></circle>
                                        </svg>
                                        <div>
                                            Medical Arts Boulevard, Sector 14<br>
                                            Healthcare District, HC 110001
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <!-- Bottom Bar -->
                            <div class="footer-bottom-bar">
                                <div>
                                    &copy; 2026 Javac Health Care. Secure Jakarta Servlet 6.0 &amp; HikariCP Enterprise
                                    Architecture.
                                </div>
                                <div class="footer-legal-links">
                                    <a href="#">Privacy Policy</a>
                                    <a href="#">HIPAA Statement</a>
                                    <a href="#">Terms of Care</a>
                                    <a href="#">Patient Rights</a>
                                </div>
                            </div>
                        </footer>

                        <%@ include file="/WEB-INF/views/fragments/toast.jspf" %>
                    </body>

                </html>