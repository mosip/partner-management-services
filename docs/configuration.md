# Partner Management Configuration Guide

## Property files
The configuration of the services is controlled by the following property files:
* `application-default.propertes`
* `partner-management-default.properties`

See [Module Configuration](https://docs.mosip.io/1.2.0/modules/module-configuration) for location of these files.

## Important configurations
|Property|Description|
|---|---|
|`mosip.kernel.idgenerator.misp.license-key-length`|misp license key length|
|`pmp.partner.partnerId.max.length`|partnerId max length|
|`mosip.pms.required.roles`|Roles that skip the partner ownership check on every API that performs it (partner, device, MISP and user APIs that take a partner id, and the partner/MISP searches). Default: `PARTNER_ADMIN`|
|`mosip.pms.required.roles.internalservices`|Comma-separated roles that skip the ownership check only on `GET /partners/{partnerId}/credentialtype/{credentialType}/policies` and `GET /partners/{partnerId}/bioextractors/{policyId}` (for example `CREDENTIAL_ISSUANCE`, the credential service role). The role must also be allowed by `mosip.role.pms.getpartnerscredentialtypepolicies` / `mosip.role.pms.getpartnersbioextractors`. Default: empty (no role skips the check)|
