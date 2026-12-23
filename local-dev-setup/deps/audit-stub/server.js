'use strict';
/*
 * LOCAL-ONLY audit manager stand-in for the PMS local-run stack (MOSIP-45836). Zero npm dependencies.
 * POST /v1/auditmanager/audits (WireMock proxies it here) persists the AuditRequestDto into
 * mosip_audit.audit.app_audit_log the way kernel-auditmanager does, so the API TestRig audit checks find rows:
 *   log_id = random UUID, log_dtimes/cr_dtimes = now (UTC), log_desc = description, event_id/event_type/event_name,
 *   action_dtimes = actionTimeStamp, host_name, host_ip, session_user_id, session_user_name,
 *   app_id = applicationId, app_name = applicationName, module_id, module_name,
 *   ref_id = id, ref_id_type = idType, cr_by = createdBy.
 * Test-only, never deploy.
 */
const http = require('http');
const crypto = require('crypto');
const log = (m) => process.stdout.write(m + '\n');
const { PgClient } = require('/pglib/pg.js');

const PORT = parseInt(process.env.PORT || '8080', 10);
const pg = new PgClient({
  host: process.env.PG_HOST || 'postgres',
  port: parseInt(process.env.PG_PORT || '5432', 10),
  user: process.env.PG_USER || 'postgres',
  password: process.env.PG_PASSWORD || '',
  database: process.env.PG_DATABASE || 'mosip_audit',
});

// kernel AuditRequestDto (mosip/audit-manager kernel-auditmanager-api .../request/AuditRequestDto.java): field -> [@NotNull, min, max]
// in declaration order. id and idType are NOT @NotNull (only @Size(max = 64)); the entity columns ref_id/ref_id_type are nullable.
const FIELDS = [['eventId', true, 1, 64], ['eventName', true, 1, 128], ['eventType', true, 1, 64], ['actionTimeStamp', true, null, null],
  ['hostName', true, 1, 128], ['hostIp', true, 1, 256], ['applicationId', true, 1, 64], ['applicationName', true, 1, 128],
  ['sessionUserId', true, 1, 256], ['sessionUserName', false, 1, 128], ['id', false, 0, 64], ['idType', false, 0, 64],
  ['createdBy', true, 1, 256], ['moduleName', false, 0, 128], ['moduleId', false, 0, 64], ['description', false, 0, 2048]];
const TS_PATTERN = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{3}Z$/; // @JsonFormat "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"

const INSERT = 'INSERT INTO audit.app_audit_log (log_id, log_dtimes, log_desc, event_id, event_type, event_name, action_dtimes, '
  + 'host_name, host_ip, session_user_id, session_user_name, app_id, app_name, module_id, module_name, ref_id, ref_id_type, '
  + "cr_by, cr_dtimes) VALUES ($1, now() at time zone 'utc', $2, $3, $4, $5, $6::timestamp, $7, $8, $9, $10, $11, $12, $13, $14, "
  + "$15, $16, $17, now() at time zone 'utc')";

function reply(res, status, body) {
  res.writeHead(status, { 'Content-Type': 'application/json' });
  res.end(body === undefined ? '' : JSON.stringify(body));
}

function ts() { return new Date().toISOString(); } // ResponseWrapper.responsetime, yyyy-MM-dd'T'HH:mm:ss.SSS'Z' UTC

// ApiExceptionHandler.setErrors: id/version echoed from the request body (asText of a missing node is ""); response null.
function errorEnvelope(body, errors) {
  const node = body && typeof body === 'object' ? body : {};
  const txt = (v) => (v === undefined || v === null ? '' : String(v));
  return { id: txt(node.id), version: txt(node.version), responsetime: ts(), metadata: null, response: null, errors };
}

// AuditManagerController.addAudit: id/version from config defaults, errors explicitly set to null.
function okEnvelope() {
  return { id: 'mosip.kernel.auditmanager.addAudit', version: '1.0', responsetime: ts(), metadata: null, response: { status: true }, errors: null };
}

// Bean validation of @Valid RequestWrapper<AuditRequestDto> -> ApiExceptionHandler.methodArgumentNotValidException:
// one error per violated field, KER-AUD-001, message "<Capitalised request.field> <default message>".
function validate(wrapper) {
  const errs = [];
  const err = (field, msg) => errs.push({ errorCode: 'KER-AUD-001', message: 'Request.' + field + ' ' + msg });
  const r = wrapper.request;
  if (r === undefined || r === null) { errs.push({ errorCode: 'KER-AUD-001', message: 'Request must not be null' }); return errs; }
  for (const [k, notNull, min, max] of FIELDS) {
    const v = r[k];
    if (v === undefined || v === null) { if (notNull) err(k, 'must not be null'); continue; }
    if (k === 'actionTimeStamp') continue;
    if (v.length < min || v.length > max) err(k, 'size must be between ' + min + ' and ' + max);
  }
  return errs;
}

http.createServer((req, res) => {
  const url = new URL(req.url, 'http://x');
  if (url.pathname === '/health') return reply(res, 200, { status: 'UP' });
  if (req.method !== 'POST' || url.pathname.replace(/\/+$/, '') !== '/v1/auditmanager/audits') return reply(res, 404, { error: 'not found' });
  const chunks = [];
  req.on('data', (c) => chunks.push(c));
  req.on('end', async () => {
    let body;
    try { body = JSON.parse(Buffer.concat(chunks).toString('utf8')); } catch (e) { body = undefined; }
    // HttpMessageNotReadableException (bad JSON or actionTimeStamp not in the @JsonFormat pattern): HTTP 200, KER-AUD-002,
    // message = the Jackson exception text (exact text not reproduced: unverified).
    const badTs = body && body.request && body.request.actionTimeStamp !== undefined && body.request.actionTimeStamp !== null
      && (typeof body.request.actionTimeStamp !== 'string' || !TS_PATTERN.test(body.request.actionTimeStamp));
    if (body === undefined || body === null || typeof body !== 'object' || badTs) {
      return reply(res, 200, errorEnvelope(body, [{ errorCode: 'KER-AUD-002', message: 'JSON parse error: cannot deserialize audit request' }]));
    }
    const errs = validate(body);
    if (errs.length) {
      log('audit-stub rejected request: ' + errs.map((e) => e.message).join('; '));
      return reply(res, 200, errorEnvelope(body, errs));
    }
    const r = body.request;
    try {
      await pg.query(INSERT, [crypto.randomUUID(), r.description || null, r.eventId, r.eventType, r.eventName, r.actionTimeStamp,
        r.hostName, r.hostIp, r.sessionUserId, r.sessionUserName || null, r.applicationId, r.applicationName,
        r.moduleId || null, r.moduleName || null, r.id === undefined ? null : r.id, r.idType === undefined ? null : r.idType, r.createdBy]);
      return reply(res, 200, okEnvelope());
    } catch (e) {
      log('audit-stub insert failed: ' + e.message);
      // AuditHandlerImpl.addAudit swallows DataAccessException (returns false); the controller still answers status true.
      return reply(res, 200, okEnvelope());
    }
  });
  return undefined;
}).listen(PORT, () => log('audit-stub listening on ' + PORT));
