/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.manager.dto;

import lombok.Data;

@Data
public class PartnerFilterDto {
    private String partnerId;
    private String partnerTypeCode;
    private String organizationName;
    private String policyGroupName;
    private String certificateUploadStatus;
    private String emailAddress;
    private Boolean isActive;
    private String status;
}
