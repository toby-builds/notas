/* Listo para pegar en el worker de Notas (produccion). Hoy corre suelto en la
   cuenta de pruebas; esto es la version para el servidor de verdad.
   Diferencias con el de pruebas: la ruta es /transcribir dentro del mismo worker
   y el permiso se comprueba con el token que ya usa la app para hablar con su
   servidor (AUTH), no con un token aparte en config.js. */
const MODELO = '@cf/openai/whisper-large-v3-turbo';
const CORS = {
  'access-control-allow-origin': '*',
  'access-control-allow-headers': 'content-type, x-token',
  'access-control-allow-methods': 'POST, GET, OPTIONS',
};
const json = (o, st = 200) => new Response(JSON.stringify(o), {status: st, headers: {'content-type': 'application/json; charset=utf-8', ...CORS}});

function aBase64(u8) {
  let s = '';
  const paso = 0x8000;
  for (let i = 0; i < u8.length; i += paso) {
    s += String.fromCharCode.apply(null, u8.subarray(i, i + paso));
  }
  return btoa(s);
}

export default {
  async fetch(req, env) {
    const url = new URL(req.url);
    if (req.method === 'OPTIONS') return new Response(null, {status: 204, headers: CORS});
    if (url.pathname === '/salud') return json({ok: true, modelo: MODELO});
    if (url.pathname !== '/transcribir' || req.method !== 'POST') return json({error: 'ruta'}, 404);
    if ((req.headers.get('x-token') || '') !== (env.TOKEN || '-')) return json({error: 'token'}, 401);
    const buf = new Uint8Array(await req.arrayBuffer());
    if (!buf.length) return json({error: 'sin audio'}, 400);
    if (buf.length > 25 * 1024 * 1024) return json({error: 'audio muy grande'}, 413);
    const b = aBase64(buf);
    if (url.searchParams.get('combos') === '1') {
      const out = {};
      const variantes = {
        soloAudio: {audio: b},
        conIdioma: {audio: b, language: 'es'},
        conTarea: {audio: b, task: 'transcribe'},
        conVad: {audio: b, vad_filter: true},
      };
      for (const k of Object.keys(variantes)) {
        try { const r = await env.AI.run(MODELO, variantes[k]); out[k] = {ok: true, t: String(r.text || '').slice(0, 40)}; }
        catch (e) { out[k] = {ok: false, e: String((e && e.message) || e).slice(0, 130)}; }
      }
      return json(out);
    }
    const t0 = Date.now();
    try {
      const r = await env.AI.run(MODELO, {audio: b, task: 'transcribe', language: 'es'});
      return json({text: String(r.text || '').trim(), palabras: r.word_count ?? null, ms: Date.now() - t0, bytes: buf.length});
    } catch (e) {
      const msg = String((e && e.message) || e);
      const cuota = /quota|neuron|exceed|limit|429|capacity|rate/i.test(msg);
      return json({error: msg, cuota}, cuota ? 429 : 502);
    }
  },
};
