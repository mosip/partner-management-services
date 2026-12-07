/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package io.mosip.pms.policy.util;

import java.util.regex.Pattern;

import io.mosip.pms.common.constant.ValidationErrorCode;
import io.mosip.pms.common.exception.RequestException;
import io.mosip.pms.common.validator.InputValidator;

/**
 * Input validator of the policy APIs. Same check and error as the shared
 * {@link InputValidator}, but with the policy regex
 * ({@code mosip.pms.policy.request.input.validation.regex}), because the
 * partner regex of the merged service also allows a backslash and the policy
 * APIs never did.
 */
public class PolicyInputValidator extends InputValidator {

	/** Property holding the policy input regex. */
	public static final String POLICY_INPUT_REGEX_KEY = "mosip.pms.policy.request.input.validation.regex";

	/** Regex of policy-management-service before the merge (no backslash). */
	public static final String DEFAULT_POLICY_INPUT_REGEX = "^[\\p{L}\\p{N}\\p{M}\\s.,@#&()\\-'?_!\":;=]+$";

	private final Pattern pattern;

	/**
	 * @param regex the regex every non-blank input must match
	 */
	public PolicyInputValidator(String regex) {
		this.pattern = Pattern.compile(regex);
	}

	/**
	 * Validates a request input.
	 *
	 * @param fieldName name of the field, used in the error message
	 * @param input     the value; null or blank is accepted
	 * @throws RequestException with {@link ValidationErrorCode#INVALID_INPUT_VALUE}
	 *                          when the value does not match
	 */
	@Override
	public void validateRequestInput(String fieldName, String input) {
		if (input != null && !input.isBlank() && !pattern.matcher(input).matches()) {
			throw new RequestException(ValidationErrorCode.INVALID_INPUT_VALUE.getErrorCode(),
					String.format(ValidationErrorCode.INVALID_INPUT_VALUE.getErrorMessage(), fieldName));
		}
	}
}
