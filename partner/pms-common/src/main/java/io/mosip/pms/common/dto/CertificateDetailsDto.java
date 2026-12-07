/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.dto;

import lombok.Data;

@Data
public class CertificateDetailsDto {
    private String certificateId;
    private String issuedBy;
    private String issuedTo;
    private String partnerId;
    private String partnerDomain;
    private String expiryDateTime;
    private String expiryPeriod;
    private String certificateType;
}
