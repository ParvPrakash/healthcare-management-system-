/**
 * CareFirst: Chart.js dashboards (admin dashboard and analytics). Reads data from #chartDataScript.
 */

/* --- 5. Chart.js Initializer --- */
function initCharts() {
    const scriptEl = document.getElementById('chartDataScript');
    if (!scriptEl || typeof Chart === 'undefined') return;

    try {
        const rawJson = scriptEl.textContent;
        const data = JSON.parse(rawJson);

        // Hospital Trust Chart styling palette (blue series + peach accent + sage/slate)
        const colors = {
            blue600: '#2A64A0',
            blue400: '#5E9BD0',
            blue200: '#C7DDF0',
            blueSoft: 'rgba(42, 100, 160, 0.15)',
            peach400: '#F5A57A',
            peachSoft: 'rgba(245, 165, 122, 0.25)',
            sage: '#3F8F6B',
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
                        y: { beginAtZero: true, grid: { color: 'rgba(226, 235, 243, 0.8)' } },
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
                        y: { beginAtZero: true, grid: { color: 'rgba(226, 235, 243, 0.8)' } },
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
                        y: { beginAtZero: true, ticks: { callback: (v) => '$' + v }, grid: { color: 'rgba(226, 235, 243, 0.8)' } },
                        x: { grid: { display: false } }
                    }
                }
            });
        }

    } catch (e) {
        console.error('Error rendering Chart.js charts', e);
    }
}
