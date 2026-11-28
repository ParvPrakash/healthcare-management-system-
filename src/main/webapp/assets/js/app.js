/**
 * CareFirst Healthcare System - Lightweight UI Interactions
 * Charts, Micro-Animations, Animated Counters, Toast, Command Palette, Slot Picker
 */

document.addEventListener('DOMContentLoaded', () => {
    initTheme();
    initCounters();
    initCommandPalette();
    initCharts();
    initNotifications();
    initModals();
    initSlotPicker();
    initDoctorFilters();
});

/* --- 1. Theme Management (Light / Dark) --- */
function initTheme() {
    const savedTheme = localStorage.getItem('carefirst_theme') || 'light';
    document.documentElement.setAttribute('data-theme', savedTheme);

    const toggleBtn = document.getElementById('themeToggleBtn');
    if (toggleBtn) {
        toggleBtn.addEventListener('click', () => {
            const current = document.documentElement.getAttribute('data-theme');
            const next = current === 'dark' ? 'light' : 'dark';
            document.documentElement.setAttribute('data-theme', next);
            localStorage.setItem('carefirst_theme', next);
        });
    }
}

/* --- 2. Animated Number Counters --- */
function initCounters() {
    const counters = document.querySelectorAll('[data-counter]');
    counters.forEach(counter => {
        const target = parseFloat(counter.getAttribute('data-counter')) || 0;
        const duration = 1200; // ms
        const startTime = performance.now();
        const isDecimal = target % 1 !== 0;

        function updateCount(currentTime) {
            const elapsed = currentTime - startTime;
            const progress = Math.min(elapsed / duration, 1);
            // Ease out quad
            const ease = 1 - (1 - progress) * (1 - progress);
            const currentVal = ease * target;

            counter.textContent = isDecimal ? currentVal.toFixed(1) : Math.floor(currentVal).toLocaleString();

            if (progress < 1) {
                requestAnimationFrame(updateCount);
            } else {
                counter.textContent = isDecimal ? target.toFixed(1) : target.toLocaleString();
            }
        }
        requestAnimationFrame(updateCount);
    });
}

/* --- 3. Toast Notifications --- */
function showToast(message, type = 'info') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.innerHTML = `
        <span class="toast-icon">${type === 'success' ? '✓' : type === 'error' ? '✕' : 'ℹ'}</span>
        <span class="toast-msg">${message}</span>
    `;

    container.appendChild(toast);
    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(10px)';
        setTimeout(() => toast.remove(), 300);
    }, 4000);
}

/* --- 4. Command Palette (Ctrl+K or Cmd+K) --- */
function initCommandPalette() {
    const backdrop = document.getElementById('commandPalette');
    const input = document.getElementById('paletteInput');
    const openBtn = document.getElementById('openPaletteBtn');

    if (!backdrop) return;

    function openPalette() {
        backdrop.classList.add('open');
        if (input) {
            input.value = '';
            input.focus();
            filterPaletteItems('');
        }
    }

    function closePalette() {
        backdrop.classList.remove('open');
    }

    if (openBtn) {
        openBtn.addEventListener('click', openPalette);
    }

    window.addEventListener('keydown', (e) => {
        if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
            e.preventDefault();
            if (backdrop.classList.contains('open')) closePalette();
            else openPalette();
        } else if (e.key === 'Escape' && backdrop.classList.contains('open')) {
            closePalette();
        }
    });

    backdrop.addEventListener('click', (e) => {
        if (e.target === backdrop) closePalette();
    });

    if (input) {
        input.addEventListener('input', (e) => {
            filterPaletteItems(e.target.value.toLowerCase());
        });
    }
}

function filterPaletteItems(term) {
    const items = document.querySelectorAll('.palette-item');
    items.forEach(item => {
        const text = item.textContent.toLowerCase();
        item.style.display = text.includes(term) ? 'flex' : 'none';
    });
}

/* --- 5. Chart.js Initializer --- */
function initCharts() {
    const scriptEl = document.getElementById('chartDataScript');
    if (!scriptEl || typeof Chart === 'undefined') return;

    try {
        const rawJson = scriptEl.textContent;
        const data = JSON.parse(rawJson);

        // Chart palette (Clinical calm): teal series, light sage second series, slate and sand for the rest
        // Lines, labels and grid follow the light/dark theme (read once, when the charts are drawn).
        const css = getComputedStyle(document.documentElement);
        const v = (name, fallback) => (css.getPropertyValue(name).trim() || fallback);
        Chart.defaults.color = v('--text-muted', '#566968');
        Chart.defaults.borderColor = v('--border', '#E2E9E7');
        const colors = {
            blue600: v('--peach-500', '#2F7D6D'),
            blue400: '#5E9C8A',
            blue200: '#BFD8CE',
            blueSoft: 'rgba(47, 125, 109, 0.12)',
            peach400: '#93BDAE',
            peachSoft: 'rgba(147, 189, 174, 0.25)',
            sage: '#2E7A4E',
            slate: '#8DA0B2',
            sand: '#C98A2E'
        };

        // 1. Appointments per Day (Area Chart)
        const perDayCanvas = document.getElementById('appointmentsPerDayChart');
        if (perDayCanvas && data.appointmentsPerDay) {
            const labels = Object.keys(data.appointmentsPerDay);
            const values = Object.values(data.appointmentsPerDay);

            new Chart(perDayCanvas, {
                type: 'line',
                data: {
                    labels: labels,
                    datasets: [{
                        label: 'Appointments',
                        data: values,
                        borderColor: colors.blue600,
                        backgroundColor: colors.blueSoft,
                        fill: true,
                        tension: 0.35,
                        pointBackgroundColor: colors.blue600,
                        pointRadius: 4
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: { legend: { display: false } },
                    scales: {
                        y: { beginAtZero: true, grid: { color: v('--border', '#E2E9E7') } },
                        x: { grid: { display: false } }
                    }
                }
            });
        }

        // 2. Status Breakdown (Doughnut Chart)
        const statusCanvas = document.getElementById('statusDoughnutChart');
        if (statusCanvas && data.appointmentsByStatus) {
            const labels = Object.keys(data.appointmentsByStatus);
            const values = Object.values(data.appointmentsByStatus);

            new Chart(statusCanvas, {
                type: 'doughnut',
                data: {
                    labels: labels,
                    datasets: [{
                        data: values,
                        backgroundColor: [colors.blue600, colors.peach400, colors.sage, colors.slate, colors.sand]
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { position: 'bottom', labels: { boxWidth: 12, padding: 14 } }
                    },
                    cutout: '72%'
                }
            });
        }

        // 3. Top Doctors (Bar Chart)
        const doctorsCanvas = document.getElementById('topDoctorsChart');
        if (doctorsCanvas && data.topDoctors) {
            const labels = Object.keys(data.topDoctors);
            const values = Object.values(data.topDoctors);

            new Chart(doctorsCanvas, {
                type: 'bar',
                data: {
                    labels: labels,
                    datasets: [{
                        label: 'Completed Consultations',
                        data: values,
                        backgroundColor: colors.blue600,
                        borderRadius: 8
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: { legend: { display: false } },
                    scales: {
                        y: { beginAtZero: true, grid: { color: v('--border', '#E2E9E7') } },
                        x: { grid: { display: false } }
                    }
                }
            });
        }

        // 4. Revenue per Day from completed consultations (Bar Chart)
        const revenueCanvas = document.getElementById('revenuePerDayChart');
        if (revenueCanvas && data.revenuePerDay) {
            new Chart(revenueCanvas, {
                type: 'bar',
                data: {
                    labels: Object.keys(data.revenuePerDay),
                    datasets: [{
                        label: 'Revenue',
                        data: Object.values(data.revenuePerDay),
                        backgroundColor: colors.sage,
                        borderRadius: 6
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { display: false },
                        tooltip: { callbacks: { label: (ctx) => '$' + ctx.parsed.y.toFixed(2) } }
                    },
                    scales: {
                        y: { beginAtZero: true, ticks: { callback: (v) => '\u20B9' + v }, grid: { color: v('--border', '#E2E9E7') } },
                        x: { grid: { display: false } }
                    }
                }
            });
        }

    } catch (e) {
        console.error('Error rendering Chart.js charts', e);
    }
}

/* --- 6. Topbar Notifications Bell --- */
function initNotifications() {
    const bellBtn = document.getElementById('notifBellBtn');
    const dropdown = document.getElementById('notifDropdown');
    const markAllBtn = document.getElementById('markAllReadBtn');

    if (!bellBtn || !dropdown) return;

    bellBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        dropdown.classList.toggle('open');
    });

    document.addEventListener('click', (e) => {
        if (!dropdown.contains(e.target) && e.target !== bellBtn) {
            dropdown.classList.remove('open');
        }
    });

    if (markAllBtn) {
        markAllBtn.addEventListener('click', async () => {
            const csrf = getCsrfToken();
            try {
                const res = await fetch(getContextPath() + '/notifications/read-all', {
                    method: 'POST',
                    headers: { 'X-CSRF-TOKEN': csrf }
                });
                const data = await res.json();
                if (data.success) {
                    showToast('All notifications marked as read', 'success');
                    const badge = document.querySelector('.badge-unread');
                    if (badge) badge.remove();
                }
            } catch (err) {
                console.error('Failed to mark all notifications read', err);
            }
        });
    }
}

/* --- 7. Modals & Drawers --- */
function initModals() {
    document.querySelectorAll('[data-modal-target]').forEach(btn => {
        btn.addEventListener('click', () => {
            const targetId = btn.getAttribute('data-modal-target');
            const modal = document.getElementById(targetId);
            if (modal) modal.classList.add('open');
        });
    });

    document.querySelectorAll('.modal-close, [data-modal-close]').forEach(btn => {
        btn.addEventListener('click', () => {
            const modal = btn.closest('.modal-backdrop');
            if (modal) modal.classList.remove('open');
        });
    });

    document.querySelectorAll('.modal-backdrop').forEach(modal => {
        modal.addEventListener('click', (e) => {
            if (e.target === modal) modal.classList.remove('open');
        });
    });
}

/* --- 8. Dynamic Slot Picker --- */
function initSlotPicker() {
    const slotContainer = document.getElementById('slotPickerContainer');
    const doctorSelect = document.getElementById('bookingDoctorSelect');
    const dateInput = document.getElementById('bookingDateInput');
    const hiddenSlotInput = document.getElementById('selectedSlotId');

    if (!slotContainer || !doctorSelect || !dateInput) return;

    async function fetchSlots() {
        const doctorId = doctorSelect.value;
        const date = dateInput.value;
        if (!doctorId || !date) return;

        slotContainer.innerHTML = '<div style="padding:14px;color:var(--text-muted);">Loading available slots...</div>';

        try {
            const res = await fetch(`${getContextPath()}/api/slots?doctorId=${doctorId}&date=${date}`);
            const json = await res.json();

            if (!json.success || !json.data || json.data.length === 0) {
                slotContainer.innerHTML = '<div style="padding:14px;color:var(--text-muted);font-style:italic;">No slots available for this doctor on selected date.</div>';
                return;
            }

            slotContainer.innerHTML = '';
            const grid = document.createElement('div');
            grid.className = 'slot-grid';

            json.data.forEach(slot => {
                const pill = document.createElement('div');
                pill.className = `slot-pill ${slot.isBooked ? 'booked' : ''}`;
                pill.textContent = slot.startTime.substring(0, 5) + ' - ' + slot.endTime.substring(0, 5);

                if (!slot.isBooked) {
                    pill.addEventListener('click', () => {
                        document.querySelectorAll('.slot-pill').forEach(p => p.classList.remove('selected'));
                        pill.classList.add('selected');
                        if (hiddenSlotInput) hiddenSlotInput.value = slot.id;
                    });
                }
                grid.appendChild(pill);
            });

            slotContainer.appendChild(grid);
        } catch (e) {
            slotContainer.innerHTML = '<div style="color:var(--danger);">Error loading slots.</div>';
        }
    }

    doctorSelect.addEventListener('change', fetchSlots);
    dateInput.addEventListener('change', fetchSlots);

    // Initial load if pre-selected
    if (doctorSelect.value && dateInput.value) {
        fetchSlots();
    }
}

/* --- Helpers --- */
function getCsrfToken() {
    const meta = document.querySelector('meta[name="csrf-token"]');
    return meta ? meta.getAttribute('content') : '';
}

function getContextPath() {
    const meta = document.querySelector('meta[name="context-path"]');
    return meta ? meta.getAttribute('content') : '';
}

/* --- 9. Doctor Cards Filter & Sliding Indicator --- */
function initDoctorFilters() {
    const filterWrap = document.getElementById('docFilterWrap');
    const slider = document.getElementById('docFilterSlider');
    const pills = document.querySelectorAll('.doc-filter-pill');
    const cards = document.querySelectorAll('.doctor-portrait-grid .doc-card');

    if (!filterWrap || !slider || pills.length === 0) return;

    function updateSlider(activePill) {
        if (!activePill) return;
        const wrapRect = filterWrap.getBoundingClientRect();
        const pillRect = activePill.getBoundingClientRect();
        const left = pillRect.left - wrapRect.left + filterWrap.scrollLeft;
        const width = pillRect.width;

        slider.style.transform = `translateX(${left}px)`;
        slider.style.width = `${width}px`;
    }

    // Set initial position of slider
    const initialActive = filterWrap.querySelector('.doc-filter-pill.active') || pills[0];
    if (initialActive) {
        // Run after fonts/layout calculation
        requestAnimationFrame(() => updateSlider(initialActive));
        // Retry shortly after to ensure accurate font metrics
        setTimeout(() => updateSlider(initialActive), 80);
    }

    // On window resize, keep slider aligned
    window.addEventListener('resize', () => {
        const currentActive = filterWrap.querySelector('.doc-filter-pill.active');
        if (currentActive) updateSlider(currentActive);
    }, { passive: true });

    // Handle pill click
    pills.forEach(pill => {
        pill.addEventListener('click', () => {
            if (pill.classList.contains('active')) return;

            pills.forEach(p => {
                p.classList.remove('active');
                p.setAttribute('aria-selected', 'false');
            });
            pill.classList.add('active');
            pill.setAttribute('aria-selected', 'true');
            updateSlider(pill);

            const filterValue = (pill.getAttribute('data-filter') || 'all').toLowerCase();

            // Filter cards with smooth fade & scale animation
            let visibleIndex = 0;
            cards.forEach(card => {
                const cardSpecialty = (card.getAttribute('data-specialty') || '').toLowerCase();
                const isMoreTile = card.classList.contains('doc-card-more');

                const matches = (filterValue === 'all') ||
                    (cardSpecialty.includes(filterValue)) ||
                    (isMoreTile && filterValue === 'all');

                if (matches) {
                    card.classList.remove('is-filtered-out');
                    card.style.setProperty('--i', visibleIndex);
                    visibleIndex++;
                    // Trigger animation
                    card.classList.remove('is-animating-in');
                    void card.offsetWidth; // Force reflow
                    card.classList.add('is-animating-in');
                } else {
                    card.classList.add('is-filtered-out');
                    card.classList.remove('is-animating-in');
                }
            });
        });
    });

    // IntersectionObserver for cards on scroll
    if ('IntersectionObserver' in window) {
        const observer = new IntersectionObserver((entries, obs) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    entry.target.classList.add('is-in-view');
                    obs.unobserve(entry.target);
                }
            });
        }, { threshold: 0.1 });

        cards.forEach(c => observer.observe(c));
    }
}

/* --- 10. FDHS-Grade Hero "Find Care" Console Search & Filter --- */
function initHeroFindCare() {
    const form = document.getElementById('heroFindCareForm');
    const searchInput = document.getElementById('heroSearchInput');
    const specialtySelect = document.getElementById('heroSpecialtySelect');
    const topicTags = document.querySelectorAll('.trending-topics .topic-tag');
    const cards = document.querySelectorAll('.doctor-portrait-grid .doc-card');
    const pills = document.querySelectorAll('.doc-filter-pill');

    function applyFilter(specialtyVal, keyword) {
        const spec = (specialtyVal || 'all').toLowerCase().trim();
        const kw = (keyword || '').toLowerCase().trim();

        // 1. Sync matching filter pill if exists
        pills.forEach(pill => {
            const pillFilter = (pill.getAttribute('data-filter') || '').toLowerCase();
            const matchesPill = (spec === 'all' && pillFilter === 'all') || (pillFilter === spec);
            pill.classList.toggle('active', matchesPill);
            pill.setAttribute('aria-selected', matchesPill ? 'true' : 'false');
        });

        const filterWrap = document.getElementById('docFilterWrap');
        const slider = document.getElementById('docFilterSlider');
        const activePill = filterWrap ? filterWrap.querySelector('.doc-filter-pill.active') : null;
        if (filterWrap && slider && activePill) {
            const wrapRect = filterWrap.getBoundingClientRect();
            const pillRect = activePill.getBoundingClientRect();
            slider.style.transform = `translateX(${pillRect.left - wrapRect.left + filterWrap.scrollLeft}px)`;
            slider.style.width = `${pillRect.width}px`;
        }

        // 2. Filter doctor cards
        let visibleCount = 0;
        cards.forEach(card => {
            const cardSpecialty = (card.getAttribute('data-specialty') || '').toLowerCase();
            const cardName = (card.querySelector('.doc-info-name')?.textContent || '').toLowerCase();
            const cardDesc = (card.querySelector('.doc-info-desc')?.textContent || '').toLowerCase();
            const isMoreTile = card.classList.contains('doc-card-more');

            const matchesSpec = (spec === 'all') || cardSpecialty.includes(spec);
            const matchesKw = !kw || cardName.includes(kw) || cardSpecialty.includes(kw) || cardDesc.includes(kw);

            const isVisible = (matchesSpec && matchesKw) || (isMoreTile && spec === 'all' && !kw);

            if (isVisible) {
                card.classList.remove('is-filtered-out');
                card.style.setProperty('--i', visibleCount);
                visibleCount++;
                card.classList.remove('is-animating-in');
                void card.offsetWidth;
                card.classList.add('is-animating-in');
            } else {
                card.classList.add('is-filtered-out');
                card.classList.remove('is-animating-in');
            }
        });

        // 3. Smooth scroll down to specialists section
        const targetSection = document.getElementById('specialistsSection');
        if (targetSection) {
            targetSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
    }

    if (form) {
        form.addEventListener('submit', (e) => {
            e.preventDefault();
            const keyword = searchInput ? searchInput.value : '';
            const specialty = specialtySelect ? specialtySelect.value : 'all';
            applyFilter(specialty, keyword);
        });
    }

    topicTags.forEach(tag => {
        tag.addEventListener('click', () => {
            const tagSpec = tag.getAttribute('data-tag') || 'all';
            if (specialtySelect) specialtySelect.value = tagSpec;
            if (searchInput) searchInput.value = '';
            applyFilter(tagSpec, '');
        });
    });
}

/* --- 11. Patient Reviews Carousel --- */
function initReviewsCarousel() {
    const track = document.getElementById('reviewsTrack');
    const prevBtn = document.getElementById('reviewsPrevBtn');
    const nextBtn = document.getElementById('reviewsNextBtn');
    const dots = document.querySelectorAll('#reviewsDots .carousel-dot');
    const slides = document.querySelectorAll('#reviewsTrack .carousel-slide');

    if (!track || slides.length === 0) return;

    let currentIndex = 0;
    const total = slides.length;
    let autoPlayTimer = null;

    function goToSlide(index) {
        currentIndex = (index + total) % total;
        track.style.transform = `translateX(-${currentIndex * 100}%)`;

        dots.forEach((dot, idx) => {
            const isActive = idx === currentIndex;
            dot.classList.toggle('active', isActive);
            dot.setAttribute('aria-selected', isActive ? 'true' : 'false');
        });
    }

    if (prevBtn) {
        prevBtn.addEventListener('click', () => {
            goToSlide(currentIndex - 1);
            resetAutoPlay();
        });
    }

    if (nextBtn) {
        nextBtn.addEventListener('click', () => {
            goToSlide(currentIndex + 1);
            resetAutoPlay();
        });
    }

    dots.forEach((dot) => {
        dot.addEventListener('click', () => {
            const targetIndex = parseInt(dot.getAttribute('data-index') || '0', 10);
            goToSlide(targetIndex);
            resetAutoPlay();
        });
    });

    // Touch swipe support
    let startX = 0;
    let currentX = 0;
    track.addEventListener('touchstart', (e) => {
        startX = e.touches[0].clientX;
        stopAutoPlay();
    }, { passive: true });

    track.addEventListener('touchmove', (e) => {
        currentX = e.touches[0].clientX;
    }, { passive: true });

    track.addEventListener('touchend', () => {
        const diff = startX - currentX;
        if (Math.abs(diff) > 50) {
            if (diff > 0) {
                goToSlide(currentIndex + 1); // Swiped left -> next
            } else {
                goToSlide(currentIndex - 1); // Swiped right -> prev
            }
        }
        startAutoPlay();
    });

    // Auto-advance
    function startAutoPlay() {
        stopAutoPlay();
        autoPlayTimer = setInterval(() => {
            goToSlide(currentIndex + 1);
        }, 5500);
    }

    function stopAutoPlay() {
        if (autoPlayTimer) {
            clearInterval(autoPlayTimer);
            autoPlayTimer = null;
        }
    }

    function resetAutoPlay() {
        stopAutoPlay();
        startAutoPlay();
    }

    const container = track.closest('.carousel-container');
    if (container) {
        container.addEventListener('mouseenter', stopAutoPlay);
        container.addEventListener('mouseleave', startAutoPlay);
    }

    startAutoPlay();
}

/* --- 12. Mobile Navbar Toggle --- */
function initMobileNav() {
    const toggleBtn = document.getElementById('mobileNavToggle');
    const navLinks = document.getElementById('landingNavLinks');

    if (!toggleBtn || !navLinks) return;

    toggleBtn.addEventListener('click', () => {
        const isOpen = navLinks.classList.toggle('open');
        toggleBtn.setAttribute('aria-expanded', isOpen ? 'true' : 'false');
    });

    // Close when clicking nav link
    navLinks.querySelectorAll('.landing-nav-link').forEach(link => {
        link.addEventListener('click', () => {
            navLinks.classList.remove('open');
            toggleBtn.setAttribute('aria-expanded', 'false');
        });
    });
}

