# Keymanager stub (low-mem mode only)

WireMock mappings that stand in for the real Key Manager when the stack runs with
`docker-compose.low-mem.yml` (no `full` profile, no keymanager container). Mounted read-only at
`/home/wiremock/mappings/keymanager-stub` of `mock-service` by the overlay only; the default and
`full` stacks never load these files (the real keymanager answers on `KEYMANAGER_PORT`).

All values are canned and **TEST-ONLY**. The certificates embedded in the mapping bodies belong to a
throw-away CA (`CN=TEST-ONLY Local Stub CA (MOSIP-45836)`, valid 100 years, private keys discarded) and
are not trusted by, or issued by, any MOSIP environment. Nothing is signed, encrypted or stored.

| Mapping file | Call made by PMS | Canned answer |
|---|---|---|
| `upload-ca-certificate.json` | `POST /v1/keymanager/uploadCACertificate` | `status: Upload Success` |
| `upload-partner-certificate.json` | `POST /v1/keymanager/uploadPartnerCertificate` | url-safe base64 chain (test partner cert first, then test CA), `certificateId: local-stub-<partnerId>` |
| `get-partner-certificate.json` | `GET /v1/keymanager/getPartnerCertificate/{id}` | test partner certificate (PEM) |
| `get-partner-signed-certificate.json` | `GET /v1/keymanager/getPartnerSignedCertificate/{id}` | test partner cert as CA-signed, test CA cert as MOSIP-signed |
| `get-ca-certificates.json` | `POST /v1/keymanager/getCaCertificates` | one ROOT summary |
| `get-ca-certificate-trust-path.json` | `GET /v1/keymanager/getCACertificateTrustPath/{id}` | base64 PKCS7 holding the test CA |
| `upload-other-domain-certificate.json` | `POST /v1/keymanager/uploadOtherDomainCertificate` | `status: Upload Success` |
| `encrypt.json`, `decrypt.json` | `POST /v1/keymanager/encrypt`, `/decrypt` | echo of `request.data` (no cryptography) |

Because the answers do not depend on the request, certificate content sent by a client is neither
validated nor persisted; use `--profile full` (real keymanager) to exercise real certificate handling.
