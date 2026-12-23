'use strict';
/*
 * LOCAL-ONLY token stub for the PMS local-run stack (MOSIP-45836). Zero npm dependencies.
 * Stands in for Keycloak (token, certs, userinfo, admin users/roles) and for the Kernel auth manager
 * (clientidsecretkey, useridPwd, validateToken). Signs with the TEST-ONLY key in ../keys: never deploy.
 *
 *   node server.js                  serve on PORT (default 8080)
 *   node server.js --mint-static    write static-tokens/*.jwt (exp 2100-01-01)
 *   node server.js --regen-keys     new TEST-ONLY RSA pair, then re-mint static tokens
 *
 * Environment: PORT, KEYS_DIR (default ../keys), ISS_BASE (default http://localhost, host-only issuer).
 */
const http = require('http');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const log = (m) => process.stdout.write(m + '\n');

const PORT = parseInt(process.env.PORT || '8080', 10);
const KEYS_DIR = process.env.KEYS_DIR || path.join(__dirname, '..', 'keys');
const ISS_BASE = process.env.ISS_BASE || 'http://localhost';
const PEM_FILE = path.join(KEYS_DIR, 'TEST-ONLY-jwt-signing.pem');
const JWKS_FILE = path.join(KEYS_DIR, 'TEST-ONLY-jwks.json');
const STATIC_DIR = path.join(__dirname, 'static-tokens');
const STATIC_EXP = 4102444800; // 2100-01-01T00:00:00Z
const TOKEN_TTL = 24 * 3600;
const PEM_BANNER = '# TEST-ONLY RSA key for the PMS local-run token stub. Test-only, never deploy, never use outside a laptop.\n';

const b64u = (b) => Buffer.from(b).toString('base64url');
const readJson = (name, fallback) => {
  try { return JSON.parse(fs.readFileSync(path.join(__dirname, name), 'utf8')); } catch (e) { return fallback; }
};

function regenKeys() {
  const pair = crypto.generateKeyPairSync('rsa', { modulusLength: 2048 });
  const jwk = pair.publicKey.export({ format: 'jwk' });
  const newKid = 'TEST-ONLY-' + crypto.createHash('sha256').update(jwk.n).digest('hex').slice(0, 12);
  fs.mkdirSync(KEYS_DIR, { recursive: true });
  fs.writeFileSync(PEM_FILE, PEM_BANNER + pair.privateKey.export({ type: 'pkcs8', format: 'pem' }));
  fs.writeFileSync(JWKS_FILE, JSON.stringify({ keys: [{ kty: 'RSA', alg: 'RS256', use: 'sig', kid: newKid, n: jwk.n, e: jwk.e }] }, null, 2) + '\n');
  log('regenerated ' + PEM_FILE + ' and ' + JWKS_FILE + ' kid=' + newKid);
}

let privateKey = null;
let kid = null;
let jwksText = null;
function loadKeys() {
  privateKey = crypto.createPrivateKey(fs.readFileSync(PEM_FILE));
  const jwks = JSON.parse(fs.readFileSync(JWKS_FILE, 'utf8'));
  kid = jwks.keys[0].kid;
  // Like real Keycloak, publish a second, non-signing (enc) key: with a single key jwks-rsa resolves a token that has
  // no kid to the signing key; with two keys it throws, and the adapter falls back to online validation (userinfo).
  const enc = crypto.generateKeyPairSync('rsa', { modulusLength: 2048 }).publicKey.export({ format: 'jwk' });
  jwks.keys.push({ kty: 'RSA', alg: 'RSA-OAEP', use: 'enc', kid: 'TEST-ONLY-enc-' + crypto.createHash('sha256').update(enc.n).digest('hex').slice(0, 12), n: enc.n, e: enc.e });
  jwksText = JSON.stringify(jwks);
}

function sign(payload) {
  const h = b64u(JSON.stringify({ alg: 'RS256', typ: 'JWT', kid }));
  const p = b64u(JSON.stringify(payload));
  const s = crypto.createSign('RSA-SHA256').update(h + '.' + p).sign(privateKey);
  return h + '.' + p + '.' + b64u(s);
}
function decode(token) {
  const parts = String(token || '').split('.');
  if (parts.length !== 3) return null;
  try {
    const claims = JSON.parse(Buffer.from(parts[1], 'base64url').toString('utf8'));
    const ok = crypto.createVerify('RSA-SHA256').update(parts[0] + '.' + parts[1]).verify(crypto.createPublicKey(privateKey), Buffer.from(parts[2], 'base64url'));
    if (!ok || (claims.exp && claims.exp < Date.now() / 1000)) return null;
    return claims;
  } catch (e) { return null; }
}
const uuidOf = (s) => {
  const h = crypto.createHash('sha1').update(String(s)).digest('hex');
  return [h.slice(0, 8), h.slice(8, 12), h.slice(12, 16), h.slice(16, 20), h.slice(20, 32)].join('-');
};

// ---- identities -------------------------------------------------------------------------------------------
const usersCfg = readJson('users.json', { users: {}, suffixRules: [] });
const clientsCfg = readJson('clients.json', { clients: {} });
const rolesCfg = readJson('roles.json', { roles: [] });
const store = { byId: new Map(), byName: new Map(), synth: new Map() }; // synth: id -> name of known identities not created via the API // users created through the Keycloak admin API

function ruleRoles(name) {
  for (const r of usersCfg.suffixRules || []) if (name.endsWith(r.suffix)) return r.roles;
  return null;
}
// Returns { name, roles, ... } or null. Assigned roles come first, then users.json entries, then suffix rules.
function findUser(name) {
  const stored = store.byName.get(name);
  const fixed = (usersCfg.users || {})[name];
  const rules = ruleRoles(name);
  if (!stored && !fixed && !rules) return null;
  let roles = [];
  if (stored && stored.roles.length) roles = stored.roles;
  else if (fixed) roles = fixed.roles || [];
  else if (rules) roles = rules;
  return { name, roles, stored, fixed, ruled: !!rules };
}
function passwordOk(u, pwd) {
  if (!pwd) return false;
  if (u.stored && u.stored.password != null) return u.stored.password === pwd;
  if (u.fixed) return u.fixed.password === pwd;
  return u.ruled; // rig users matched by a suffix rule: any non-empty password (local-only convenience)
}
function claimsFor(opts) {
  const now = Math.floor(Date.now() / 1000);
  return {
    exp: opts.exp || now + TOKEN_TTL, iat: now, jti: crypto.randomUUID(), iss: ISS_BASE + '/auth/realms/' + opts.realm,
    aud: ['mosip-pms-client', 'account'], sub: uuidOf(opts.username), typ: 'Bearer', azp: opts.clientId, clientId: opts.clientId,
    scope: 'profile email', preferred_username: opts.username, email: opts.username + '@local.test', email_verified: true,
    realm_access: { roles: opts.roles },
  };
}
const mint = (opts) => sign(claimsFor(opts));

// ---- HTTP helpers -----------------------------------------------------------------------------------------
function send(res, status, body, headers) {
  let text = '';
  if (body !== undefined) text = typeof body === 'string' ? body : JSON.stringify(body);
  res.writeHead(status, Object.assign({ 'Content-Type': 'application/json' }, headers || {}));
  res.end(text);
}
const cookie = (t) => ({ 'Set-Cookie': 'Authorization=' + t + '; Path=/; HttpOnly' });
function readBody(req) {
  return new Promise((resolve) => {
    const chunks = [];
    req.on('data', (c) => chunks.push(c));
    req.on('end', () => {
      const raw = Buffer.concat(chunks).toString('utf8');
      const ct = (req.headers['content-type'] || '').toLowerCase();
      try {
        if (ct.includes('application/x-www-form-urlencoded')) return resolve(Object.fromEntries(new URLSearchParams(raw)));
        return resolve(raw ? JSON.parse(raw) : {});
      } catch (e) { return resolve({}); }
    });
  });
}
function bearer(req) {
  const a = req.headers.authorization || '';
  if (/^Bearer /i.test(a)) return a.slice(7).trim();
  const m = /(?:^|;\s*)Authorization=([^;]+)/.exec(req.headers.cookie || '');
  return m ? decodeURIComponent(m[1]).replace(/^Bearer /i, '') : null;
}
function basicCreds(req) {
  const a = req.headers.authorization || '';
  if (!/^Basic /i.test(a)) return {};
  const pair = Buffer.from(a.slice(6), 'base64').toString('utf8').split(':');
  return { client_id: pair[0], client_secret: pair[1] };
}

// ---- Keycloak token endpoint -----------------------------------------------------------------------------
function clientOk(clientId, secret) {
  const c = (clientsCfg.clients || {})[clientId];
  if (!c) return null;
  if (c.public) return c;
  return c.secret === secret ? c : null;
}
function tokenBody(access, refresh) {
  const body = { access_token: access, expires_in: TOKEN_TTL, refresh_expires_in: refresh ? TOKEN_TTL : 0, token_type: 'Bearer', 'not-before-policy': 0, scope: 'profile email' };
  if (refresh) body.refresh_token = refresh;
  return body;
}
function tokenEndpoint(res, realm, form) {
  const invalidClient = { error: 'invalid_client', error_description: 'Invalid client or Invalid client credentials' };
  const client = clientOk(form.client_id, form.client_secret);
  if (form.grant_type === 'client_credentials') {
    if (!client || client.public) return send(res, 401, invalidClient);
    const t = mint({ realm, username: 'service-account-' + form.client_id, clientId: form.client_id, roles: client.roles || [] });
    return send(res, 200, tokenBody(t), cookie(t));
  }
  if (form.grant_type === 'password') {
    if (!client) return send(res, 401, invalidClient);
    const u = findUser(form.username || '');
    if (!u || !passwordOk(u, form.password)) return send(res, 401, { error: 'invalid_grant', error_description: 'Invalid user credentials' });
    const o = { realm, username: u.name, clientId: form.client_id, roles: u.roles };
    const t = mint(o);
    return send(res, 200, tokenBody(t, mint(o)), cookie(t));
  }
  return send(res, 400, { error: 'unsupported_grant_type', error_description: 'Unsupported grant_type' });
}

// ---- Kernel auth manager ---------------------------------------------------------------------------------
const athError = (res, status, msg) => send(res, status, { response: null, errors: [{ errorCode: 'KER-ATH-401', message: msg }] });
function authmanager(req, res, urlPath, body) {
  const r = body.request || {};
  if (/\/authenticate\/clientidsecretkey$/.test(urlPath)) {
    const c = clientOk(r.clientId, r.secretKey);
    if (!c || c.public) return athError(res, 401, 'Invalid client id or secret key');
    const t = mint({ realm: 'mosip', username: 'service-account-' + r.clientId, clientId: r.clientId, roles: c.roles || [] });
    return send(res, 200, { response: { status: 'success', message: 'Authentication successful', token: t }, errors: null }, cookie(t));
  }
  if (/\/authenticate\/(internal\/)?useridPwd$/.test(urlPath)) {
    const u = findUser(r.userName || '');
    if (!u || !passwordOk(u, r.password)) return athError(res, 401, 'Invalid user id or password');
    const t = mint({ realm: 'mosip', username: u.name, clientId: 'mosip-pms-client', roles: u.roles });
    return send(res, 200, { response: { status: 'success', message: 'Authentication successful', token: t }, errors: null }, cookie(t));
  }
  if (/\/authorize\/admin\/validateToken$/.test(urlPath)) {
    const claims = decode(bearer(req));
    if (!claims) return athError(res, 401, 'Invalid token');
    const roles = (claims.realm_access && claims.realm_access.roles) || [];
    return send(res, 200, { response: { userId: claims.preferred_username, userName: claims.preferred_username, mail: claims.email, name: claims.preferred_username, role: roles.join(','), mobile: null, langCode: null, rId: null }, errors: null });
  }
  return send(res, 404, { response: null, errors: [{ errorCode: 'KER-ATH-404', message: 'Not found' }] });
}

// ---- Keycloak admin REST (in-memory) ---------------------------------------------------------------------
const roleRep = (name) => ({ id: uuidOf('role:' + name), name, composite: false, clientRole: false, containerId: 'mosip' });
const userRep = (u) => ({ id: u.id, username: u.name, email: u.email, firstName: u.firstName, lastName: u.lastName, enabled: true, emailVerified: true, createdTimestamp: u.created });
function createUser(res, realm, body) {
  const name = String(body.username || '').toLowerCase();
  if (!name) return send(res, 400, { errorMessage: 'username is required' });
  if (store.byName.has(name)) return send(res, 409, { errorMessage: 'User exists with same username' });
  const cred = (body.credentials || []).find((c) => c.type === 'password');
  const u = { id: uuidOf('user:' + name), name, email: body.email || name + '@local.test', firstName: body.firstName, lastName: body.lastName, roles: [], password: cred ? cred.value : null, created: Date.now() };
  store.byId.set(u.id, u);
  store.byName.set(name, u);
  return send(res, 201, undefined, { Location: ISS_BASE + '/auth/admin/realms/' + realm + '/users/' + u.id });
}
function findUsers(res, query) {
  const name = (query.get('username') || '').toLowerCase();
  if (!name) return send(res, 200, [...store.byId.values()].map(userRep));
  const exact = query.get('exact') === 'true';
  const hits = [...store.byName.values()].filter((u) => (exact ? u.name === name : u.name.includes(name)));
  if (hits.length === 0 && exact && findUser(name)) { // known identity not created through the API: synthesise
    store.synth.set(uuidOf('user:' + name), name);
    return send(res, 200, [{ id: uuidOf('user:' + name), username: name, email: name + '@local.test', enabled: true, emailVerified: true }]);
  }
  return send(res, 200, hits.map(userRep));
}
function userSub(req, res, u, seg, body) {
  const m = req.method;
  if (seg.length === 2 && m === 'GET') return send(res, 200, userRep(u));
  if (seg.length === 2 && m === 'DELETE') { store.byId.delete(u.id); store.byName.delete(u.name); return send(res, 204); }
  if (seg[2] === 'reset-password' && m === 'PUT') { u.password = body.value; return send(res, 204); }
  if (seg[2] === 'role-mappings' && seg[3] === 'realm') {
    if (m === 'GET') return send(res, 200, u.roles.map(roleRep));
    const names = (Array.isArray(body) ? body : []).map((r) => r.name);
    if (m === 'POST') { for (const n of names) if (!u.roles.includes(n)) u.roles.push(n); return send(res, 204); }
    if (m === 'DELETE') { u.roles = u.roles.filter((n) => !names.includes(n)); return send(res, 204); }
  }
  return send(res, 404, { error: 'Not found' });
}
function admin(req, res, realm, rest, query, body) {
  const m = req.method;
  const seg = rest.split('/').filter(Boolean);
  if (!decode(bearer(req))) return send(res, 401, { error: 'HTTP 401 Unauthorized' });
  if (seg[0] === 'users' && seg.length === 1) {
    if (m === 'POST') return createUser(res, realm, body);
    if (m === 'GET') return findUsers(res, query);
  }
  if (seg[0] === 'users' && seg.length >= 2) {
    let u = store.byId.get(seg[1]);
    const synthName = store.synth.get(seg[1]);
    if (!u && synthName) { // known identity returned by search: delete is a no-op, anything else materialises it
      if (m === 'DELETE' && seg.length === 2) return send(res, 204);
      u = { id: seg[1], name: synthName, email: synthName + '@local.test', roles: [], password: null, created: Date.now() };
      store.byId.set(u.id, u);
      store.byName.set(u.name, u);
    }
    if (!u) return send(res, 404, { error: 'User not found' });
    return userSub(req, res, u, seg, body);
  }
  if (seg[0] === 'roles') {
    if (seg.length === 1 && m === 'GET') return send(res, 200, (rolesCfg.roles || []).map(roleRep));
    if (seg.length === 2 && m === 'GET') return send(res, 200, roleRep(decodeURIComponent(seg[1])));
    if (seg.length === 3 && seg[2] === 'users' && m === 'GET') {
      const r = decodeURIComponent(seg[1]);
      return send(res, 200, [...store.byId.values()].filter((u) => u.roles.includes(r)).map(userRep));
    }
  }
  return send(res, 404, { error: 'Not found' });
}

// ---- router ----------------------------------------------------------------------------------------------
async function handle(req, res) {
  const url = new URL(req.url, 'http://x');
  const p = url.pathname.replace(/\/+$/, '') || '/';
  if (p === '/health') return send(res, 200, { status: 'UP' });
  let m = /^\/auth\/realms\/([^/]+)\/protocol\/openid-connect\/(certs|token|userinfo)$/.exec(p);
  if (m && m[2] === 'certs') return send(res, 200, jwksText);
  if (m && m[2] === 'token' && req.method === 'POST') {
    const basic = basicCreds(req);
    const form = Object.assign({}, await readBody(req), basic.client_id ? basic : {});
    return tokenEndpoint(res, m[1], form);
  }
  if (m && m[2] === 'userinfo') {
    const c = decode(bearer(req));
    if (!c) return send(res, 401, { error: 'invalid_token' });
    return send(res, 200, { sub: c.sub, preferred_username: c.preferred_username, email: c.email, email_verified: true, realm_access: c.realm_access });
  }
  m = /^\/auth\/realms\/([^/]+)\/\.well-known\/openid-configuration$/.exec(p);
  if (m) {
    const b = ISS_BASE + '/auth/realms/' + m[1];
    return send(res, 200, { issuer: b, token_endpoint: b + '/protocol/openid-connect/token', jwks_uri: b + '/protocol/openid-connect/certs', userinfo_endpoint: b + '/protocol/openid-connect/userinfo' });
  }
  m = /^\/auth\/admin\/realms\/([^/]+)(\/.*)?$/.exec(p);
  if (m) return admin(req, res, m[1], m[2] || '', url.searchParams, await readBody(req));
  if (p.startsWith('/v1/authmanager/')) return authmanager(req, res, p, await readBody(req));
  return send(res, 404, { error: 'not found', path: p });
}

// ---- static tokens ---------------------------------------------------------------------------------------
function mintStatic() {
  const defs = [
    ['partner-admin', 'pms-111777', ['PARTNER_ADMIN', 'POLICYMANAGER']],
    ['ftm-provider', 'pms-111888', ['FTM_PROVIDER']],
  ];
  fs.mkdirSync(STATIC_DIR, { recursive: true });
  for (const d of defs) {
    fs.writeFileSync(path.join(STATIC_DIR, d[0] + '.jwt'), mint({ realm: 'mosip', username: d[1], clientId: 'mosip-pms-client', roles: d[2], exp: STATIC_EXP }) + '\n');
    log('wrote static-tokens/' + d[0] + '.jwt (' + d[1] + ', exp 2100-01-01)');
  }
}

if (process.argv.includes('--regen-keys')) { regenKeys(); loadKeys(); mintStatic(); process.exit(0); }
loadKeys();
if (process.argv.includes('--mint-static')) { mintStatic(); process.exit(0); }
http.createServer((req, res) => {
  handle(req, res).catch((e) => { log('token-stub error ' + e.message); send(res, 500, { error: 'internal' }); });
}).listen(PORT, () => log('token-stub listening on ' + PORT + ' (kid ' + kid + ')'));
