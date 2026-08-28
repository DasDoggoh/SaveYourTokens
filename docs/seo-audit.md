# flyttjanst.com — design and SEO audit

**Scope:** the current `/montering-demontering/` page and the site-wide patterns it sits inside.
**Date:** 2026-08-28

## How this audit was produced — and its one limitation

`www.flyttjanst.com` is blocked by this environment's network egress proxy
(`connect_rejected: gateway answered 403 to CONNECT`), so **the live HTML was never
downloaded**. Every finding below is drawn from what is publicly indexed — title tags,
meta descriptions, indexed body copy, the URL shapes search engines have stored — plus
third-party registries (allabolag, Bolagsfakta, Trustpilot, Reco).

That is enough to see the URL, title, duplication and content problems with confidence,
because those are exactly what the index exposes. It is **not** enough to confirm anything
that lives only in the source: existing structured data, canonical tags, heading order,
image alt text, `robots` meta, Core Web Vitals, or the theme's actual markup. Findings are
marked **[confirmed]** or **[inferred]** accordingly.

To close the gap: allow-list the domain for a session, or paste the page source and the
`sitemap.xml`, and this becomes a complete audit.

---

## 1. Findings, worst first

### 1.1 Emoji in title tags — and in a URL  **[confirmed] · high**

Indexed titles include:

```
👉 Montering / Demontering - Malmö flyttjänst - Flyttfirma Malmö
👉 Flyttfirma Stockholm - Malmö flyttjänst - Flyttfirma Malmö
👉 Flyttfirma Lomma - Malmö flyttjänst - Flyttfirma Malmö
```

and one page's *URL* carries the emoji as well:

```
/%F0%9F%91%89-flyttfirma-stockholm/
```

The emoji is presumably there to catch the eye in the results page. It costs more than it wins:

- Google routinely strips emoji from displayed titles, so the pixel budget is spent for nothing.
- For a local service business, `👉` reads as low-trust — the opposite of what someone
  comparing movers is looking for.
- The percent-encoded URL is unshareable, ugly in analytics, easy to mangle in a backlink,
  and gives a crawler no keyword signal where a slug should be carrying one.

**Fix.** Strip emoji from every title tag. Move the Stockholm page to
`/flyttfirma-stockholm/` and 301 the encoded URL to it.

### 1.2 Titles spend their budget on the brand twice  **[confirmed] · high**

`Montering / Demontering - Malmö flyttjänst - Flyttfirma Malmö` says "Malmö" three times
and names the brand twice. Roughly half the ~60 usable characters carry no new information,
and the repetition itself reads as keyword stuffing.

**Fix — one pattern site-wide:** `Topic + city | Malmö Flyttjänst`

| Page | Now | Proposed |
|---|---|---|
| Montering | `👉 Montering / Demontering - Malmö flyttjänst - Flyttfirma Malmö` | `Montering och demontering av möbler i Malmö \| Malmö Flyttjänst` |
| Bohagsflytt | `Flyttfirma Malmö \| Proffsig flytthjälp med Malmö Flyttjänst` | `Bohagsflytt i Malmö och Lund \| Malmö Flyttjänst` |
| Kontorsflytt | `Kontorsflytt Malmö \| företagsflytt för Malmö, Lund och Skåne` | keep — this one is already good |

### 1.3 The same content lives at two URLs  **[confirmed] · high**

```
/privatflytt-bohagsflytt          and   /vara-tjanster/bohagsflytt/
/kontakt                          and   /kontakta-oss/
```

Two URLs for one page splits the links and the ranking signals between them, and lets the
site compete with itself for its own most commercial term.

**Fix.** Pick one of each — the `/vara-tjanster/…` form is the better hierarchy — 301 the
other, and update every internal link to point at the survivor rather than through the redirect.

### 1.4 The site answers on two hostnames  **[confirmed] · high**

Indexed URLs appear as both `www.flyttjanst.com/…` and `flyttjanst.com/…`. Unless one 301s
to the other, that is two copies of the entire site.

**Fix.** Choose a host (either is fine; `www` is already the more-indexed one), 301 the
other at the server, make every canonical absolute and on the chosen host, and set the
preferred property in Search Console.

### 1.5 Trailing slashes are inconsistent  **[confirmed] · medium**

`/kontakt` and `/guide-till-tunga-lyft` have none; `/kontakta-oss/`, `/nyheter/` and
`/montering-demontering/` do. Same duplication mechanism as above, smaller blast radius.

**Fix.** Enforce one convention with a single server rule.

### 1.6 A 4.8 rating from 837 reviews is doing no work  **[confirmed] · high**

Trustpilot has **4.8 / 5 across 837 reviews**, and Reco has named them a recommended mover
**five years running**. Neither appears to be surfaced where a visitor decides, and neither
is marked up.

**Fix.** Put the numbers above the fold (done in the redesign) and link them to the
Trustpilot profile so the claim is checkable.

> ⚠️ **Read before adding review markup.** Google's structured-data policy restricts
> *self-serving* review markup: a business marking up reviews about itself, especially ones
> collected on a third-party platform, can earn a manual action. The safe route is
> Trustpilot's own official widget/integration, which supplies the markup from their domain.
> The redesign therefore states the rating as **plain visible text and does not emit
> `aggregateRating`**. Add it only through Trustpilot's supported integration.

### 1.7 Thin city pages look like doorway pages  **[confirmed] · medium**

`👉 Flyttfirma Stockholm` and `👉 Flyttfirma Lomma` follow a template that Google's
spam policy names directly. A Malmö company ranking in Stockholm on a near-duplicate
page is unlikely, and a set of them can drag the whole domain.

**Fix.** Keep a city page only where there is genuinely local substance — real jobs, local
pricing, an actual crew, photos, named districts. Otherwise fold it into one honest
"where we work" page. For Stockholm specifically, the truthful angle is the one their own
FAQ already gives: *regular long-distance runs Malmö↔Stockholm* — a different, less
competitive and far more winnable query than `flyttfirma stockholm`.

### 1.8 No English version  **[confirmed] · medium — and the clearest opportunity**

Malmö sits in the Öresund region with a large international population. Nobody is competing
for `moving company malmö english`, `furniture assembly malmö english` and similar, and the
intent is unusually high-value: newcomers move more often and have less local network.

**Fix.** Shipped in this redesign: a real English page at its own URL with reciprocal
`hreflang`, not a JavaScript overlay.

### 1.9 Fonts hotlinked from Google  **[inferred] · medium**

Standard for a WordPress theme. Two costs: a render-blocking third-party connection on the
critical path, and — since the *Landgericht München* ruling and the EDPB guidance that
followed — a live GDPR exposure, because hotlinking transmits every visitor's IP to Google.

**Fix.** Shipped: fonts are self-hosted (`assets/fonts/`, `tools/fetch-fonts.sh`).

### 1.10 The free consultation is invisible  **[confirmed] · high, commercially**

The offer — free advice, free site visit, free written quote, answer within 24 h — is real,
and on the current page it appears only partway down as prose. `kostnadsfri offert` and
`gratis offert flyttfirma` are searched terms with clear buying intent; the phrase belongs in
the title, the meta description, the H1 area and the first screen.

**Fix.** Shipped: stated in the meta description, as the hero chip, as three itemised
`0 kr` lines, on the quote card, and as the first FAQ.

---

## 2. Design problems in the current page

Judged from the indexed content and the page's structure. Each has a counterpart in the rebuild.

| Problem | Why it costs money | What the redesign does |
|---|---|---|
| Emoji-led, keyword-stuffed headings | Reads as a cheap directory listing, not a 25-year-old firm | Plain confident headline; the keyword is in the sentence, not shouted |
| The free offer buried in body copy | The single strongest reason to enquire is missed by anyone who skims | Free-ness is the first thing on the page and repeats at every decision point |
| No visible price reasoning | Visitors assume the worst and leave to compare | A section that explains what drives the price, and commits to a fixed quote |
| Reviews absent from the page | 837 reviews at 4.8 are the best asset they own | Rating sits in the first screen and again before the closing CTA |
| Undifferentiated service list | Nothing distinguishes them from twenty other Skåne movers | The labelled-screw-bag detail — their own practice — becomes the page's signature |
| No obvious next step | Enquiries leak to whoever makes it easiest | One quote card, present from the first screen, plus a phone number in the header |

---

## 3. What still needs doing — in priority order

These are outside what a page rebuild can do, and for a local service business the first
item outranks everything above it.

1. **Resolve the address conflict, then fix it everywhere.** Bolagsfakta lists
   *Företagsvägen 30, 232 37 Arlöv*; the site and Reco list *Santessons väg 1, 232 61 Arlöv*.
   Inconsistent name/address/phone across the web is a direct drag on local-pack ranking.
   Decide which is current, then correct it on the Google Business Profile, hitta.se, eniro.se,
   allabolag, Bolagsfakta, Reco, Trustpilot and Bolagsverket.
2. **Work the Google Business Profile.** For `flyttfirma malmö`, the local pack is most of the
   visible result. Primary category `Flyttfirma`, service areas, real photos of the crew and
   vans, opening hours, and — most of all — a steady trickle of new reviews. Review *recency
   and rate* matter, not just the total.
3. **Set up Search Console and Bing Webmaster Tools** for the chosen hostname; submit the
   sitemap; read the Pages report for pages excluded as duplicates. This will show the
   duplication in §1.3–1.5 concretely.
4. **Then do the redirects** (§1.1, 1.3, 1.4, 1.5) in one pass, and re-crawl.
5. **Internal linking.** The service pages should link to each other in prose. This page
   should be linked from bohagsflytt and kontorsflytt, where the question actually arises.
6. **Roll the pattern out.** This rebuild covers one page. The design system in
   `website/assets/css/site.css` is written to carry the rest.

---

## 4. Keywords this page should own

| Intent | Term | Note |
|---|---|---|
| Primary | `montering demontering möbler` | In the title, H1 and first paragraph |
| Primary | `möbelmontering malmö` | Belongs in the H1 area of a future Malmö-specific variant |
| Commercial | `kostnadsfri offert flyttfirma` | Now in the meta description and the hero |
| Long-tail | `demontera garderob vid flytt` | Owned by the items section |
| Long-tail | `montera ihop möbler efter flytt` | Owned by step 04 |
| Long-tail | `montering av kontorsmöbler malmö` | Owned by the office item; deserves its own page later |
| English | `furniture assembly malmö` | Uncontested |

---

## 5. How to tell whether this worked

Set a baseline in Search Console before the redirects go in, then read at 4, 8 and 12 weeks:

- Impressions and average position for the terms in §4
- Click-through rate on the montering page — the title and description changes should move
  this first, and fastest
- Quote-form submissions and calls, split by landing page
- Local pack impressions for `flyttfirma malmö` (Business Profile insights)

CTR moves within weeks. Position on competitive local terms moves over months, and mostly
on the strength of item 1 and 2 in §3 rather than anything on the page itself.
