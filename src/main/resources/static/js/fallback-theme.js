(() => {
  const toggle = document.querySelector('[data-theme-toggle]');
  const setTheme = (theme) => {
    document.documentElement.dataset.theme = theme;
    try { localStorage.setItem('buzzingjava-theme', theme); } catch (_) {}
    toggle.querySelector('[data-theme-label]').textContent = theme === 'dark' ? 'Light' : 'Dark';
    toggle.setAttribute('aria-label', theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme');
  };
  setTheme(document.documentElement.dataset.theme);
  toggle.addEventListener('click', () => {
    setTheme(document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark');
  });
})();
