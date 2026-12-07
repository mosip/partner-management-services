/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.dto;

import lombok.Data;

import java.util.List;

@Data
public class NotificationDetailsDto {
    private List<CertificateDetailsDto> certificateDetails;
    private List<FtmDetailsDto> ftmDetails;
    private List<SbiDetailsDto> sbiDetails;
    private List<ApiKeyDetailsDto> apiKeyDetails;
    private List<MISPLicenseKeyDetailsDto> mispLicenseKeyDetails;
}
