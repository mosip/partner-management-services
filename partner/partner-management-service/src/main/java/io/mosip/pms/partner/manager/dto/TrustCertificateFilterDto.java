/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.manager.dto;

import lombok.Data;

@Data
public class TrustCertificateFilterDto {

    private String caCertificateType;
    private String certificateId;
    private String partnerDomain;
    private String issuedTo;
    private String issuedBy;
    private Integer expiryPeriod;
}
