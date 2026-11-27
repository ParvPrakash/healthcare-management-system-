/**
 * Captures the Review 2 screenshots from the running app (http://localhost:8080).
 *
 * Usage:  node scripts/capture-review2.js
 * Needs:  the app running with fresh demo data, and Brave/Chrome installed
 *         (set BROWSER_PATH to use a different Chromium browser).
 *
 * Also checks every page for horizontal scrolling at each viewport and prints PASS/WARN.
 */
const puppeteer = require('puppeteer-core');
const fs = require('fs');
const path = require('path');

const BASE_URL = process.env.BASE_URL || 'http://localhost:8080';
const OUT = path.join(__dirname, '..', 'docs', 'review2', 'screenshots');
const BROWSER = process.env.BROWSER_PATH || '/Applications/Brave Browser.app/Contents/MacOS/Brave Browser';

const VIEWPORTS = {
  desktop: { width: 1280, height: 800, deviceScaleFactor: 2 },
  tablet: { width: 768, height: 1024, deviceScaleFactor: 2 },
  mobile: { width: 375, height: 812, isMobile: true, hasTouch: true, deviceScaleFactor: 2 },
};

const results = [];

async function checkOverflow(page, name, vp) {
  const { scrollWidth, innerWidth } = await page.evaluate(() => ({
    scrollWidth: document.documentElement.scrollWidth,
    innerWidth: window.innerWidth,
  }));
  // Mobile browsers silently zoom out when content is too wide, which makes innerWidth
  // grow past the device width. So compare against the intended viewport width too.
  const target = VIEWPORTS[vp].width;
  const ok = scrollWidth <= target && innerWidth === target;
  results.push({ name, vp, ok, scrollWidth, innerWidth });
  console.log(`${ok ? '[PASS]' : '[WARN]'} ${name} @ ${vp}: width=${innerWidth}px scrollWidth=${scrollWidth}px`);
}

async function shoot(page, name, vp, { fullPage = false } = {}) {
  await page.setViewport(VIEWPORTS[vp]);
  await page.reload({ waitUntil: 'networkidle0' });
  await new Promise((r) => setTimeout(r, 900)); // let counters and charts animate in
  await checkOverflow(page, name, vp);
  await page.screenshot({ path: path.join(OUT, `${name}-${vp}.png`), fullPage });
}

async function login(browser, email, password) {
  const context = await browser.createBrowserContext();
  const page = await context.newPage();
  await page.setViewport(VIEWPORTS.desktop);
  await page.goto(`${BASE_URL}/login`, { waitUntil: 'networkidle0' });
  await page.type('#loginEmail', email);
  await page.type('#loginPassword', password);
  await Promise.all([page.waitForNavigation({ waitUntil: 'networkidle0' }), page.click('button[type="submit"]')]);
  return { context, page };
}

async function visit(page, route) {
  await page.goto(`${BASE_URL}${route}`, { waitUntil: 'networkidle0' });
}

(async () => {
  fs.mkdirSync(OUT, { recursive: true });
  const browser = await puppeteer.launch({ executablePath: BROWSER, headless: true, args: ['--no-sandbox'] });

  // Public pages
  const guest = await browser.newPage();
  await visit(guest, '/');
  for (const vp of ['desktop', 'tablet', 'mobile']) await shoot(guest, 'landing', vp);
  await visit(guest, '/login');
  for (const vp of ['desktop', 'mobile']) await shoot(guest, 'login', vp);
  await visit(guest, '/register');
  await shoot(guest, 'register', 'desktop');

  // Admin
  let s = await login(browser, 'admin@carefirst.com', 'Admin@123');
  await visit(s.page, '/admin/dashboard');
  for (const vp of ['desktop', 'mobile']) await shoot(s.page, 'admin-dashboard', vp);
  await visit(s.page, '/admin/analytics');
  await shoot(s.page, 'admin-analytics', 'desktop', { fullPage: true });
  await visit(s.page, '/admin/db-test');
  await shoot(s.page, 'db-test', 'desktop', { fullPage: true });
  await s.context.close();

  // Doctor
  s = await login(browser, 'doctor.sarah@carefirst.com', 'Doctor@123');
  await visit(s.page, '/doctor/dashboard');
  await shoot(s.page, 'doctor-dashboard', 'desktop');
  await visit(s.page, '/doctor/appointments');
  await shoot(s.page, 'doctor-appointments', 'desktop');
  await s.context.close();

  // Patient
  s = await login(browser, 'john.doe@example.com', 'Patient@123');
  await visit(s.page, '/patient/dashboard');
  for (const vp of ['desktop', 'mobile']) await shoot(s.page, 'patient-dashboard', vp);
  await visit(s.page, '/patient/appointments');
  for (const vp of ['desktop', 'mobile']) await shoot(s.page, 'patient-appointments', vp);
  await s.context.close();

  await browser.close();
  fs.writeFileSync(path.join(OUT, 'responsive-check.json'), JSON.stringify(results, null, 2));
  const failed = results.filter((r) => !r.ok);
  console.log(`\nResponsive check: ${results.length - failed.length}/${results.length} pages without horizontal scroll`);
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
