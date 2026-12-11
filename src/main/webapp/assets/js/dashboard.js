/**
 * CareFirst: dashboard widgets (animated stat counters, Cmd/Ctrl+K command palette).
 */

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
