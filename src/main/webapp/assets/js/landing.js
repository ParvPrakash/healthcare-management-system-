/**
 * CareFirst: landing page (doctor filter pills, reviews carousel).
 */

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
