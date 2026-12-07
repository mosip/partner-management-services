/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.dto;

import lombok.Data;


@Data
public class NotificationsFilterDto {

    private String certificateId;
    private String expiryDate;
    private String issuedBy;
    private String issuedTo;
    private String notificationStatus;
    private String notificationType;
    private Integer pageNo;
    private Integer pageSize;
    private String partnerDomain;
    private String createdFromDate;
    private String createdToDate;
    private String ftmId;
    private String make;
    private String model;
    private String apiKeyName;
    private String policyName;
    private String sbiId;
    private String sbiVersion;
    private String mispLicenseKeyName;
    private String mispPartnerId;
}
