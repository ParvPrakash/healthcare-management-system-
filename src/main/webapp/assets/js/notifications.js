/**
 * CareFirst: top-bar notifications bell and dropdown.
 */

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
