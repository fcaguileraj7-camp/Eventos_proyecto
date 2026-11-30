import { textoHtml } from './html.js';
import { api, requireAuth, getUser, clearSession } from './api.js';

if (!requireAuth(['ADMIN'])) throw new Error('no auth');

const user = getUser();
document.getElementById('nav-user').textContent = user.email;
document.getElementById('btn-logout').addEventListener('click', () => { clearSession(); location.href = 'index.html'; });

// ── Tabs ──────────────────────────────────────────────────────
const tabBtns    = document.querySelectorAll('.tab-btn');
const tabPanels  = document.querySelectorAll('.tab-panel');

tabBtns.forEach(btn => {
  btn.addEventListener('click', () => {
    tabBtns.forEach(b => b.classList.remove('active'));
    tabPanels.forEach(p => p.classList.add('hidden'));
    btn.classList.add('active');
    document.getElementById(`panel-${btn.dataset.tab}`).classList.remove('hidden');
  });
});

function showAlert(id, msg, type = 'error') {
  const el = document.getElementById(id);
  el.textContent = msg;
  el.className = `alert alert-${type}`;
  el.classList.remove('hidden');
  setTimeout(() => el.classList.add('hidden'), 4000);
}

// ── EVENTOS ───────────────────────────────────────────────────
const eventosBody = document.getElementById('admin-eventos-body');

async function cargarEventos() {
  try {
    const lista = await api.get('/eventos');
    if (!lista.length) { eventosBody.innerHTML = '<tr><td colspan="5" style="text-align:center;color:var(--muted)">Sin eventos.</td></tr>'; return; }
    eventosBody.innerHTML = lista.map(ev => `
      <tr>
        <td>${ev.id}</td>
        <td>${textoHtml(ev.nombre)}</td>
        <td>${textoHtml(ev.lugar)}</td>
        <td>${new Date(ev.fechaHora).toLocaleString('es-ES', { dateStyle: 'short', timeStyle: 'short' })}</td>
        <td><span class="badge badge-${ev.estado.toLowerCase()}">${ev.estado}</span></td>
      </tr>`).join('');
  } catch (err) {
    eventosBody.innerHTML = `<tr><td colspan="5"><div class="alert alert-error">${textoHtml(err.message)}</div></td></tr>`;
  }
}

document.getElementById('form-evento').addEventListener('submit', async e => {
  e.preventDefault();
  const btn = e.target.querySelector('button[type=submit]');
  btn.disabled = true;
  try {
    await api.post('/eventos', {
      nombre:        e.target.nombre.value.trim(),
      descripcion:   e.target.descripcion.value.trim() || null,
      lugar:         e.target.lugar.value.trim(),
      fechaHora:     e.target.fechaHora.value,
      aforo:         Number(e.target.aforo.value),
      precioGeneral: Number(e.target.precioGeneral.value),
      precioVip:     Number(e.target.precioVip.value),
    });
    e.target.reset();
    showAlert('alert-evento', 'Evento creado correctamente.', 'success');
    cargarEventos();
  } catch (err) {
    showAlert('alert-evento', err.message);
  } finally {
    btn.disabled = false;
  }
});

// ── ASISTENTES ────────────────────────────────────────────────
const asistentesBody = document.getElementById('admin-asistentes-body');

async function cargarAsistentes() {
  try {
    const lista = await api.get('/asistentes');
    if (!lista.length) { asistentesBody.innerHTML = '<tr><td colspan="5" style="text-align:center;color:var(--muted)">Sin asistentes.</td></tr>'; return; }
    asistentesBody.innerHTML = lista.map(a => `
      <tr>
        <td>${a.id}</td>
        <td>${textoHtml(a.nombre)} ${textoHtml(a.apellido)}</td>
        <td>${textoHtml(a.documento)}</td>
        <td>${textoHtml(a.email)}</td>
        <td>${textoHtml(a.telefono ?? '—')}</td>
      </tr>`).join('');
  } catch (err) {
    asistentesBody.innerHTML = `<tr><td colspan="5"><div class="alert alert-error">${textoHtml(err.message)}</div></td></tr>`;
  }
}

document.getElementById('form-asistente').addEventListener('submit', async e => {
  e.preventDefault();
  const btn = e.target.querySelector('button[type=submit]');
  btn.disabled = true;
  try {
    await api.post('/asistentes', {
      nombre:    e.target.nombre.value.trim(),
      apellido:  e.target.apellido.value.trim(),
      documento: e.target.documento.value.trim(),
      email:     e.target.email.value.trim(),
      telefono:  e.target.telefono.value.trim() || null,
    });
    e.target.reset();
    showAlert('alert-asistente', 'Asistente registrado.', 'success');
    cargarAsistentes();
  } catch (err) {
    showAlert('alert-asistente', err.message);
  } finally {
    btn.disabled = false;
  }
});

// ── TICKETS (admin) ───────────────────────────────────────────
const ticketsBody = document.getElementById('admin-tickets-body');

async function cargarTickets() {
  try {
    const lista = await api.get('/tickets');
    if (!lista.length) { ticketsBody.innerHTML = '<tr><td colspan="6" style="text-align:center;color:var(--muted)">Sin tickets.</td></tr>'; return; }
    ticketsBody.innerHTML = lista.map(t => `
      <tr>
        <td><code style="font-size:.8rem">${t.codigo}</code></td>
        <td>${textoHtml(t.eventoNombre)}</td>
        <td>${textoHtml(t.asistenteNombre)}</td>
        <td>${t.tipo}</td>
        <td>$${Number(t.precio).toFixed(2)}</td>
        <td>${t.estado}</td>
      </tr>`).join('');
  } catch (err) {
    ticketsBody.innerHTML = `<tr><td colspan="6"><div class="alert alert-error">${textoHtml(err.message)}</div></td></tr>`;
  }
}

document.getElementById('form-ticket').addEventListener('submit', async e => {
  e.preventDefault();
  const btn = e.target.querySelector('button[type=submit]');
  btn.disabled = true;
  try {
    await api.post('/tickets', {
      eventoId:    Number(e.target.eventoId.value),
      asistenteId: Number(e.target.asistenteId.value),
      tipo:        e.target.tipo.value,
    });
    e.target.reset();
    showAlert('alert-ticket', 'Ticket creado.', 'success');
    cargarTickets();
  } catch (err) {
    showAlert('alert-ticket', err.message);
  } finally {
    btn.disabled = false;
  }
});

// Carga inicial
cargarEventos();
cargarAsistentes();
cargarTickets();
