# Malmö Flyttjänst — montering & demontering, rebuilt

A redesign of `flyttjanst.com/montering-demontering/` as static HTML, CSS and a little
vanilla JavaScript. No build step, no framework, no runtime dependency — drop it on any
host, or port the markup into the existing WordPress theme.

```
website/
├── index.html                        placeholder for the real home page (noindex)
├── montering-demontering/index.html  Swedish page
├── en/furniture-assembly/index.html  English page
├── assets/
│   ├── css/site.css                  the design system
│   ├── css/fonts.css                 self-hosted @font-face rules
│   ├── fonts/*.woff2                 6 variable font files (304 KB total)
│   ├── js/site.js                    language switch, menu, quote form
│   └── js/lang-boot.js               reference copy of the inlined boot script
├── robots.txt
├── sitemap.xml
├── tools/fetch-fonts.sh              re-download and rebuild fonts.css
└── tests/language-switch.test.mjs    Playwright checks for the language behaviour
```

## Running it

Any static server, from the `website/` directory:

```sh
python3 -m http.server 8899
# http://127.0.0.1:8899/montering-demontering/
```

Paths are root-relative (`/assets/…`), so serve from this directory as the web root.

## The language switch

The requirement was a switch in the top right whose choice is cached and applies to every
other tab on the site. Rather than swapping strings in place, **each language has its own
URL** — the only version search engines can index separately:

```
/montering-demontering/     sv
/en/furniture-assembly/     en
```

Both pages carry reciprocal `hreflang` tags and the same `x-default`.

How the caching works:

1. Clicking `SV` / `EN` stores `mf.lang` and `mf.lang.explicit` in `localStorage` and
   follows the link. The switch is a plain `<a>`, so it also works with JavaScript off.
2. A small script inlined in every `<head>` runs **before first paint**. If the visitor has
   previously chosen a language and lands on the other one, it redirects — no flash.
3. Open tabs follow along through the `storage` event, so switching in one tab moves them all.

Two deliberate constraints:

- It **only** redirects when `mf.lang.explicit` is set, so a first-time visitor and a
  crawler always get the URL they asked for. Auto-redirecting on a guess is what gets
  international pages deindexed.
- It navigates to the alternate link's **path** on the current origin, never its absolute
  URL. That keeps it working on localhost and staging, and means a wrong `hreflang` can
  never bounce a visitor to another host.

`tests/language-switch.test.mjs` covers all of it:

```sh
npm i playwright && node tests/language-switch.test.mjs   # server must be running
```

## The quote form

The form has no backend. Set `data-endpoint` on the `<form>` to POST somewhere:

```html
<form data-quote-form data-endpoint="/wp-json/contact-form-7/v1/contact-forms/12/feedback">
```

With no endpoint it validates, then hands the filled-in request to the visitor's mail
client addressed to `info@flyttjanst.com`, so it is never a dead end. Status messages are
per-language via the `data-msg-*` attributes.

## Fonts

Three variable families, self-hosted rather than hotlinked — one less render-blocking
third-party request, and no visitor IPs sent to Google, which is the defensible position
for an EU site. Each family is one file per unicode subset with a weight *range*, so every
weight interpolates from a single download.

| Role | Family |
|---|---|
| Display and all UI | Familjen Grotesk — a contemporary Swedish grotesque |
| Body prose | Newsreader |
| Labels, prices, data | Azeret Mono |

Refresh them with `tools/fetch-fonts.sh` (run from `website/`).

## Design notes

The palette is drawn from the work itself rather than a stock template: washed Skåne brick
for the ground, deep Skåne red for the brand, hi-vis workwear gold for anything that costs
nothing, deep spruce for the closing band.

The signature is **the marked tag** — taken from the company's own practice of collecting
screws and fittings in labelled bags. It is the only shaped object on the page and it holds
the free-quote form; everything around it is deliberately flat and quiet.

Checked before shipping: no horizontal overflow at 390 / 820 / 1440, every text/background
pair at WCAG AA (4.5:1), visible keyboard focus, `prefers-reduced-motion` respected, the FAQ
works as `<details>` without JavaScript, and one `<h1>` per page.

## Before this goes live

- [ ] **Confirm the visiting address.** Bolagsfakta says *Företagsvägen 30, 232 37 Arlöv*;
      the site and Reco say *Santessons väg 1, 232 61 Arlöv*. The JSON-LD uses the latter.
      Consistent NAP is a direct local-ranking factor — see `docs/seo-audit.md` §3.
- [ ] **Confirm "över 25 år i branschen"** and add a founding year if there is one. An
      earlier draft inferred "sedan 1999"; it was removed as unverified.
- [ ] **Confirm F-skatt registration** before putting it back in the footer.
- [ ] Point the quote form at a real endpoint.
- [ ] Add a real 1200×630 `og:image` at `/assets/img/og-montering.png`.
- [ ] Add customer quotes only with permission — via Trustpilot's official widget, which
      brings its own compliant markup. Do not hand-write `aggregateRating`; see the warning
      in `docs/seo-audit.md` §1.6.
