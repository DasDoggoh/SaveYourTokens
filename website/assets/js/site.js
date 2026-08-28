/* ==========================================================================
   Malmö Flyttjänst — behaviour
   Three jobs: remember the language across tabs, open the small-screen menu,
   and get a quote request on its way.
   ========================================================================== */
(function () {
  'use strict';

  var LANG_KEY = 'mf.lang';
  var LANG_EXPLICIT = 'mf.lang.explicit';
  var docLang = (document.documentElement.lang || 'sv').slice(0, 2);

  function store(key, value) {
    try { localStorage.setItem(key, value); } catch (e) { /* storage blocked */ }
  }
  function read(key) {
    try { return localStorage.getItem(key); } catch (e) { return null; }
  }

  /* ---------------------------------------------------------- language -- */
  /* Each language lives at its own URL so both versions are indexable. The
     switch records the choice; every other tab on the site reads the same
     key, and open tabs follow along through the storage event. */

  function altHref(lang) {
    var link = document.querySelector('link[rel="alternate"][hreflang="' + lang + '"]');
    return link ? link.getAttribute('href') : null;
  }

  Array.prototype.forEach.call(document.querySelectorAll('[data-lang]'), function (btn) {
    btn.addEventListener('click', function () {
      store(LANG_KEY, btn.getAttribute('data-lang'));
      store(LANG_EXPLICIT, '1');
      /* the anchor's own href carries the navigation */
    });
  });

  window.addEventListener('storage', function (event) {
    if (event.key !== LANG_KEY || !event.newValue) return;
    if (event.newValue === docLang) return;
    if (read(LANG_EXPLICIT) !== '1') return;
    var href = altHref(event.newValue);
    if (!href) return;
    var url = new URL(href, location.href);
    if (url.pathname === location.pathname) return;
    /* keep the current origin — the hreflang URLs are absolute production ones */
    location.replace(url.pathname + url.search + location.hash);
  });

  /* -------------------------------------------------------------- menu -- */
  var toggle = document.querySelector('[data-menu-toggle]');
  var panel = document.querySelector('[data-menu-panel]');

  if (toggle && panel) {
    toggle.addEventListener('click', function () {
      var open = panel.getAttribute('data-open') === 'true';
      panel.setAttribute('data-open', String(!open));
      toggle.setAttribute('aria-expanded', String(!open));
    });

    panel.addEventListener('click', function (event) {
      if (event.target.closest('a')) {
        panel.setAttribute('data-open', 'false');
        toggle.setAttribute('aria-expanded', 'false');
      }
    });

    document.addEventListener('keydown', function (event) {
      if (event.key !== 'Escape') return;
      if (panel.getAttribute('data-open') !== 'true') return;
      panel.setAttribute('data-open', 'false');
      toggle.setAttribute('aria-expanded', 'false');
      toggle.focus();
    });
  }

  /* -------------------------------------------------------------- form -- */
  /* Set data-endpoint on the form to POST somewhere. With no endpoint the
     request is handed to the visitor's mail client, already filled in, so
     the form is never a dead end. */

  var form = document.querySelector('[data-quote-form]');
  if (!form) return;

  var status = form.querySelector('[data-form-status]');
  var submit = form.querySelector('[type="submit"]');

  function say(message) {
    if (!status) return;
    status.textContent = message;
    status.hidden = false;
  }

  form.addEventListener('submit', function (event) {
    if (!form.reportValidity()) return;
    event.preventDefault();

    var data = new FormData(form);
    var endpoint = form.getAttribute('data-endpoint');

    if (endpoint) {
      if (submit) submit.disabled = true;
      say(form.getAttribute('data-msg-sending') || '');
      fetch(endpoint, { method: 'POST', body: data, headers: { Accept: 'application/json' } })
        .then(function (response) {
          if (!response.ok) throw new Error(response.status);
          form.reset();
          say(form.getAttribute('data-msg-sent') || '');
        })
        .catch(function () {
          say(form.getAttribute('data-msg-failed') || '');
        })
        .finally(function () {
          if (submit) submit.disabled = false;
        });
      return;
    }

    var lines = [];
    data.forEach(function (value, key) {
      var field = form.querySelector('[name="' + key + '"]');
      var label = field && field.labels && field.labels[0]
        ? field.labels[0].textContent.trim()
        : key;
      lines.push(label + ': ' + value);
    });

    var mail = form.getAttribute('data-mailto') || 'info@flyttjanst.com';
    var subject = form.getAttribute('data-subject') || 'Offertförfrågan';
    location.href = 'mailto:' + mail
      + '?subject=' + encodeURIComponent(subject)
      + '&body=' + encodeURIComponent(lines.join('\n'));

    say(form.getAttribute('data-msg-mail') || '');
  });
})();
