/**
 * CareFirst: appointment scheduling (live slot picker on the booking page).
 */

/* --- 8. Dynamic Slot Picker --- */
function initSlotPicker() {
    const slotContainer = document.getElementById('slotPickerContainer');
    const doctorSelect = document.getElementById('bookingDoctorSelect');
    const dateInput = document.getElementById('bookingDateInput');
    const hiddenSlotInput = document.getElementById('selectedSlotId');

    if (!slotContainer || !doctorSelect || !dateInput) return;

    function showSlotMessage(text, style) {
        const note = document.createElement('div');
        note.style.cssText = style;
        note.textContent = text;
        slotContainer.replaceChildren(note);
    }

    async function fetchSlots() {
        const doctorId = doctorSelect.value;
        const date = dateInput.value;
        if (!doctorId || !date) return;

        showSlotMessage('Loading available slots...', 'padding:14px;color:var(--text-muted);');

        try {
            const res = await fetch(`${getContextPath()}/api/slots?doctorId=${encodeURIComponent(doctorId)}&date=${encodeURIComponent(date)}`);
            const json = await res.json();

            if (!json.success || !json.data || json.data.length === 0) {
                showSlotMessage('No slots available for this doctor on selected date.', 'padding:14px;color:var(--text-muted);font-style:italic;');
                return;
            }

            slotContainer.replaceChildren();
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
            showSlotMessage('Error loading slots.', 'color:var(--danger);');
        }
    }

    doctorSelect.addEventListener('change', fetchSlots);
    dateInput.addEventListener('change', fetchSlots);

    // Initial load if pre-selected
    if (doctorSelect.value && dateInput.value) {
        fetchSlots();
    }
}
