(() => {
  const themeToggles = document.querySelectorAll('[data-theme-toggle]');
  const setTheme = (theme) => {
    document.documentElement.dataset.theme = theme;
    try { localStorage.setItem('buzzingjava-theme', theme); } catch (_) {}
    themeToggles.forEach((toggle) => {
      const label = toggle.querySelector('[data-theme-label]');
      if (label) label.textContent = theme === 'dark' ? 'Light' : 'Dark';
      toggle.setAttribute('aria-label', theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme');
    });
  };
  const initialTheme = document.documentElement.dataset.theme
    || (window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');
  setTheme(initialTheme);
  themeToggles.forEach((toggle) => toggle.addEventListener('click', () => {
    setTheme(document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark');
  }));

  const normalizePath = (path) => path.replace(/\/index\.html$/i, '').replace(/\/+$/, '') || '/';
  const referrer = document.referrer ? new URL(document.referrer) : null;
  const buzzwordsUrl = new URL('buzzwords/', document.baseURI);
  const answerHash = window.location.hash.slice(1);
  let answerId = '';
  try {
    answerId = decodeURIComponent(answerHash);
  } catch (error) {
    console.warn('Unable to decode answer fragment:', error);
  }
  if (referrer
    && referrer.origin === window.location.origin
    && normalizePath(referrer.pathname) === normalizePath(buzzwordsUrl.pathname)
    && answerId) {
    const answer = document.getElementById(answerId);
    const backLink = answer?.matches('.answer-list article[data-buzzword]')
      ? answer.querySelector('[data-buzzword-backlink]')
      : null;
    if (answer && backLink) {
      const target = new URL('buzzwords/', document.baseURI);
      target.hash = encodeURIComponent(answer.dataset.buzzword);
      backLink.href = target.href;
      backLink.hidden = false;
    }

  }

  document.querySelectorAll('[data-copy-link]').forEach((link) => {
    link.addEventListener('click', async () => {
      if (!navigator.clipboard || typeof navigator.clipboard.writeText !== 'function') {
        console.warn('Clipboard access is unavailable; the answer link remains in the address bar.');
        return;
      }
      try {
        await navigator.clipboard.writeText(link.href);
      } catch (error) {
        console.warn('Unable to copy answer link:', error);
      }
    });
  });

  const configuredApiBase = document.body.dataset.apiBase || '';
  const hostname = window.location.hostname.toLowerCase();
  const apiBase = resolveApiBase(hostname, configuredApiBase);
  const apiUrl = (path) => `${apiBase}${path}`;

  function resolveApiBase(currentHostname, fallback) {
    if (currentHostname === 'localhost' || currentHostname === '127.0.0.1' || currentHostname === '::1') {
      return '';
    }
    const hostApiBases = {
      'buzzingjava.com': 'https://api.buzzingjava.com',
      'www.buzzingjava.com': 'https://api.buzzingjava.com'
    };
    return (hostApiBases[currentHostname] || fallback).replace(/\/$/, '');
  }
  const utmQueryKeys = {
    utm_source: 'utm_source',
    utm_medium: 'utm_medium',
    utm_campaign: 'utm_campaign'
  };

  function captureUtmParameters() {
    const params = new URLSearchParams(window.location.search);
    Object.entries(utmQueryKeys).forEach(([storageKey, queryKey]) => {
      const value = params.get(queryKey) ?? '';
      try {
        sessionStorage.setItem(storageKey, value);
      } catch (error) {
        console.warn('Unable to persist UTM parameter to sessionStorage:', error);
      }
    });
  }

  function readStoredUtmValue(key) {
    try {
      return sessionStorage.getItem(key) ?? '';
    } catch (error) {
      console.warn('Unable to read UTM parameter from sessionStorage:', error);
      return '';
    }
  }

  captureUtmParameters();

  const reader = document.querySelector('[data-book-reader]');
  if (reader) {
    const spreads = [...reader.querySelectorAll('.preview-spread')];
    const pages = [...reader.querySelectorAll('.preview-page-sheet:not(.preview-page-sheet-blank)')];
    const previous = reader.querySelector('[data-reader-previous]');
    const next = reader.querySelector('[data-reader-next]');
    const status = reader.querySelector('[data-reader-status]');
    const mobileQuery = window.matchMedia('(max-width: 699px)');
    let currentView = 0;
    const showView = (index) => {
      const mobile = mobileQuery.matches;
      const views = mobile ? pages : spreads;
      currentView = Math.max(0, Math.min(index, views.length - 1));
      spreads.forEach((spread, spreadIndex) => spread.classList.toggle('is-active', mobile
        ? Math.floor(currentView / 2) === spreadIndex
        : spreadIndex === currentView));
      pages.forEach((page, pageIndex) => page.classList.toggle('mobile-active', mobile && pageIndex === currentView));
      previous.disabled = currentView === 0;
      next.disabled = currentView === views.length - 1;
      status.textContent = mobile
        ? `Page ${currentView + 1} of ${pages.length}`
        : `Spread ${currentView + 1} of ${spreads.length}`;
    };
    previous.addEventListener('click', () => showView(currentView - 1));
    next.addEventListener('click', () => showView(currentView + 1));
    reader.addEventListener('keydown', (event) => {
      if (event.key === 'ArrowLeft') showView(currentView - 1);
      if (event.key === 'ArrowRight') showView(currentView + 1);
    });
    mobileQuery.addEventListener('change', () => showView(currentView));
    ['copy', 'cut', 'contextmenu', 'dragstart'].forEach((eventName) => reader.addEventListener(eventName, (event) => event.preventDefault()));
    showView(0);
  }

  const countdown = document.querySelector('.countdown[data-launch-date]');
  if (countdown) {
    const parsedLaunchDate = Date.parse(countdown.dataset.launchDate || '');
    if (!Number.isFinite(parsedLaunchDate)) {
      countdown.hidden = true;
    } else {
      const target = parsedLaunchDate;
      const units = ['days', 'hours', 'minutes', 'seconds'];
      let timer;
      const update = () => {
        const remaining = Math.max(0, target - Date.now());
        const values = [Math.floor(remaining / 86400000), Math.floor(remaining / 3600000) % 24, Math.floor(remaining / 60000) % 60, Math.floor(remaining / 1000) % 60];
        units.forEach((unit, index) => { countdown.querySelector(`[data-unit="${unit}"]`).textContent = String(values[index]).padStart(2, '0'); });
        if (remaining === 0) { countdown.querySelector('.countdown-grid').hidden = true; countdown.querySelector('[data-launch-state]').hidden = false; clearInterval(timer); }
      };
      update();
      timer = setInterval(update, 1000);
    }
  }

  fetch(apiUrl('/api/waitlist/count'))
    .then((response) => response.ok ? response.json() : Promise.reject(new Error('Unable to load waitlist count')))
    .then((response) => {
      updateWaitlistCounter(response);
    })
    .catch((error) => {
      console.error('Waitlist count request failed:', error);
    });

  document.querySelectorAll('[data-expectation]').forEach((checkbox) => checkbox.addEventListener('change', () => {
    const other = document.querySelector('#other-expectation');
    const selectedOther = [...document.querySelectorAll('[data-expectation]')].some((item) => item.checked && item.value === 'Other');
    other.hidden = !selectedOther;
    other.required = selectedOther;
    if (!selectedOther) other.value = '';
  }));

  const form = document.querySelector('#waitlist-form');
  form?.addEventListener('submit', async (event) => {
    event.preventDefault();
    document.querySelectorAll('.error').forEach((error) => error.textContent = '');
    const name = form.elements.name;
    const email = form.elements.email;
    const privacyConsent = form.elements.privacyConsent;
    let valid = true;
    if (!name.value.trim()) { document.querySelector('[data-error-for="name"]').textContent = 'Please enter your name.'; valid = false; }
    if (!email.validity.valid || !email.value.trim()) { document.querySelector('[data-error-for="email"]').textContent = 'Please enter a valid email.'; valid = false; }
    if (!privacyConsent.checked) { document.querySelector('[data-error-for="privacy-consent"]').textContent = 'Please agree to receive updates about Buzzing Java.'; valid = false; }
    if (!form.querySelector('input[name="party"]:checked')) { document.querySelector('[data-error-for="party"]').textContent = 'Please choose one option.'; valid = false; }
    if (!valid) return;
    const submit = form.querySelector('button[type="submit"]');
    const success = form.querySelector('.form-success');
    submit.disabled = true;
    success.classList.remove('form-error');
    success.innerHTML = '<strong>You are on the list.</strong><span>We will keep you posted as launch gets closer.</span>';
    success.hidden = false;
    try {
      const partyInterest = form.querySelector('input[name="party"]:checked').value;
      const utmSource = readStoredUtmValue('utm_source') || 'direct';
      const response = await submitWaitlist(new FormData(form));
      if (typeof umami !== 'undefined' && typeof umami.track === 'function') {
        try {
          umami.track('waitlist_signup', { partyInterest, utmSource });
        } catch (error) {
          console.warn('Unable to track waitlist signup:', error);
        }
      }
      const countResponse = await fetch(apiUrl('/api/waitlist/count'));
      if (countResponse.ok) updateWaitlistCounter(await countResponse.json());
      form.reset();
      const other = form.querySelector('#other-expectation');
      other.hidden = true;
      other.required = false;
      success.hidden = true;
    } catch (error) {
      console.error('Waitlist join request failed:', error);
      if (typeof umami !== 'undefined' && typeof umami.track === 'function') {
        try {
          umami.track('waitlist_signup_failed', {
            reason: error instanceof Error ? error.message : 'unknown_error'
          });
        } catch (trackingError) {
          console.warn('Unable to track waitlist signup failure:', trackingError);
        }
      }
      success.classList.add('form-error');
      success.innerHTML = '<strong>We could not join you to the list.</strong><span>Please try again in a moment.</span>';
      success.hidden = false;
    } finally {
      submit.disabled = false;
    }
  });

  function updateWaitlistCounter(response) {
    const counter = document.querySelector('.counter');
    if (!counter) return;
    if (!Number.isFinite(response.count) || response.count <= 0) {
      counter.hidden = true;
      return;
    }
    counter.hidden = false;
    counter.textContent = `${response.count} Java builders are already waiting.`;
  }

  async function submitWaitlist(formData) {
    const submittedData = {};
    for (const [key, value] of formData.entries()) {
      if (key in submittedData) {
        submittedData[key] = Array.isArray(submittedData[key])
          ? [...submittedData[key], value]
          : [submittedData[key], value];
      } else if (key === 'expectations') {
        submittedData[key] = [value];
      } else {
        submittedData[key] = value;
      }
    }

    const payload = {
      ...submittedData,
      privacyConsent: formData.has('privacyConsent'),
      utmSource: readStoredUtmValue('utm_source') || '',
      utmMedium: readStoredUtmValue('utm_medium') || '',
      utmCampaign: readStoredUtmValue('utm_campaign') || ''
    };

    console.log('Waitlist form data:', payload);
    const response = await fetch(apiUrl('/api/waitlist'), {
      method: 'POST',
      headers: {'Content-Type': 'application/json'},
      body: JSON.stringify(payload)
    });
    if (!response.ok) throw new Error('Unable to join waitlist');
    return response.json();
  }
})();
