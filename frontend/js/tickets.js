import { textoHtml } from './html.js';
import { api, requireAuth, getUser, clearSession } from './api.js';

if (!requireAuth()) throw new Error('no auth');

const user = getUser();
document.getElementById('nav-user').textContent = user.email;
document.getElementById('btn-logout').addEventListener('click', () => { clearSession(); location.href = 'index.html'; });

if (user.rol === 'ADMIN') document.getElementById('nav-admin').classList.remove('hidden');

const tbody  = document.getElementById('tickets-body');
const spinner = document.getElementById('spinner');

function estadoBadge(estado) {
  const map = { ACTIVO: 'badge-activo', CANCELADO: 'badge-cancelado', USADO: 'badge-finalizado' };
  return `<span class="badge ${map[estado] ?? ''}">${estado}</span>`;
}

async function cargar() {
  spinner.classList.remove('hidden');
  try {
    const tickets = await api.get('/tickets/mios');
    if (!tickets.length) {
      tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;color:var(--muted)">No tienes tickets aún.</td></tr>';
      return;
    }
    tbody.innerHTML = tickets.map(t => `
      <tr>
        <td><code style="font-size:.8rem">${t.codigo}</code></td>
        <td>${textoHtml(t.eventoNombre)}</td>
        <td>${textoHtml(t.asistenteNombre)}</td>
        <td><span class="badge ${t.tipo === 'VIP' ? 'badge-activo' : ''}">${t.tipo}</span></td>
        <td>$${Number(t.precio).toFixed(2)}</td>
        <td>${estadoBadge(t.estado)}</td>
      </tr>`).join('');
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="6"><div class="alert alert-error">${textoHtml(err.message)}</div></td></tr>`;
  } finally {
    spinner.classList.add('hidden');
  }
}

cargar();
