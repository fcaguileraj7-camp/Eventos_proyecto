import { textoHtml } from './html.js';
import { api, requireAuth, getUser, clearSession } from './api.js';

if (!requireAuth()) throw new Error('no auth');

const user = getUser();
document.getElementById('nav-user').textContent = user.email;
document.getElementById('btn-logout').addEventListener('click', () => { clearSession(); location.href = 'index.html'; });

if (user.rol === 'ADMIN') {
  document.getElementById('nav-admin').classList.remove('hidden');
}

const grid    = document.getElementById('eventos-grid');
const spinner = document.getElementById('spinner');

function badgeClass(estado) {
  return { ACTIVO: 'badge-activo', CANCELADO: 'badge-cancelado', FINALIZADO: 'badge-finalizado' }[estado] ?? '';
}

function renderEvento(ev) {
  const fecha = new Date(ev.fechaHora).toLocaleString('es-ES', { dateStyle: 'medium', timeStyle: 'short' });
  return `
    <div class="evento-card">
      <span class="badge ${badgeClass(ev.estado)}">${ev.estado}</span>
      <h3>${textoHtml(ev.nombre)}</h3>
      <span class="lugar">📍 ${textoHtml(ev.lugar)}</span>
      <span class="fecha">🗓 ${fecha}</span>
      ${ev.descripcion ? `<p style="font-size:.85rem;color:var(--muted)">${textoHtml(ev.descripcion)}</p>` : ''}
      <div class="precios">
        <span>General $${Number(ev.precioGeneral).toFixed(2)}</span>
        <span>VIP $${Number(ev.precioVip).toFixed(2)}</span>
      </div>
      <div style="margin-top:.5rem">
        <span style="font-size:.8rem;color:var(--muted)">Aforo: ${ev.aforo}</span>
      </div>
      ${ev.estado === 'ACTIVO' ? `<button class="btn btn-primary" style="margin-top:.5rem" data-comprar="${ev.id}">Comprar ticket</button>` : ''}
    </div>`;
}

async function cargar() {
  spinner.classList.remove('hidden');
  try {
    const eventos = await api.get('/eventos');
    if (!eventos.length) {
      grid.innerHTML = '<div class="empty"><p>No hay eventos disponibles.</p></div>';
      return;
    }
    grid.innerHTML = eventos.map(renderEvento).join('');
    for (const boton of grid.querySelectorAll('[data-comprar]')) {
      boton.addEventListener('click', () => abrirCompra(eventos.find(ev => ev.id === Number(boton.dataset.comprar))));
    }
  } catch (err) {
    grid.innerHTML = `<div class="alert alert-error">${textoHtml(err.message)}</div>`;
  } finally {
    spinner.classList.add('hidden');
  }
}

cargar();

// ── Modal compra ──────────────────────────────────────────────
const modal        = document.getElementById('modal-compra');
const alertCompra  = document.getElementById('alert-compra');

function abrirCompra({ id, nombre, precioGeneral, precioVip }) {
  document.getElementById('compra-evento-nombre').textContent = nombre;
  document.getElementById('compra-evento-id').value = id;
  document.getElementById('compra-precio-general').textContent = Number(precioGeneral).toFixed(2);
  document.getElementById('compra-precio-vip').textContent = Number(precioVip).toFixed(2);
  alertCompra.classList.add('hidden');
  modal.classList.remove('hidden');
}

document.getElementById('modal-close').addEventListener('click', () => modal.classList.add('hidden'));
modal.addEventListener('click', e => { if (e.target === modal) modal.classList.add('hidden'); });

document.getElementById('form-compra').addEventListener('submit', async e => {
  e.preventDefault();
  alertCompra.classList.add('hidden');
  const btn = e.target.querySelector('button[type=submit]');
  btn.disabled = true;
  try {
    await api.post('/tickets', {
      eventoId:    Number(document.getElementById('compra-evento-id').value),
      asistenteId: Number(e.target.asistenteId.value),
      tipo:        e.target.tipo.value,
    });
    modal.classList.add('hidden');
    alert('¡Ticket comprado! Revisa "Mis tickets".');
  } catch (err) {
    alertCompra.textContent = err.message;
    alertCompra.className = 'alert alert-error';
    alertCompra.classList.remove('hidden');
  } finally {
    btn.disabled = false;
  }
});
