"""Builds docs/Review2_Presentation.pptx (Review 2 submission deck).

Run from the repo root:  python3 scripts/build_review2.py
Screenshots come from:   node scripts/capture-review2.js
Reuses the colours and helpers of the Review 1 deck (scripts/build_presentation.py).
"""
import os
import sys

from PIL import Image
from pptx import Presentation
from pptx.enum.text import PP_ALIGN
from pptx.util import Inches, Pt

sys.path.insert(0, os.path.dirname(__file__))
from build_presentation import (  # noqa: E402
    PEACH_BORDER, PEACH_DARK, PEACH_TINT, SUCCESS_COLOR, SURFACE_COLOR, TEXT_MAIN, TEXT_MUTED,
    add_bullet_list, add_card, set_slide_background,
)
import build_presentation as base  # noqa: E402

# Review 2 follows the app's "Clinical calm" redesign (white, teal ink, teal-sage accent), not Review 1's peach.
from pptx.dml.color import RGBColor  # noqa: E402
_TEAL = {
    "BG_COLOR": RGBColor(255, 255, 255), "SURFACE_COLOR": RGBColor(255, 255, 255),
    "PEACH_TINT": RGBColor(238, 245, 242), "PEACH_BORDER": RGBColor(226, 233, 231),
    "PEACH_PRIMARY": RGBColor(47, 125, 109), "PEACH_DARK": RGBColor(15, 61, 62),
    "TEXT_MAIN": RGBColor(19, 41, 42), "TEXT_MUTED": RGBColor(86, 105, 104), "SUCCESS_COLOR": RGBColor(46, 122, 78),
}
for _k, _v in _TEAL.items():
    setattr(base, _k, _v)
PEACH_BORDER, PEACH_DARK, PEACH_TINT = _TEAL["PEACH_BORDER"], _TEAL["PEACH_DARK"], _TEAL["PEACH_TINT"]
SUCCESS_COLOR, SURFACE_COLOR, TEXT_MAIN, TEXT_MUTED = (_TEAL[k] for k in ("SUCCESS_COLOR", "SURFACE_COLOR", "TEXT_MAIN", "TEXT_MUTED"))
# Their default colours were bound when build_presentation was imported: rebind them too.
base.add_card.__defaults__ = (_TEAL["SURFACE_COLOR"], _TEAL["PEACH_BORDER"])
base.add_bullet_list.__defaults__ = (None, 12, _TEAL["TEXT_MAIN"])

DOCS = os.path.abspath("docs")
SHOTS = os.path.join(DOCS, "review2", "screenshots")
OUT = os.path.join(DOCS, "Review2_Presentation.pptx")
REPO = "https://github.com/ParvPrakash/healthcare-management-system-"
CATEGORY = "ONLINE HEALTHCARE MANAGEMENT SYSTEM • REVIEW 2"

_base_card = add_card


def add_card(slide, *args, **kwargs):
    """Same as the Review 1 card, but with a small corner radius."""
    shape = _base_card(slide, *args, **kwargs)
    shape.adjustments[0] = 0.04
    shape.shadow.inherit = False
    return shape


prs = Presentation()
prs.slide_width, prs.slide_height = Inches(13.333), Inches(7.5)
BLANK = prs.slide_layouts[6]


def new_slide(title):
    s = prs.slides.add_slide(BLANK)
    set_slide_background(s, prs)
    base.add_header(s, title, CATEGORY)
    return s


def text(slide, left, top, width, height, lines, size=12, color=TEXT_MAIN, bold=False, align=None, font="Arial"):
    tb = slide.shapes.add_textbox(Inches(left), Inches(top), Inches(width), Inches(height))
    tf = tb.text_frame
    tf.word_wrap = True
    for i, line in enumerate([lines] if isinstance(lines, str) else lines):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.text = line
        p.font.name, p.font.size, p.font.bold, p.font.color.rgb = font, Pt(size), bold, color
        p.space_after = Pt(4)
        if align:
            p.alignment = align
    return tf


def bullets(slide, left, top, width, height, items, title=None, size=14, card=True):
    if card:
        add_card(slide, Inches(left), Inches(top), Inches(width), Inches(height))
    tb = slide.shapes.add_textbox(Inches(left + 0.2), Inches(top + 0.15), Inches(width - 0.4), Inches(height - 0.3))
    tb.text_frame.word_wrap = True
    add_bullet_list(tb.text_frame, items, title=title, bullet_size=size)


def picture(slide, path, left, top, max_w, max_h, caption=None):
    """Places an image inside a box, keeping its aspect ratio, centred, with a thin border."""
    if not os.path.exists(path):
        raise FileNotFoundError(path)
    w, h = Image.open(path).size
    scale = min(max_w / w, max_h / h)
    pw, ph = w * scale, h * scale
    x, y = left + (max_w - pw) / 2, top + (max_h - ph) / 2
    pic = slide.shapes.add_picture(path, Inches(x), Inches(y), Inches(pw), Inches(ph))
    pic.line.color.rgb = PEACH_BORDER
    pic.line.width = Pt(1)
    if caption:
        text(slide, left, top + max_h + 0.05, max_w, 0.3, caption, size=10, color=TEXT_MUTED, align=PP_ALIGN.CENTER)


def crop_top(name, ratio):
    """Returns a cropped copy (top part) of a tall full-page screenshot."""
    src = os.path.join(SHOTS, name)
    im = Image.open(src)
    out = os.path.join(SHOTS, "_crop_" + name)
    im.crop((0, 0, im.width, int(im.width * ratio))).save(out)
    return out


def table(slide, left, top, width, rows, col_w, size=11, header=True):
    shape = slide.shapes.add_table(len(rows), len(rows[0]), Inches(left), Inches(top), Inches(width), Inches(0.3 * len(rows)))
    t = shape.table
    for j, w in enumerate(col_w):
        t.columns[j].width = Inches(w)
    for i, row in enumerate(rows):
        for j, val in enumerate(row):
            cell = t.cell(i, j)
            cell.text = str(val)
            cell.fill.solid()
            cell.fill.fore_color.rgb = PEACH_TINT if (header and i == 0) else SURFACE_COLOR
            for p in cell.text_frame.paragraphs:
                p.font.name, p.font.size = "Arial", Pt(size)
                p.font.bold = header and i == 0
                p.font.color.rgb = PEACH_DARK if (header and i == 0) else TEXT_MAIN
            cell.margin_top = cell.margin_bottom = Inches(0.04)
    return t


# 1. Title -------------------------------------------------------------------
s = prs.slides.add_slide(BLANK)
set_slide_background(s, prs)
add_card(s, Inches(1.2), Inches(1.0), Inches(10.93), Inches(5.5))
logo = os.path.abspath("src/main/webapp/assets/img/apple-touch-icon.png")
if os.path.exists(logo):
    s.shapes.add_picture(logo, Inches(1.6), Inches(1.3), Inches(0.85), Inches(0.85))
text(s, 2.6, 1.3, 9, 0.4, "PROJECT REVIEW 2 • TESTING, FEATURES & POLISH", 13, PEACH_DARK, True)
text(s, 2.6, 1.8, 9, 0.9, "Online Healthcare Management System (CareFirst)", 30, TEXT_MAIN, True, font="Georgia")
text(s, 2.6, 3.05, 9, 0.5, "Jakarta Servlet 6 • JSP 3.1 • JDBC + HikariCP • MySQL • JUnit 5 + Mockito", 15, PEACH_DARK)
text(s, 2.6, 3.9, 9, 2.4, [
    "Team: <Member 1>, <Member 2>, <Member 3>, <Member 4>",
    "Course: Java Web Programming Lab • Galgotias University",
    "Review 2 date: 30 November 2026",
    "Repository: " + REPO,
], 14, TEXT_MUTED)

# 2. Roadmap vs delivered ------------------------------------------------------
s = new_slide("Review 1 Promises → What We Delivered")
table(s, 0.8, 1.6, 11.7, [
    ["Promised in Review 1", "Delivered in Review 2", "Status"],
    ["PDF prescription with doctor sign-off", "OpenPDF summary + SHA-256 verification code (changes if any detail is edited)", "Done"],
    ["Telehealth video consultations", "Private Jitsi Meet room per appointment (HMAC room name), 'Join Video' button", "Done (room link, not custom WebRTC)"],
    ["Email / SMS reminders", "Email channel via SMTP (env-configured) + daily reminders without duplicates", "Email done • SMS not built"],
    ["Chart.js analytics", "4 live charts incl. new Revenue per Day", "Done"],
    ["JUnit 5 testing", "77 unit tests + 3 MySQL integration tests, all passing", "Done"],
], [3.4, 6.1, 2.2], size=13)
text(s, 0.8, 4.6, 11.7, 1.2, [
    "We kept claims honest: video calls use the free Jitsi Meet service through a private link instead of our own WebRTC server, "
    "and SMS was dropped because every SMS gateway is paid. Email works as soon as SMTP credentials are set.",
], 13, TEXT_MUTED)

# 3. Project structure -----------------------------------------------------------
s = new_slide("Project Structure (Layered MVC, 112 main classes, 17 test classes)")
bullets(s, 0.8, 1.6, 5.6, 5.3, [
    "model – User → Doctor / Patient / Admin (inheritance)",
    "dao – Repository<T> interfaces + JDBC implementations",
    "service – business rules, transactions, validation",
    "servlet – controllers (BaseServlet + 6 servlets)",
    "filter – Encoding, Logging, Auth, Role, Tunnel security",
    "listener – app startup, reminder scheduler, sessions",
    "concurrent – SlotLockManager, async notifications",
    "notification – NEW: channel interface + EmailChannel",
    "util – DBConnection (HikariCP), PDF, Telehealth, security",
    "exception – custom exception hierarchy",
], title="src/main/java/com/healthcare", size=15)
bullets(s, 6.7, 1.6, 5.8, 5.3, [
    "webapp/WEB-INF/views – JSP + JSTL pages per role",
    "webapp/assets – one CSS design system + app.js",
    "src/test/java – JUnit 5 + Mockito tests, same packages",
    "sql/ – schema, seed data, cleanup scripts",
    "scripts/ – screenshot capture + deck builders",
    "docs/ – diagrams, data dictionary, review decks",
    "pom.xml – Maven build, runs with mvn compile exec:java",
    "Every package has package-info.java + Javadoc",
], title="Other folders", size=15)

# 4. Architecture ----------------------------------------------------------------
s = new_slide("System Architecture")
picture(s, os.path.join(DOCS, "architecture-diagram.png"), 0.8, 1.55, 5.2, 5.5)
bullets(s, 6.4, 1.6, 6.1, 5.3, [
    "Request → filter chain (encoding, logging, auth, role) → servlet",
    "Servlets stay thin: they read input and call a service",
    "Services own the rules and JDBC transactions",
    "DAOs only talk to MySQL using PreparedStatement",
    "NEW: NotificationService stores the in-app alert, then sends it through every enabled NotificationChannel on a background thread",
    "NEW: ReminderService is called by the scheduler once a day and skips reminders already sent",
], title="How a request flows", size=15)

# 5. DB design --------------------------------------------------------------------
s = new_slide("Database Design (MySQL, 12 tables, 3NF)")
picture(s, os.path.join(DOCS, "er-diagram.png"), 0.8, 1.55, 5.0, 5.5)
table(s, 6.2, 1.6, 6.3, [
    ["Table", "Purpose"],
    ["users", "Login + role for everyone (BCrypt passwords)"],
    ["doctors / patients", "Role-specific details (1:1 with users)"],
    ["schedules / time_slots", "Doctor availability, bookable slots"],
    ["appointments", "Booking, status, reason (FKs to slot, doctor, patient)"],
    ["medical_records", "Diagnosis, vitals, prescription"],
    ["notifications", "In-app alerts + reminders"],
    ["feedback", "Patient ratings for doctors"],
    ["audit_logs / login_attempts", "Security trail + rate limiting"],
    ["system_settings", "Clinic-wide config"],
], [2.3, 4.0], size=12)
text(s, 6.2, 5.4, 6.3, 1.2, "Foreign keys with ON DELETE rules, unique slot per booking, indexes on date/status columns. "
     "sql/cleanup-duplicate-reminders.sql removed 180 duplicate reminder rows found during testing.", 11, TEXT_MUTED)

# 6. DB connectivity ---------------------------------------------------------------
s = new_slide("Database Connectivity (live /admin/db-test page)")
picture(s, crop_top("db-test-desktop.png", 0.62), 0.8, 1.55, 7.0, 5.4)
bullets(s, 8.1, 1.6, 4.4, 5.3, [
    "HikariCP connection pool (DBConnection singleton)",
    "All queries use PreparedStatement – no SQL injection",
    "Booking runs in one transaction: setAutoCommit(false) → commit() or rollback()",
    "SlotLockManager (ReentrantLock) stops two patients booking the same slot",
    "Integration tests run real SQL against MySQL and roll back, so the data stays clean",
], title="How we connect", size=15)

# 7. Telehealth ---------------------------------------------------------------------
s = new_slide("New: Telehealth Video Consultations")
picture(s, os.path.join(SHOTS, "patient-appointments-desktop.png"), 0.8, 1.55, 7.0, 4.8, "Patient view – 'Join Video' on today's confirmed visit")
picture(s, os.path.join(SHOTS, "patient-appointments-mobile.png"), 7.9, 1.55, 1.9, 4.8, "375px phone")
bullets(s, 10.0, 1.55, 2.6, 4.8, [
    "Shown only for CONFIRMED visits today or later",
    "Room name = HMAC-SHA256 of the appointment id, so it can't be guessed",
    "Doctor and patient get the same room",
], size=12, card=True)

# 8. PDF -----------------------------------------------------------------------------
s = new_slide("New: Prescription PDF with Verification Code")
picture(s, crop_top("prescription-pdf.png", 0.95), 0.8, 1.55, 5.6, 5.4)
bullets(s, 6.8, 1.6, 5.7, 5.3, [
    "Generated on the fly with OpenPDF from appointment + medical record",
    "Doctor sign-off appears only when a record exists",
    "Verification code = first 12 hex chars of SHA-256 over the clinical details",
    "Change any detail (diagnosis, prescription…) and the code changes",
    "Only the patient, their doctor or an admin can download it (we found and closed a hole here – see Code Quality)",
    "Tested: PdfReportGeneratorTest reads the text back from the PDF",
], title="How it works", size=15)

# 9. Analytics -------------------------------------------------------------------------
s = new_slide("New: Revenue Analytics with Chart.js")
picture(s, crop_top("admin-analytics-desktop.png", 1.0), 0.8, 1.55, 7.8, 5.4)
bullets(s, 8.9, 1.6, 3.6, 5.3, [
    "4 live charts: appointment volume, status split, revenue per day (new), top clinicians",
    "Data comes from SQL GROUP BY queries in AnalyticsDao",
    "Sent to the page as JSON and drawn by app.js",
    "7 / 14 / 30-day filter",
], title="What admins see", size=15)

# 10. Notifications -------------------------------------------------------------------
s = new_slide("New: Reminders & Email Notifications")
bullets(s, 0.8, 1.6, 5.8, 5.3, [
    "NotificationChannel interface → EmailChannel (Jakarta Mail)",
    "Turned on by CAREFIRST_SMTP_HOST / USER / PASSWORD / FROM env vars",
    "Without SMTP, alerts still appear in the in-app bell",
    "Sending runs on a thread pool – the page never waits for email",
    "One broken channel is logged and never breaks a booking",
    "Adding SMS later = one new class, no other changes",
], title="Design", size=15)
bullets(s, 6.9, 1.6, 5.6, 5.3, [
    "Old scheduler re-sent the same reminder every hour → 186 rows where 6 were needed",
    "ReminderService now checks 'already reminded today?' before sending",
    "Only CONFIRMED appointments get reminders",
    "Cleanup script removed the old duplicates (186 → 6)",
    "Covered by ReminderServiceTest (4 tests)",
], title="Bug we found and fixed", size=15)

# 11. Testing ---------------------------------------------------------------------------
s = new_slide("Testing: 80 Automated Tests, All Passing")
table(s, 0.8, 1.6, 6.4, [
    ["Area", "Test class", "Tests"],
    ["Security filters", "AuthFilterTest, RoleFilterTest", "10"],
    ["Concurrency", "SlotLockManagerTest (10-thread race)", "4"],
    ["Booking transactions", "AppointmentServiceTest", "5"],
    ["Login / register", "AuthServiceTest", "7"],
    ["Reminders + email", "Reminder, Notification, EmailChannel", "12"],
    ["PDF, telehealth, analytics", "PdfReport, TelehealthLinks, Analytics", "7"],
    ["Security utils", "SecurityUtilsTest (BCrypt, CSRF, rate limit)", "7"],
    ["Regression tests", "AppointmentServlet, DoctorNames, Vitals", "20"],
    ["Models", "ModelTest", "5"],
    ["MySQL integration", "DaoIntegrationTest (rolls back)", "3"],
], [1.9, 3.6, 0.9], size=12)
bullets(s, 7.5, 1.6, 5.0, 5.3, [
    "JUnit 5: @Nested, @ParameterizedTest, @DisplayName",
    "Mockito mocks DAOs, so unit tests need no database",
    "Static mock of DBConnection checks commit / rollback and that the lock is always released",
    "Run: mvn test   (77 unit, ~4 s)",
    "Run with DB: mvn test -Dtest.excludedGroups= -Dgroups=integration",
    "Integration tests skip themselves if MySQL is not running",
], title="How", size=15)

# 12. Bugs fixed ---------------------------------------------------------------------------
s = new_slide("Code Quality: Real Bugs Found While Testing")
table(s, 0.8, 1.5, 11.7, [
    ["Bug", "Effect", "Fix"],
    ["Duplicated block at end of app.js", "Syntax error → no page JavaScript ran: counters stuck at 0, charts empty", "Removed duplicate; node --check in workflow"],
    ["Cancel / Complete buttons posted to /appointments/status", "Route did not exist → 404", "Added route + AppointmentServletTest"],
    ["Medical PDF link had no access check", "Anyone, even logged out, could download any patient's diagnosis by changing ?id=", "Only patient / their doctor / admin; 5 tests"],
    ["Hourly reminder job", "186 reminder rows where 6 were needed", "ReminderService dedupe + cleanup SQL"],
    ["Doctor names stored with 'Dr.'", "Pages showed 'Dr. Dr. Sarah Jenkins'", "DoctorNames.withTitle() + 8 tests"],
    ["Vitals typed with units", "PDF showed '70 bpm bpm'", "Vitals.withUnit() + 7 tests"],
    ["Fake 'email + SMS sent' log line", "Claimed messages that were never sent", "Real EmailChannel, honest logging"],
    ["Wide tables / top bar on phones", "Page scrolled sideways at 375px", "CSS fixes, checked on 16 pages"],
], [3.6, 4.4, 3.7], size=12)

# 13. UI & responsiveness ------------------------------------------------------------------
s = new_slide("UI / Aesthetics & Responsiveness")
picture(s, os.path.join(SHOTS, "landing-desktop.png"), 0.8, 1.55, 5.3, 3.4, "Landing – 1280px")
picture(s, os.path.join(SHOTS, "landing-tablet.png"), 6.3, 1.55, 2.0, 3.4, "768px")
picture(s, os.path.join(SHOTS, "landing-mobile.png"), 8.5, 1.55, 1.6, 3.4, "375px")
picture(s, os.path.join(SHOTS, "admin-dashboard-mobile.png"), 10.4, 1.55, 1.6, 3.4, "Admin, 375px")
bullets(s, 0.8, 5.45, 11.7, 1.25, [
    "One 'Clinical calm' design system (CSS variables: white, teal ink, one accent), light + dark theme, keyboard command palette (⌘K)",
    "Automated check: scripts/capture-review2.js loads 16 pages at 1280 / 768 / 375px – 16/16 without sideways scrolling",
], size=13)

# 14. Teamwork ------------------------------------------------------------------------------
s = new_slide("Teamwork & Collaboration")
table(s, 0.8, 1.6, 7.0, [
    ["Member", "Role / modules owned"],
    ["<Member 1>", "<role>"],
    ["<Member 2>", "<role>"],
    ["<Member 3>", "<role>"],
    ["<Member 4>", "<role>"],
], [2.4, 4.6], size=14)
bullets(s, 8.1, 1.6, 4.4, 5.3, [
    "Shared public GitHub repo, work merged into main",
    "Commits use conventional prefixes (feat / fix / test)",
    "Layered packages let members work on separate parts without conflicts",
    "README explains setup so any member can run it in one command",
], title="How we worked", size=15)

# 15. Innovation ---------------------------------------------------------------------------
s = new_slide("Innovation")
bullets(s, 0.8, 1.6, 11.7, 5.3, [
    "Tamper-evident prescriptions: a short SHA-256 code printed on every PDF",
    "Unguessable video rooms from an HMAC of the appointment, no extra server",
    "Thread-safe slot booking: lock + DB transaction, proven by a 10-thread test",
    "Pluggable notification channels – email today, SMS / WhatsApp later with one class",
    "Self-checking UI: a script captures screenshots and fails if a page scrolls sideways",
    "One-command demo: embedded Tomcat, self-creating schema, 'reset demo data' button",
], title="What makes CareFirst different", size=18)

# 16. Repo ------------------------------------------------------------------------------------
s = new_slide("GitHub Repository, Setup & Demo Logins")
qr = os.path.join(DOCS, "github-qr.png")
if os.path.exists(qr):
    s.shapes.add_picture(qr, Inches(1.2), Inches(1.9), Inches(3.0), Inches(3.0))
text(s, 0.8, 5.0, 3.8, 1.0, ["Scan for the public repo", REPO], 11, PEACH_DARK, True, PP_ALIGN.CENTER)
add_card(s, Inches(5.0), Inches(1.6), Inches(7.5), Inches(5.3))
text(s, 5.3, 1.8, 7.0, 5.0, [
    "Requirements: JDK 17+, Maven 3.9+, MySQL 8+",
    "Run:  mvn compile exec:java   →  http://localhost:8080",
    "Tests:  mvn test",
    "",
    "Admin – admin@carefirst.com / Admin@123",
    "Doctor – doctor.sarah@carefirst.com / Doctor@123",
    "Patient – john.doe@example.com / Patient@123",
    "",
    "Optional: CAREFIRST_SMTP_* for real email, CAREFIRST_TELEHEALTH_SECRET for video rooms",
    "Full steps in README.md",
], 15, TEXT_MAIN)

prs.save(OUT)
for f in os.listdir(SHOTS):
    if f.startswith("_crop_"):
        os.remove(os.path.join(SHOTS, f))
print("Saved", OUT, "-", len(prs.slides), "slides")
