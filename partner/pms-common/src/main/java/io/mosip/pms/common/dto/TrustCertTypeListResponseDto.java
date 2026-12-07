/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.dto;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "Class representing All CA Certificate Data Response")
public class TrustCertTypeListResponseDto {
    private int pageNumber;
    private int pageSize;
    private long totalRecords;
    private int totalPages;
    private List<TrustCertificateSummaryDto> allPartnerCertificates;

}
