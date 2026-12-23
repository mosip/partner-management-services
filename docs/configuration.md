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

## Spring Boot 4 changes (MOSIP-45835)
* `spring.http.converters.preferred-json-mapper=jackson2` ships in PMS `bootstrap.properties`; PMS keeps Jackson 2 for server and outbound JSON.
* In mosip-config: inline `server.max-http-request-header-size=10000000` and remove `server.max-http-header-size`; use `management.endpoint.{metrics,prometheus}.access=unrestricted` instead of `.enabled`; remove `management.metrics.export.prometheus.enabled` and `spring.datasource.initialization-mode`. Keep `spring.mvc.pathmatch.matching-strategy=ANT_PATH_MATCHER`.
