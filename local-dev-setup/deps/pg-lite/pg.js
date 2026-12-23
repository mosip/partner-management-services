'use strict';
/*
 * LOCAL-ONLY minimal PostgreSQL client (wire protocol v3) used by the local WebSub and audit stubs (MOSIP-45836).
 * Zero npm dependencies: the stub containers are plain node:alpine images with no internet at runtime.
 * Supports trust / cleartext / md5 / SCRAM-SHA-256 authentication and the extended query protocol with text
 * parameters (so values are never spliced into SQL). One connection, queries are serialised and the connection
 * is re-opened after a failure. Test-only, never deploy.
 */
const net = require('net');
const crypto = require('crypto');

const hmac = (k, d) => crypto.createHmac('sha256', k).update(d).digest();
const sha256 = (d) => crypto.createHash('sha256').update(d).digest();
const i32 = (n) => { const b = Buffer.alloc(4); b.writeInt32BE(n); return b; };
const i16 = (n) => { const b = Buffer.alloc(2); b.writeInt16BE(n); return b; };
const cstr = (s) => Buffer.concat([Buffer.from(s, 'utf8'), Buffer.from([0])]);
const msg = (type, ...parts) => {
  const body = Buffer.concat(parts);
  return Buffer.concat([Buffer.from(type), i32(body.length + 4), body]);
};

function parseError(body) {
  const fields = {};
  let i = 0;
  while (i < body.length && body[i] !== 0) {
    const code = String.fromCharCode(body[i]);
    const end = body.indexOf(0, i + 1);
    fields[code] = body.subarray(i + 1, end).toString('utf8');
    i = end + 1;
  }
  return 'postgres error ' + (fields.C || '') + ': ' + (fields.M || 'unknown');
}

function parseRow(body) {
  const n = body.readInt16BE(0);
  const out = [];
  let o = 2;
  for (let c = 0; c < n; c++) {
    const l = body.readInt32BE(o);
    o += 4;
    if (l < 0) out.push(null);
    else { out.push(body.subarray(o, o + l).toString('utf8')); o += l; }
  }
  return out;
}

class PgClient {
  constructor(opts) {
    this.opts = opts;
    this.conn = null;
    this.chain = Promise.resolve();
  }

  /** runs one statement; params are strings/numbers/booleans/null. Resolves { rowCount, rows } (rows = arrays of text) */
  query(sql, params) {
    const run = () => this._queryOnce(sql, params || []);
    const p = this.chain.then(run, run);
    this.chain = p.catch(() => {});
    return p;
  }

  close() { if (this.conn) { this.conn.sock.destroy(); this.conn = null; } }

  _connect() {
    return new Promise((resolve, reject) => {
      const { host, port, user, password, database } = this.opts;
      const sock = net.createConnection({ host, port });
      let buf = Buffer.alloc(0);
      let state = 'auth';
      let scram = null;
      const conn = { sock, handler: null };
      const fail = (e) => {
        sock.destroy();
        if (this.conn === conn) this.conn = null;
        if (conn.handler) { const h = conn.handler; conn.handler = null; h.reject(e); } else if (state === 'auth') reject(e);
      };
      sock.setTimeout(15000, () => fail(new Error('postgres socket timeout')));
      sock.on('error', fail);
      sock.on('close', () => fail(new Error('postgres connection closed')));
      sock.on('connect', () => {
        const params = Buffer.concat([cstr('user'), cstr(user), cstr('database'), cstr(database), Buffer.from([0])]);
        sock.write(Buffer.concat([i32(params.length + 8), i32(196608), params]));
      });
      const onMessage = (type, body) => {
        if (state === 'auth') {
          if (type === 'E') return fail(new Error(parseError(body)));
          if (type === 'R') {
            const code = body.readInt32BE(0);
            if (code === 0) return undefined;
            if (code === 3) return sock.write(msg('p', cstr(password)));
            if (code === 5) {
              const inner = crypto.createHash('md5').update(password + user).digest('hex');
              const outer = crypto.createHash('md5').update(Buffer.concat([Buffer.from(inner), body.subarray(4, 8)])).digest('hex');
              return sock.write(msg('p', cstr('md5' + outer)));
            }
            if (code === 10) {
              const nonce = crypto.randomBytes(18).toString('base64');
              scram = { nonce, firstBare: 'n=,r=' + nonce };
              const first = Buffer.from('n,,' + scram.firstBare);
              return sock.write(msg('p', cstr('SCRAM-SHA-256'), i32(first.length), first));
            }
            if (code === 11) {
              const serverFirst = body.subarray(4).toString('utf8');
              const f = Object.fromEntries(serverFirst.split(',').map((x) => [x[0], x.slice(2)]));
              if (!f.r.startsWith(scram.nonce)) return fail(new Error('SCRAM nonce mismatch'));
              const salted = crypto.pbkdf2Sync(password, Buffer.from(f.s, 'base64'), parseInt(f.i, 10), 32, 'sha256');
              const clientKey = hmac(salted, 'Client Key');
              const finalNoProof = 'c=biws,r=' + f.r;
              const authMsg = scram.firstBare + ',' + serverFirst + ',' + finalNoProof;
              const sig = hmac(sha256(clientKey), authMsg);
              const proof = Buffer.from(clientKey.map((b, i) => b ^ sig[i])).toString('base64');
              scram.serverSig = hmac(hmac(salted, 'Server Key'), authMsg).toString('base64');
              return sock.write(msg('p', Buffer.from(finalNoProof + ',p=' + proof)));
            }
            if (code === 12) {
              const v = body.subarray(4).toString('utf8');
              if (v !== 'v=' + scram.serverSig) return fail(new Error('SCRAM server signature mismatch'));
              return undefined;
            }
            return fail(new Error('unsupported postgres auth method ' + code));
          }
          if (type === 'Z') {
            state = 'ready';
            sock.setTimeout(0);
            this.conn = conn;
            resolve(conn);
          }
          return undefined;
        }
        if (conn.handler) conn.handler.onMessage(type, body, () => { conn.handler = null; });
        return undefined;
      };
      sock.on('data', (d) => {
        buf = Buffer.concat([buf, d]);
        while (buf.length >= 5) {
          const len = buf.readInt32BE(1);
          if (buf.length < len + 1) break;
          const type = String.fromCharCode(buf[0]);
          const body = buf.subarray(5, len + 1);
          buf = buf.subarray(len + 1);
          onMessage(type, body);
        }
      });
    });
  }

  async _queryOnce(sql, params) {
    const conn = this.conn || (await this._connect());
    return new Promise((resolve, reject) => {
      let rowCount = 0;
      const rows = [];
      let error = null;
      conn.handler = {
        reject,
        onMessage: (type, body, done) => {
          if (type === 'C') {
            const m = /(\d+)\s*$/.exec(body.toString('utf8').replace(/\0$/, ''));
            rowCount = m ? parseInt(m[1], 10) : 0;
          } else if (type === 'D') rows.push(parseRow(body));
          else if (type === 'E') error = new Error(parseError(body));
          else if (type === 'Z') { done(); if (error) reject(error); else resolve({ rowCount, rows }); }
        },
      };
      const vals = params.map((p) => {
        if (p === null || p === undefined) return i32(-1);
        const b = Buffer.from(String(p), 'utf8');
        return Buffer.concat([i32(b.length), b]);
      });
      conn.sock.write(Buffer.concat([
        msg('P', cstr(''), cstr(sql), i16(0)),
        msg('B', cstr(''), cstr(''), i16(0), i16(params.length), ...vals, i16(0)),
        msg('E', cstr(''), i32(0)),
        msg('S'),
      ]));
    });
  }
}

module.exports = { PgClient };
