// ヘッダーの時計 + 削除確認
(function () {
  const tag = 'ja-JP';
  const dateEl = document.getElementById('today-text');
  const clockEl = document.getElementById('clock-text');
  function tick() {
    const now = new Date();
    if (dateEl) dateEl.textContent = now.toLocaleDateString(tag, { year: 'numeric', month: 'long', day: 'numeric', weekday: 'short' });
    if (clockEl) clockEl.textContent = now.toLocaleTimeString(tag, { hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: false });
  }
  tick();
  setInterval(tick, 1000);

  document.querySelectorAll('form[data-confirm]').forEach(f => {
    f.addEventListener('submit', e => { if (!confirm(f.dataset.confirm)) e.preventDefault(); });
  });
})();
