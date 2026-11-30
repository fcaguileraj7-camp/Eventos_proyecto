const BASE = 'http://localhost:8080/api';

export function getToken() {
  return localStorage.getItem('token');
}

export function getUser() {
  const token = getToken();
  if (!token) return null;
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const { roles, exp } = JSON.parse(atob(payload));
    const { email } = JSON.parse(localStorage.getItem('user'));
    if (exp > Date.now() / 1000 && Array.isArray(roles)) {
      if (roles.includes('ADMIN')) return { email, rol: 'ADMIN' };
      if (roles.includes('CLIENTE')) return { email, rol: 'CLIENTE' };
    }
  } catch {
    // Una sesión incompleta requiere un nuevo inicio de sesión.
  }
  clearSession();
  return null;
}

export function saveSession(tokenResponse, email) {
  localStorage.setItem('token', tokenResponse.accessToken);
  localStorage.setItem('user', JSON.stringify({ email }));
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

  if (res.status === 401 && token) {
    clearSession();
    location.href = 'index.html';
    throw new Error('La sesión ha caducado.');
  }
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
