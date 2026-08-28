/* Inline-in-<head> language boot. Kept as a file for reference; the same code
   is inlined on every page so it runs before first paint and never flashes.

   It only redirects when the visitor has actively picked a language, so a
   first-time visitor and a crawler always get the URL they asked for. */
(function () {
  try {
    if (localStorage.getItem('mf.lang.explicit') !== '1') return;
    var want = localStorage.getItem('mf.lang');
    if (!want) return;
    var here = (document.documentElement.lang || 'sv').slice(0, 2);
    if (want === here) return;
    var alt = document.querySelector('link[rel="alternate"][hreflang="' + want + '"]');
    if (!alt) return;
    var url = new URL(alt.getAttribute('href'), location.href);
    if (url.pathname === location.pathname) return;
    /* keep the current origin — the hreflang URLs are absolute production ones */
    location.replace(url.pathname + url.search + location.hash);
  } catch (e) { /* private mode, blocked storage — stay put */ }
})();
