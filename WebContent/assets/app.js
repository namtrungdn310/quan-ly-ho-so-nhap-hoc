'use strict';
function updateAudience() {
  const audience = document.getElementById('audience');
  if (!audience) return;
  const studying = audience.value !== 'Người đi làm';
  document.querySelectorAll('[data-school]').forEach(el => {
    el.hidden = !studying;
    el.querySelectorAll('input').forEach(input => { input.required = studying; input.disabled = !studying; });
  });
}
document.getElementById('audience')?.addEventListener('change', updateAudience);
updateAudience();
function updateDecision() {
  const approval = document.querySelector('input[name="decision"]:checked');
  if (!approval) return;
  document.querySelectorAll('[data-approval]').forEach(el => {
    const enabled = approval.value === 'approve';
    el.hidden = !enabled;
    el.querySelectorAll('input').forEach(input => { input.disabled = !enabled; });
  });
}
document.querySelectorAll('input[name="decision"]').forEach(el => el.addEventListener('change', updateDecision));
updateDecision();
document.querySelectorAll('input[type="file"]').forEach(input => input.addEventListener('change', () => {
  const file = input.files[0];
  input.setCustomValidity(file && file.size > 5 * 1024 * 1024 ? 'Tệp đính kèm tối đa 5 MB.' : '');
  input.reportValidity();
}));
document.querySelectorAll('form[data-confirm]').forEach(form => form.addEventListener('submit', event => {
  if (!window.confirm(form.dataset.confirm)) event.preventDefault();
}));
