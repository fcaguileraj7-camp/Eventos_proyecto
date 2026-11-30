import { api, saveSession, getUser } from './api.js';

if (getUser()) location.href = 'eventos.html';

const tabs      = document.querySelectorAll('.auth-tab');
const forms     = document.querySelectorAll('.auth-form');
const alertBox  = document.getElementById('alert');

tabs.forEach(tab => {
  tab.addEventListener('click', () => {
    tabs.forEach(t => t.classList.remove('active'));
    forms.forEach(f => f.classList.add('hidden'));
    tab.classList.add('active');
    document.getElementById(`form-${tab.dataset.tab}`).classList.remove('hidden');
    hideAlert();
  });
});

function showAlert(msg, type = 'error') {
  alertBox.textContent = msg;
  alertBox.className = `alert alert-${type}`;
  alertBox.classList.remove('hidden');
}
function hideAlert() { alertBox.classList.add('hidden'); }

// LOGIN
document.getElementById('form-login').addEventListener('submit', async e => {
  e.preventDefault();
  hideAlert();
  const btn = e.target.querySelector('button[type=submit]');
  btn.disabled = true;
  try {
    const data = await api.post('/auth/login', {
      email:    e.target.email.value.trim(),
      password: e.target.password.value,
    });
    saveSession(data, e.target.email.value.trim());
    location.href = 'eventos.html';
  } catch (err) {
    showAlert(err.message);
  } finally {
    btn.disabled = false;
  }
});

// REGISTRO
document.getElementById('form-registro').addEventListener('submit', async e => {
  e.preventDefault();
  hideAlert();
  const btn = e.target.querySelector('button[type=submit]');
  btn.disabled = true;
  try {
    await api.post('/auth/registro', {
      nombre:   e.target.nombre.value.trim(),
      email:    e.target.email.value.trim(),
      password: e.target.password.value,
    });
    tabs[0].click();
    showAlert('Cuenta creada. Ahora inicia sesión.', 'success');
  } catch (err) {
    showAlert(err.message);
  } finally {
    btn.disabled = false;
  }
});
