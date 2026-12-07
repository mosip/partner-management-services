'use strict';
/*
 * LOCAL-ONLY WebSub hub stub for the PMS local-run stack (MOSIP-45836). Zero npm dependencies.
 * Accepts hub.mode register|unregister|subscribe|unsubscribe|publish on /hub and /hub/ with 202 and logs the topic.
 * On publish it also plays the IDA subscriber: the PMS event is written into the mosip_ida tables the way IDA
 * does after consuming it (partner_data, policy_data, api_key_data, partner_mapping, misp_license_data,
 * oidc_client_data), so the API TestRig DB checks find the data. The write happens before the 202 is sent, which
 * keeps the rig deterministic. A failed write is logged and never fails the publish. Needs PG_* env and /pglib.
 * Test-only, never deploy.
 */
const http = require('http');
const log = (m) => process.stdout.write(m + '\n');
const { PgClient } = require('/pglib/pg.js');

const PORT = parseInt(process.env.PORT || '8080', 10);
const ida = new PgClient({
  host: process.env.PG_HOST || 'postgres',
  port: parseInt(process.env.PG_PORT || '5432', 10),
  user: process.env.PG_USER || 'postgres',
  password: process.env.PG_PASSWORD || '',
  database: process.env.PG_DATABASE || 'mosip_ida',
});

function reply(res, status, body) {
  res.writeHead(status, { 'Content-Type': 'application/json' });
  res.end(body === undefined ? '' : JSON.stringify(body));
}

// PMS serialises LocalDateTime either as an ISO string or as [y, m, d, h, mi, s, nanos]
function toTimestamp(v) {
  if (v === null || v === undefined) return null;
  if (Array.isArray(v)) {
    const [y, mo, d, h = 0, mi = 0, s = 0, n = 0] = v;
    const p = (x, l = 2) => String(x).padStart(l, '0');
    return y + '-' + p(mo) + '-' + p(d) + 'T' + p(h) + ':' + p(mi) + ':' + p(s) + '.' + p(Math.floor(n / 1e6), 3);
  }
  return String(v);
}

const asText = (v) => (v === null || v === undefined ? null : (Array.isArray(v) ? v.join(',') : (typeof v === 'object' ? JSON.stringify(v) : String(v))));

/*
 * upsert(table, pk, cols): cols = [column, value, isTimestamp]. Null values are skipped so a status-only event
 * (for example OIDC_CLIENT_UPDATED, APIKEY_UPDATED) keeps the columns an earlier event filled.
 */
async function upsert(table, pk, cols) {
  const present = cols.filter(([, v]) => v !== null && v !== undefined);
  if (!present.some(([c]) => c === pk)) return;
  const names = present.map(([c]) => c).concat(['cr_by', 'cr_dtimes']);
  const holders = present.map(([, , ts], i) => '$' + (i + 1) + (ts ? '::timestamp' : '')).concat(["'IDA'", "now() at time zone 'utc'"]);
  const sets = present.filter(([c]) => c !== pk).map(([c]) => c + ' = EXCLUDED.' + c).concat(["upd_by = 'IDA'", "upd_dtimes = now() at time zone 'utc'"]);
  const sql = 'INSERT INTO ida.' + table + ' (' + names.join(', ') + ') VALUES (' + holders.join(', ') + ') ON CONFLICT (' + pk + ') DO UPDATE SET ' + sets.join(', ');
  await ida.query(sql, present.map(([, v]) => v));
}

const partner = (d) => d && upsert('partner_data', 'partner_id', [['partner_id', d.partnerId], ['partner_name', d.partnerName],
  ['certificate_data', d.certificateData], ['partner_status', d.partnerStatus]]);
const policy = (d) => d && upsert('policy_data', 'policy_id', [['policy_id', d.policyId], ['policy_data', asText(d.policy)],
  ['policy_name', d.policyName], ['policy_description', d.policyDescription], ['policy_status', d.policyStatus],
  ['policy_commence_on', toTimestamp(d.policyCommenceOn), true], ['policy_expires_on', toTimestamp(d.policyExpiresOn), true]]);
const apiKey = (d) => d && upsert('api_key_data', 'api_key_id', [['api_key_id', d.apiKeyId],
  ['api_key_commence_on', toTimestamp(d.apiKeyCommenceOn), true], ['api_key_expires_on', toTimestamp(d.apiKeyExpiresOn), true],
  ['api_key_status', d.apiKeyStatus]]);
const misp = (d) => d && upsert('misp_license_data', 'license_key', [['license_key', d.licenseKey], ['misp_id', d.mispId],
  ['misp_commence_on', toTimestamp(d.mispCommenceOn), true], ['misp_expires_on', toTimestamp(d.mispExpiresOn), true],
  ['misp_status', d.mispStatus]]);
const mapping = (p, pol, k) => p && pol && k && upsert('partner_mapping', 'api_key_id', [['api_key_id', k.apiKeyId],
  ['partner_id', p.partnerId], ['policy_id', pol.policyId]]);
const oidc = (c, p, pol) => c && upsert('oidc_client_data', 'oidc_client_id', [['oidc_client_id', c.clientId],
  ['oidc_client_name', c.clientName], ['partner_id', p && p.partnerId], ['policy_id', pol && pol.policyId],
  ['user_claims', asText(c.userClaims)], ['auth_context_refs', asText(c.authContextRefs)],
  ['client_auth_methods', asText(c.clientAuthMethods)], ['client_status', c.clientStatus]]);

// what IDA does with each PMS topic (data keys are the PartnerConstants of PMS)
const HANDLERS = {
  PARTNER_UPDATED: async (d) => { await partner(d.partnerData); },
  APIKEY_APPROVED: async (d) => {
    await partner(d.partnerData); await policy(d.policyData); await apiKey(d.apiKeyData);
    await mapping(d.partnerData, d.policyData, d.apiKeyData);
  },
  APIKEY_UPDATED: async (d) => { await apiKey(d.apiKeyData); },
  APIKEY_STATUS_UPDATED: async (d) => { await apiKey(d.apiKeyData); },
  APIKEY_EXPIRED: async (d) => { await apiKey(d.apiKeyData); },
  POLICY_UPDATED: async (d) => { await policy(d.policyData); },
  MISP_LICENSE_GENERATED: async (d) => { await policy(d.policyData); await misp(d.mispLicenseData); },
  MISP_LICENSE_UPDATED: async (d) => { await policy(d.policyData); await misp(d.mispLicenseData); },
  OIDC_CLIENT_CREATED: async (d) => { await partner(d.partnerData); await policy(d.policyData); await oidc(d.clientData, d.partnerData, d.policyData); },
  OIDC_CLIENT_UPDATED: async (d) => { await oidc(d.clientData, d.partnerData, d.policyData); },
};

async function consume(topic, raw) {
  const handler = HANDLERS[topic];
  if (!handler) return;
  let model;
  try { model = JSON.parse(raw || '{}'); } catch (e) { log('websub-stub: payload of ' + topic + ' is not JSON'); return; }
  const data = model && model.event && model.event.data;
  if (!data) return;
  try {
    await handler(data);
    log('websub-stub: ida data written for ' + topic);
  } catch (e) {
    log('websub-stub: ida data NOT written for ' + topic + ': ' + e.message);
  }
}

http.createServer((req, res) => {
  const url = new URL(req.url, 'http://x');
  const p = url.pathname.replace(/\/+$/, '');
  if (p === '/health') return reply(res, 200, { status: 'UP' });
  if (p !== '/hub') return reply(res, 404, { error: 'not found' });
  const chunks = [];
  req.on('data', (c) => chunks.push(c));
  req.on('end', async () => {
    const raw = Buffer.concat(chunks).toString('utf8');
    let f = {};
    try {
      f = (req.headers['content-type'] || '').includes('json') ? JSON.parse(raw || '{}') : Object.fromEntries(new URLSearchParams(raw));
    } catch (e) { f = {}; }
    const mode = f['hub.mode'] || url.searchParams.get('hub.mode') || '';
    const topic = f['hub.topic'] || url.searchParams.get('hub.topic') || '';
    log('websub-stub ' + req.method + ' mode=' + mode + ' topic=' + topic);
    if (!/^(register|unregister|subscribe|unsubscribe|publish)$/.test(mode)) return reply(res, 400, { error: 'unsupported hub.mode' });
    if (mode === 'publish') await consume(topic || (f && f.topic) || '', raw);
    return reply(res, 202);
  });
  return undefined;
}).listen(PORT, () => log('websub-stub listening on ' + PORT));
