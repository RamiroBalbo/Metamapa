// API helper: asumiendo que el front se sirve desde el mismo host/puerto que el Agregador.
// Si necesitas cambiarlo, edita BASE_URL abajo.

const BASE_URL = window.location.origin; // mismo host/puerto

async function apiGet(path) {
  const res = await fetch(BASE_URL + path, {
    headers: { 'Accept': 'application/json' }
  });
  if (!res.ok) throw new Error(`GET ${path} -> ${res.status}`);
  return res.json();
}

async function apiPost(path, body) {
  const res = await fetch(BASE_URL + path, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Accept': 'application/json'
    },
    body: JSON.stringify(body)
  });
  if (!res.ok) throw new Error(`POST ${path} -> ${res.status}`);
  // algunos endpoints devuelven vacío; intenta parsear si hay JSON
  const text = await res.text();
  try { return text ? JSON.parse(text) : null; } catch(e) { return null; }
}

// Endpoints usados
const Api = {
  listarColecciones: () => apiGet('/colecciones'),
  hechosDeColeccion: (id) => apiGet(`/colecciones/${id}/hechos`),
  listarHechos: () => apiGet('/hechos'),
  crearSolicitud: (payload) => apiPost('/solicitudes', payload),
  getSolicitud: (id) => apiGet(`/solicitudes/${id}`)
};

export { Api };
