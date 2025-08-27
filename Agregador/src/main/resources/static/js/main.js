import { Api } from './api.js';

function el(sel) { return document.querySelector(sel); }
function li(children = []) { const x = document.createElement('li'); children.forEach(c => x.append(c)); return x; }
function span(text, cls) { const s = document.createElement('span'); s.textContent = text; if (cls) s.className = cls; return s; }
function btn(label, onClick, classes='btn') { const b = document.createElement('button'); b.className = classes; b.textContent = label; b.addEventListener('click', onClick); return b; }

async function loadColecciones() {
  const list = el('#colecciones-list');
  list.innerHTML = '';
  try {
    const cols = await Api.listarColecciones();
    if (!cols || cols.length === 0) {
      list.append(li([span('No hay colecciones', 'muted')]));
      return;
    }
    cols.forEach(c => {
      const nombre = c.TituloColeccion || c.IdColeccion || 'Colección';
      const item = li([
        span(nombre),
        btn('Ver hechos', async () => selectColeccion(c), 'btn')
      ]);
      list.append(item);
    });
  } catch (e) {
    list.append(li([span('Error al cargar colecciones: ' + e.message, 'status err')]));
  }
}

async function selectColeccion(c) {
  el('#coleccion-detalle').textContent = `Colección: ${c.TituloColeccion || c.IdColeccion}`;
  const ul = el('#hechos-de-coleccion');
  ul.innerHTML = '';
  try {
    const hechos = await Api.hechosDeColeccion(c.IdColeccion);
    if (!hechos || hechos.length === 0) {
      ul.append(li([span('Sin hechos en esta colección', 'muted')]));
      return;
    }
    hechos.forEach(h => {
      const label = h.titulo || h.id || 'Hecho';
      const origen = h.origen || '-';
      const item = li([
        span(label),
        span(origen, 'badge')
      ]);
      ul.append(item);
    });
  } catch (e) {
    ul.append(li([span('Error al cargar hechos: ' + e.message, 'status err')]));
  }
}

async function loadHechos() {
  const list = el('#hechos-list');
  list.innerHTML = '';
  try {
    const hechos = await Api.listarHechos();
    if (!hechos || hechos.length === 0) {
      list.append(li([span('No hay hechos', 'muted')]));
      return;
    }
    hechos.forEach(h => {
      const label = h.titulo || h.id || 'Hecho';
      list.append(li([span(label), span(h.origen || '-', 'badge')]));
    });
  } catch (e) {
    list.append(li([span('Error al cargar hechos: ' + e.message, 'status err')]));
  }
}

function bindFormSolicitud() {
  const form = el('#solicitud-form');
  const status = el('#solicitud-status');
  form.addEventListener('submit', async (ev) => {
    ev.preventDefault();
    status.className = 'status';
    status.textContent = 'Enviando…';

    const payload = {
      hechoId: el('#input-hecho-id').value.trim(),
      descripcion: el('#input-descripcion').value.trim(),
      contribuyenteId: el('#input-contribuyente-id').value.trim()
    };

    try {
      await Api.crearSolicitud(payload);
      status.textContent = 'Solicitud enviada';
      status.classList.add('ok');
      form.reset();
    } catch (e) {
      status.textContent = 'Error: ' + e.message;
      status.classList.add('err');
    }
  });
}

function main() {
  el('#btn-load-colecciones').addEventListener('click', loadColecciones);
  el('#btn-load-hechos').addEventListener('click', loadHechos);
  bindFormSolicitud();
}

document.addEventListener('DOMContentLoaded', main);
