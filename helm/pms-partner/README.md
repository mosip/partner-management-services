# Partner Management

Helm chart for installing Partner Management Partner module.  The module is generally external facing for other partners to connect a receive events.

## TL;DR

```console
$ helm repo add mosip https://mosip.github.io
$ helm install my-release mosip/pms-partner
```
## Prerequisites

- Kubernetes 1.12+
- Helm 3.1.0
- PV provisioner support in the underlying infrastructure
- ReadWriteMany volumes for deployment scaling


## Routing

`pms-partner` runs the merged partner management service: the policy APIs of the former
`policy-management-service` are served by the same pod. The Istio VirtualService routes every prefix in
`istio.prefixes` to this service:

| Prefix | APIs |
|---|---|
| `/v1/partnermanager` | partner, device, OAuth/OIDC client, notification and MISP license APIs; actuator (`/v1/partnermanager/actuator/...`); Swagger UI (`/v1/partnermanager/swagger-ui.html`, groups `partner` and `policy`) |
| `/v1/policymanager` | policy and policy group APIs (URLs unchanged) |

`/v1/policymanager/actuator/**` and the `/v1/policymanager` Swagger URLs no longer exist; health, Prometheus and
Swagger for both API sets are under `/v1/partnermanager`.

The pod now also carries the policy traffic, but the chart defaults (`resources.limits.cpu: 700m`, heap
`-Xms2750M -Xmx2750M`) are the former partner-only values. Before the merge the two pods together had
1200m CPU and 5000M heap (pms-partner 700m / 2750M, pms-policy 500m / 2250M). Size `replicaCount`, `resources`
and `additionalResources.javaOpts` for your combined partner + policy load. Scheduled notification jobs run in
every replica (as before the merge).

## Upgrade from separate pms-partner and pms-policy charts

Release prerequisite (KL-PMS-MERGE-001): in `mosip-config`, `application-default.properties` line 36,
`mosip.pms.policymanager.url` must change from `http://pms-policy.pms` to `http://pms-partner.pms`. The in-cluster
consumers that use it are data-share (`PARTNER_POLICY`) and registration processor (`PMS`); their request paths
(`/v1/policymanager/...`) do not change. Change it only after the merged `pms-partner` serves `/v1/policymanager`
(step 2); a consumer restarted earlier would call the old partner pod and get 404.

1. Upgrade `pms-partner` to this chart version (pms-policy keeps serving its traffic meanwhile):
   ```console
   helm -n pms upgrade pms-partner mosip/pms-partner --version <version> \
     --set istio.corsPolicy.allowOrigins[0].prefix=https://<pmp-ui-host>
   ```
2. Wait until the merged pod is healthy:
   ```console
   kubectl -n pms rollout status deploy/pms-partner
   ```
   and check that `/v1/partnermanager/actuator/health` is `UP` and a `/v1/policymanager/...` API answers through
   the gateway.
3. Update `mosip-config` as above (no other config, database or Keycloak change is needed), then restart the
   consumers so they read the new URL:
   ```console
   kubectl -n datashare rollout restart deploy/datashare
   kubectl -n regproc rollout restart deploy   # registration processor stages that call PMS
   ```
   (namespaces and deployment names as in your installation).
4. Only then uninstall the old policy service (its VirtualService also claims `/v1/policymanager`):
   ```console
   helm -n pms delete pms-policy
   ```

Values change: `istio.prefix` (single string) is renamed to `istio.prefixes` (list). A value still passed as
`istio.prefix` (e.g. `--set istio.prefix=...` or an old override file) is routed in addition to `istio.prefixes`,
without duplicates; move it to `istio.prefixes` when you next edit your overrides.

## Rollback

No database change is involved, so rollback is a redeploy of the previous charts:

1. Reinstall the previous `pms-policy` chart version and wait for it to be ready.
2. Roll `pms-partner` back to its previous chart version (`helm -n pms rollback pms-partner <revision>`), which
   routes only `/v1/partnermanager` again.
3. Revert `mosip.pms.policymanager.url` in `mosip-config` to `http://pms-policy.pms`.
