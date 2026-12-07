/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.partner.response.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * DTO class for upload certificate response.
 * 
 * @author Nagarjuna 
 * @since 1.2.0
 *
 */
@Data
public class PartnerCertificateResponseDto {
    
    /**
	 * Field for certificate
	 */
	private String signedCertificateData;
	
	/**
	 * Field for certificateId
	 */
    private String certificateId;
    
    /**
	 * Field for Response time
	 */
	private LocalDateTime timestamp;

}