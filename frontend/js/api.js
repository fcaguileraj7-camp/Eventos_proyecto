const BASE = 'http://localhost:8080/api';

export function getToken() {
  return localStorage.getItem('token');
}

export function getUser() {
  const raw = localStorage.getItem('user');
  return raw ? JSON.parse(raw) : null;
}

export function saveSession(tokenResponse, email) {
  localStorage.setItem('token', tokenResponse.accessToken);
  // Decodifica el payload del JWT para obtener el rol
  const payload = JSON.parse(atob(tokenResponse.accessToken.split('.')[1]));
  localStorage.setItem('user', JSON.stringify({ email, rol: payload.rol ?? payload.role ?? 'CLIENTE' }));
}

export function clearSession() {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
}

export function requireAuth(allowedRoles = []) {
  const user = getUser();
  if (!user) { location.href = 'index.html'; return false; }
  if (allowedRoles.length && !allowedRoles.includes(user.rol)) {
    location.href = 'eventos.html';
    return false;
  }
  return true;
}

async function request(method, path, body) {
  const headers = { 'Content-Type': 'application/json' };
  const token = getToken();
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const res = await fetch(`${BASE}${path}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (res.status === 401) { clearSession(); location.href = 'index.html'; return; }
  if (res.status === 204) return null;

  const data = await res.json().catch(() => null);
  if (!res.ok) {
    const msg = data?.detail ?? data?.message ?? `Error ${res.status}`;
    throw new Error(msg);
  }
  return data;
}

export const api = {
  get:    (path)        => request('GET',    path),
  post:   (path, body)  => request('POST',   path, body),
  put:    (path, body)  => request('PUT',    path, body),
  delete: (path)        => request('DELETE', path),
};
