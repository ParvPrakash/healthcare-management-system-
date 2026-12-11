/**
 * CareFirst: page start-up. Each feature lives in its own file (ui, dashboard, charts,
 * notifications, scheduling, landing); every init function returns early on pages without
 * its elements, so one boot list serves every page.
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
    initReviewsCarousel();
});
