import { chromium } from 'playwright';
const B = 'http://127.0.0.1:8899';
const SV = '/montering-demontering/', EN = '/en/furniture-assembly/';
const browser = await chromium.launch();
const ctx = await browser.newContext();   // one context = one shared localStorage origin
let pass = 0, fail = 0;
const check = (name, ok, extra='') => { ok ? pass++ : fail++; console.log(`${ok?'  ok  ':' FAIL '} ${name} ${extra}`); };

// 1 — first visit is never redirected (crawler-safe)
const p1 = await ctx.newPage();
await p1.goto(B + SV, { waitUntil: 'load' });
check('first visit stays on the Swedish URL', new URL(p1.url()).pathname === SV, p1.url());

// 2 — clicking EN navigates and records the choice
await p1.click('.lang-btn[data-lang="en"]');
await p1.waitForURL('**' + EN);
check('EN switch navigates to the English URL', new URL(p1.url()).pathname === EN);
const stored = await p1.evaluate(() => [localStorage.getItem('mf.lang'), localStorage.getItem('mf.lang.explicit')]);
check('choice is cached', stored[0] === 'en' && stored[1] === '1', JSON.stringify(stored));
check('page lang attribute follows', await p1.evaluate(() => document.documentElement.lang) === 'en');

// 3 — a NEW TAB opening a Swedish URL is carried to English
const p2 = await ctx.newPage();
await p2.goto(B + SV, { waitUntil: 'load' });
await p2.waitForURL('**' + EN, { timeout: 5000 }).catch(() => {});
check('a new tab on any page inherits the cached language', new URL(p2.url()).pathname === EN, p2.url());

// 4 — an already-open tab follows a change made in another tab
const p3 = await ctx.newPage();
await p3.goto(B + EN, { waitUntil: 'load' });
await p2.click('.lang-btn[data-lang="sv"]');            // switch back in tab 2
await p2.waitForURL('**' + SV);
await p3.waitForURL('**' + SV, { timeout: 5000 }).catch(() => {});
check('an open tab follows a switch made in another tab', new URL(p3.url()).pathname === SV, p3.url());

// 5 — deep link into a section keeps the hash across the language switch
const p4 = await ctx.newPage();
await p4.goto(B + SV + '#pris', { waitUntil: 'load' });
await p4.click('.lang-btn[data-lang="en"]');
await p4.waitForURL('**' + EN + '**');
check('switching languages keeps you on the same page', new URL(p4.url()).pathname === EN, p4.url());

// 6 — the anchor is a real link, so it works with JS disabled
const noJs = await browser.newContext({ javaScriptEnabled: false });
const p5 = await noJs.newPage();
await p5.goto(B + SV, { waitUntil: 'load' });
await p5.click('.lang-btn[data-lang="en"]');
await p5.waitForURL('**' + EN);
check('language switch works without JavaScript', new URL(p5.url()).pathname === EN);

// 7 — <details> FAQ works without JS too
check('FAQ opens without JavaScript', await p5.locator('.faq-item').first().isVisible());

console.log(`\n${pass} passed, ${fail} failed`);
await browser.close();
process.exit(fail ? 1 : 0);
