/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.util;

import io.mosip.pms.partner.constant.ErrorCode;
import io.mosip.pms.partner.exception.PartnerServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FeatureAvailabilityUtil {

    @Value("${mosip.pms.root.and.intermediate.certificates.available}")
    private boolean rootAndIntermediateCertsAvailable;

    @Value("${mosip.pms.oidc.client.available}")
    private boolean oidcClientAvailable;

    @Value("${mosip.pms.ca.signed.partner.certificate.available}")
    private boolean caSignedCertAvailable;

    @Value("${mosip.pms.oidc.client.additional.info.required}")
    private boolean oidcClientAdditionalInfoRequired;

    public void validateRootAndIntermediateCertificatesFeatureEnabled() {
        if (!rootAndIntermediateCertsAvailable) {
            throw new PartnerServiceException(
                    ErrorCode.ROOT_AND_INTERMEDIATE_CERTS_DISABLED.getErrorCode(),
                    ErrorCode.ROOT_AND_INTERMEDIATE_CERTS_DISABLED.getErrorMessage()
            );
        }
    }

    public void validateOidcClientFeatureEnabled() {
        if (!oidcClientAvailable) {
            throw new PartnerServiceException(
                    ErrorCode.OIDC_CLIENT_FEATURE_DISABLED.getErrorCode(),
                    ErrorCode.OIDC_CLIENT_FEATURE_DISABLED.getErrorMessage()
            );
        }
    }

    public void validateCaSignedPartnerCertificateFeatureEnabled() {
        if (!caSignedCertAvailable) {
            throw new PartnerServiceException(
                    ErrorCode.CA_SIGNED_CERT_DISABLED.getErrorCode(),
                    ErrorCode.CA_SIGNED_CERT_DISABLED.getErrorMessage()
            );
        }
    }

    public void validateOidcClientAdditionalInfoFeatureAvailable() {
        if (!oidcClientAdditionalInfoRequired) {
            throw new PartnerServiceException(
                    ErrorCode.OIDC_CLIENT_WITH_ADDITIONAL_INFO_FEATURE_DISABLED.getErrorCode(),
                    ErrorCode.OIDC_CLIENT_WITH_ADDITIONAL_INFO_FEATURE_DISABLED.getErrorMessage()
            );
        }
    }

}
