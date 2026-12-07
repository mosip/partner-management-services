-- TEST-ONLY static Key Manager seed (MOSIP-45836). Local-run stack only; never use anywhere else.
-- PAIRED with ../../keys/TEST-ONLY-pms-keymanager-ks.p12 (PKCS12, password local-test-only): key_alias rows name the
-- keys inside that keystore, so the two files must be regenerated together (see ../../keys/README.md).
-- Contents: key_alias (ROOT, PMS, PMS/PII-DATA) and key_store (the PMS/PII-DATA certificate; ROOT and PMS keys live
-- only in the keystore). key_policy_def is loaded from keymgr-key_policy_def.csv by init.sh.
-- Idempotent: every INSERT is ON CONFLICT DO NOTHING. Applied by deps/db/init.sh unless KM_STATIC_SEED=false.
SET search_path TO keymgr, pg_catalog;
INSERT INTO keymgr.key_alias (id, app_id, ref_id, key_gen_dtimes, key_expire_dtimes, status_code, lang_code, cr_by, cr_dtimes, upd_by, upd_dtimes, is_deleted, del_dtimes, cert_thumbprint, uni_ident) VALUES ('f8e006f3-ac5d-49b9-b6d6-b6ad3e663214', 'ROOT', '', '2026-12-01 09:50:41.766203', '2034-11-29 09:50:41.766203', NULL, NULL, 'SYSTEM', '2026-12-01 09:50:42.52276', NULL, NULL, false, NULL, 'CA2B2AF9A0854655BD6B11A879C514904E5305BE9DCF2A39B62F791780C43C6A', 'A4E1D6F069CB4FCFFB677D64C30100271AF082C5') ON CONFLICT DO NOTHING;
INSERT INTO keymgr.key_alias (id, app_id, ref_id, key_gen_dtimes, key_expire_dtimes, status_code, lang_code, cr_by, cr_dtimes, upd_by, upd_dtimes, is_deleted, del_dtimes, cert_thumbprint, uni_ident) VALUES ('8bc07ad7-1eb4-4956-9b5f-d9abfadbb8a2', 'PMS', '', '2026-12-01 09:50:42.768515', '2030-11-30 09:50:42.768515', NULL, NULL, 'SYSTEM', '2026-12-01 09:50:43.168336', NULL, NULL, false, NULL, '21D5887E6761140A81605AAB409A2B6E0A74D92687405B77970190949153F3DA', 'C6FF88DA259302F6634B8FB518A94DCAC99BF37E') ON CONFLICT DO NOTHING;
INSERT INTO keymgr.key_alias (id, app_id, ref_id, key_gen_dtimes, key_expire_dtimes, status_code, lang_code, cr_by, cr_dtimes, upd_by, upd_dtimes, is_deleted, del_dtimes, cert_thumbprint, uni_ident) VALUES ('ba80959f-fc48-43e9-9836-1e6ca309867d', 'PMS', 'PII-DATA', '2026-12-01 09:50:49.656122', '2030-11-30 09:50:49.656122', NULL, NULL, 'SYSTEM', '2026-12-01 09:50:49.999521', NULL, NULL, false, NULL, '135AEA9A513ECF14F73300C66F9F4F275F8B9FB23EEA966CAC6F077AC4778276', '9AD8C3408497258132809588F2F16B939D7B3DCD') ON CONFLICT DO NOTHING;
INSERT INTO keymgr.key_store (id, master_key, private_key, certificate_data, cr_by, cr_dtimes, upd_by, upd_dtimes, is_deleted, del_dtimes) VALUES ('ba80959f-fc48-43e9-9836-1e6ca309867d', '8bc07ad7-1eb4-4956-9b5f-d9abfadbb8a2', 'TKHN0MSwYpIRxxoVcxnXs4UmgA3PPFHhqu8WGxdJLebUZa140gs-U5B3MRDIGCXsPDaC6NQiyLe7eQ3QP1Zb_a_jt9SxNjOgXjy7hS8USwyYZS4Nm3t7rq3-7S7S7wgovmp_YUj86RJkqCI3C4Wi_9YlA8iURimfI8XYAlkpujUUjjf_VJv03dW8jl5O5pgRgmA30-iVFaQLUjtTV5YwP8vC4RcK3GrjAbywY8Hx68bmD3inTtHzhT3yPmg-65LItjzW_zGLtaGKhmaHrmrRdfHKNDh_e7XlloMDAfnbi6_kfeOajI1kbqWM87yuaUk1iu8ggteeCcqYIn_n1r1WfyNLRVlfU1BMSVRURVIjOVNuTBVlLjiBnV6NLZA6bWzFae7ZrX_Y-gRMBmX9z8Ag0HBH-S1rkZA16yjFC5ht3bGeVd21CrOtkrUrE7zsy0iqvz_H3nRxaIIkaLOE7M0I4KE7_YHDZ9SY0YAPAKbYOvzuuAKy_jfX-w9jiAwfseWjbH34SdziZyO8AeYYzRV6RmJS9qFox-7bGQzzVZ4DoVLpp6exuOF9wFeFdNumzogfCN4fmb4lN9L3XgKhSlckiL9bRM9_mSNK4NZgpRrKc6dMA2lJdQ6Dqs94yYtVBX7yeQ0qP4pLQQ8NgjHaEFy-bnhlHTaKx8IKsalpWBtpQw_lJAv0Mk5zerlJnf_ZbVsbb721JEe-2MVgQ7sBPg2_k6B7uYfuTaT1ZnLDHrk_5RAJ4S2OHfTUYSzurqFaFe893A19nKM123CeBnadEyGx-vR8nhL_432QdwhHH6CkjOXzL5Fp3tkewplicdWsicFBUSrYdAwUEsx_skiI2Wvyf1BiKbpRuAYOhtW9YfMij2uVtto2efTymphb_UsBrydjNGqZ7NdrVd_QUVLkEZ9yAMka5Ioh6l5wPCMkcYKWI6NwFf1BLP2MQRJuuz9UY8u8WYJKnmvT5t1vSQXBWbWT7pUhBDM4sektqoeKZMuDWu6932q85_y-rdEQI5xOlJK1iKQMKGnOfkff30HufAUHkQkff-Iw9af1UG9PpODOSHa6QMnD0XBqqvGV8xe7BVJKz3gKXWXeHUprmcY5s0SMWdhWa_q2jinitiOUDBvroaHUmKF8welirDU4v_yKnG9qG5CtoJgcKI-SmArRbKEA89Qs_5UfPWkjoZaU32dQFN5icHsfyKpP58c1xPpB2_zGBaMNOeswcss5eTt-8zMVlfBIeMLu0H_g1eb7BMz7xyMtuotLPqcOh7uL8e9oU56gtE739bh4Sh7ZsQbdUwYQfXzF3cQU7lTY-5xJp0ndG2AJKap5j8ORtSWsMWFeTNRScrHKgarwCBrO8vbbE82GFNwwHVfidcUxUYH-yLPBcEDcG0luA4mevCIoDgAh8TbM4BkUM9KpKDeMuVPpfjsTXYy2ptzibWb0agbPZm5oV2FNK_Cr4O-uneCqZxgExRVn6oAe8DjPMaPY1Le9AKX_iRH7rYaPQ4e-dbWxkqqclpTXK94kFhBIeRngo4c9Ii4cEgNgECPc6hVG4nLxf2MF949CABN0Zq_7eHcOQpgc_hjucytlViMjCOvlltFJ72AUjiGfKZ--RY2jVRJiHquCBHHAZMVVIN3ec5bl14Nsz76dQ75esan9WfCJFu2d-7jNaP9jH9x-Bdib4pUQev0N3UNo1sgyXRtLUBgZGyoQu2BLF26UNWtiPdvN-j9Pp3V-aiH32JSvKENBpX4LGjntogGpSJ2nfpXiqvAIr6aIYq12RGwjoQwEGc8jgk-StfFAgWWas3Y-D4wFeWM5JeGLB1ssyC_l0utvtDw0IoVhZe90v6KlEgJpuLMQxm86U5Z0zOXPL48q6VkEiG5GlasUHE85JqreZN9MXj-HRDH8FCku6Sel6k2NhS-q94m7TmFN0Do6_VnFC7QVfCm2-aFFQysmyHuOGydb3zfvw43rAT2428s2IOJLau5UyrR0RQUuj9H06x4xxtDOdzdG5tC3TEfIL4OsXz9AFgJR01D__g', '-----BEGIN CERTIFICATE-----
MIIDoTCCAomgAwIBAgII3Ad5wZ+zMu8wDQYJKoZIhvcNAQELBQAwcDELMAkGA1UE
BhMCSU4xCzAJBgNVBAgMAktBMRIwEAYDVQQHDAlCQU5HQUxPUkUxDTALBgNVBAoM
BElJVEIxGjAYBgNVBAsMEU1PU0lQLVRFQ0gtQ0VOVEVSMRUwEwYDVQQDDAx3d3cu
bW9zaXAuaW8wHhcNMjYxMjAxMDk1MDQ5WhcNMzAxMTMwMDk1MDQ5WjBwMQswCQYD
VQQGEwJJTjELMAkGA1UECAwCS0ExEjAQBgNVBAcMCUJBTkdBTE9SRTENMAsGA1UE
CgwESUlUQjEaMBgGA1UECwwRTU9TSVAtVEVDSC1DRU5URVIxFTATBgNVBAMMDFBN
Uy1QSUktREFUQTCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAO8q4mC6
rOrtojy7AP+BlhqCgjG/c3xMGjzxeW06O7B08rdE6Vj0U39C2vP76TPjVm5CnO1O
uokaAVuwQ8zbGw4v779PQzSvcbze/bDX7rpjEXRcykr9kBrVDBMU4N8PeYg60t+T
I6g6S4ZEMQxnFCWcoocJLWXqgm1akA3r+AhPz4mxtCqBKliIYR7FnUv2zVJ5rvQl
uT7Ak2yS0z5S+V7psj10iFaLqMKwFfbW/Ww0giHGU45/DH6Ypyvc++SK9bLhL4qY
fhUqrn35AOKknO1/yFEgs/wIy0TgLoMJdUP/ENCJA3bgvzTreg6dU/RaObIpCVsJ
vzJlFSTxYCxd13UCAwEAAaM/MD0wDAYDVR0TAQH/BAIwADAdBgNVHQ4EFgQUfjHN
q/oFxoi6zOoA2mAu8KRhDcswDgYDVR0PAQH/BAQDAgUgMA0GCSqGSIb3DQEBCwUA
A4IBAQCHz4luogSSRFsYNCvLAUMESs9cAfsFy/nFqxYNYS4W3ret1W83RWND2VU6
XA93MgrjIi+pJisV7DQxfYb/ZyNwENB4k4HKFrzDfgu14KYv7LRErMmK5c2d+Bk2
UKbUbVsJT99PRfbtCZYyd9xPXfIkSJXUofBscDMLkXk6n9IWsoQygxRYpd8QKh5W
wy2tloHDtfvuGz8QwJ6oIQHp+H2KpF7QTvIlHAmmJDE51MpXtscIMzmEORgfuiPL
8Mg3SwjoAQCIxkDBneyxMQe/KU+mrM8szQjUUaShI7MTyxDZYU8fpoazKbshAo4J
EqByWa3IoLTVvcFrSm+AAxg9nLMo
-----END CERTIFICATE-----
', 'SYSTEM', '2026-12-01 09:50:49.991725', NULL, NULL, false, NULL) ON CONFLICT DO NOTHING;
