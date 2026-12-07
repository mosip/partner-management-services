/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.util;

import java.io.IOException;
import java.net.URI;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.net.ssl.SSLContext;


import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.Header;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.ssl.TrustStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;
import com.google.gson.Gson;
import io.mosip.kernel.core.logger.spi.Logger;
import io.mosip.kernel.core.util.DateUtils;
import io.mosip.kernel.core.util.StringUtils;
import io.mosip.kernel.core.util.TokenHandlerUtil;
import io.mosip.pms.common.constant.ApiAccessibleExceptionConstant;
import io.mosip.pms.common.dto.Metadata;
import io.mosip.pms.common.dto.SecretKeyRequest;
import io.mosip.pms.common.dto.TokenRequestDTO;
import io.mosip.pms.common.exception.ApiAccessibleException;
import org.apache.hc.core5.ssl.SSLContexts;

@Component
public class RestUtil {

	private static final Logger logger = PMSLogger.getLogger(RestUtil.class);

	@Autowired
	private Environment environment;

	private static final String AUTHORIZATION = "Authorization=";
	private static final String BEARER = "Bearer ";

	/**
	 *
	 * @param <T>
	 * @param apiUrl
	 * @param pathsegments
	 * @param queryParamName
	 * @param queryParamValue
	 * @param mediaType
	 * @param requestType
	 * @param responseClass
	 * @return
	 */
	public <T> T postApi(String apiUrl, List<String> pathsegments, String queryParamName, String queryParamValue,
						 MediaType mediaType, Object requestType, Class<?> responseClass) {
		T result = null;
		UriComponentsBuilder builder = null;
		if (apiUrl != null)
			builder = UriComponentsBuilder.fromUriString(apiUrl);
		if (builder != null) {

			if (!((pathsegments == null) || (pathsegments.isEmpty()))) {
				for (String segment : pathsegments) {
					if (!((segment == null) || (("").equals(segment)))) {
						builder.pathSegment(segment);
					}
				}

			}
			if (!((queryParamName == null) || (("").equals(queryParamName)))) {
				String[] queryParamNameArr = queryParamName.split(",");
				String[] queryParamValueArr = queryParamValue.split(",");

				for (int i = 0; i < queryParamNameArr.length; i++) {
					builder.queryParam(queryParamNameArr[i], queryParamValueArr[i]);
				}
			}

			RestTemplate restTemplate;

			try {
				restTemplate = getRestTemplate();
				result = (T) restTemplate.postForObject(builder.toUriString(), setRequestHeader(requestType, mediaType),
						responseClass);
			} catch (Exception e) {
				logger.error("Error occurred while calling {}", builder.toUriString().toString(), e);
				throw new ApiAccessibleException(
						ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorCode(),
						ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorMessage());
			}
		}
		return result;
	}

	public <T> ResponseEntity<T> putApiV2(
			String apiUrl,
			List<String> pathSegments,
			Map<String, ?> queryParams,
			MediaType mediaType,
			Object requestBody,
			Class<T> responseClass) {

		try {
			UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(apiUrl);

			// Path segments
			Optional.ofNullable(pathSegments)
					.orElse(List.of())
					.stream()
					.filter(segment -> segment != null && !segment.isBlank())
					.forEach(builder::pathSegment);

			// Query parameters
			Optional.ofNullable(queryParams)
					.orElse(Map.of())
					.forEach(builder::queryParam);

			String uri = builder.build(true).toUriString();

			RestTemplate restTemplate = getRestTemplate();

			HttpEntity<?> requestEntity = setRequestHeader(requestBody, mediaType);

			return restTemplate.exchange(
					uri,
					HttpMethod.PUT,
					requestEntity,
					responseClass
			);

		} catch (Exception e) {
			logger.error("Error occurred while calling PUT API", e);
			throw new ApiAccessibleException(
					ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorCode(),
					ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorMessage()
			);
		}
	}

	public void putApi(String apiUrl, List<String> pathsegments, String queryParamName, String queryParamValue,
			MediaType mediaType, Object requestType, Class<?> responseClass) {
		
		UriComponentsBuilder builder = null;
		if (apiUrl != null)
			builder = UriComponentsBuilder.fromUriString(apiUrl);
		if (builder != null) {

			if (!((pathsegments == null) || (pathsegments.isEmpty()))) {
				for (String segment : pathsegments) {
					if (!((segment == null) || (("").equals(segment)))) {
						builder.pathSegment(segment);
					}
				}

			}
			if (!((queryParamName == null) || (("").equals(queryParamName)))) {
				String[] queryParamNameArr = queryParamName.split(",");
				String[] queryParamValueArr = queryParamValue.split(",");

				for (int i = 0; i < queryParamNameArr.length; i++) {
					builder.queryParam(queryParamNameArr[i], queryParamValueArr[i]);
				}
			}

			RestTemplate restTemplate;

			try {
				restTemplate = getRestTemplate();
				restTemplate.put(builder.toUriString(), setRequestHeader(requestType, mediaType),
						responseClass);
			} catch (Exception e) {
				logger.error("Error occurred while calling {}", builder.toUriString().toString(), e);
				throw new ApiAccessibleException(
						ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorCode(),
						ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorMessage());
			}
		}
	}

	/**
	 *
	 * @param <T>
	 * @param apiName
	 * @param pathsegments
	 * @param queryParamName
	 * @param queryParamValue
	 * @param responseType
	 * @return
	 */
	public <T> T getApi(String apiName, List<String> pathsegments, String queryParamName, String queryParamValue,
						Class<?> responseType) {
		String apiHostIpPort = environment.getProperty(apiName);
		T result = null;
		UriComponentsBuilder builder = null;
		UriComponents uriComponents = null;
		if (apiHostIpPort != null) {
			builder = UriComponentsBuilder.fromUriString(apiHostIpPort);
			if (!((pathsegments == null) || (pathsegments.isEmpty()))) {
				for (String segment : pathsegments) {
					if (!((segment == null) || (("").equals(segment)))) {
						builder.pathSegment(segment);
					}
				}
			}

			if (!((queryParamName == null) || (("").equals(queryParamName)))) {

				String[] queryParamNameArr = queryParamName.split(",");
				String[] queryParamValueArr = queryParamValue.split(",");
				for (int i = 0; i < queryParamNameArr.length; i++) {
					builder.queryParam(queryParamNameArr[i], queryParamValueArr[i]);
				}

			}
			uriComponents = builder.build(false).encode();
			RestTemplate restTemplate;

			try {
				restTemplate = getRestTemplate();
				result = (T) restTemplate
						.exchange(uriComponents.toUri(), HttpMethod.GET, setRequestHeader(null, null), responseType)
						.getBody();
			} catch (Exception e) {
				logger.error("Error occurred while calling {}", builder.toUriString().toString(), e);
				throw new ApiAccessibleException(
						ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorCode(),
						ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorMessage());
			}

		}
		return result;
	}

	/**
	 *
	 * @param <T>
	 * @param apiUrl
	 * @param pathsegments
	 * @param responseType
	 * @return
	 */
	public <T> T getApi(String apiUrl, Map<String, String> pathsegments, Class<?> responseType) {
		T result = null;
		UriComponentsBuilder builder = null;
		if (apiUrl != null) {
			validateApiUrlScheme(apiUrl);
			builder = UriComponentsBuilder.fromUriString(apiUrl);
			URI urlWithPath = builder.build(pathsegments);
			RestTemplate restTemplate;
			try {
				restTemplate = getRestTemplate();
				result = (T) restTemplate
						.exchange(urlWithPath, HttpMethod.GET, setRequestHeader(null, null), responseType).getBody();
			} catch (Exception e) {
				logger.error("Error occurred while calling {}", urlWithPath, e);
				throw new ApiAccessibleException(
						ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorCode(),
						ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorMessage());
			}

		}
		return result;
	}

	/**
	 *
	 *
	 * @param <T>
	 * @param apiUrl
	 * @param pathsegments
	 * @param responseType
	 * @return
	 */
	public <T> T getApiWithContentType(String apiUrl, Map<String, String> pathsegments, Class<?> responseType, MediaType mediaType) {
		T result = null;
		UriComponentsBuilder builder = null;
		if (apiUrl != null) {
			validateApiUrlScheme(apiUrl);
			builder = UriComponentsBuilder.fromUriString(apiUrl);
			URI urlWithPath = builder.build(pathsegments);
			RestTemplate restTemplate;
			try {
				restTemplate = getRestTemplate();
				result = (T) restTemplate
						.exchange(urlWithPath, HttpMethod.GET, setRequestHeader(null, mediaType), responseType).getBody();
			} catch (Exception e) {
				logger.error("Error occurred while calling {}", urlWithPath, e.getStackTrace());
				throw new ApiAccessibleException(
						ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorCode(),
						ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorMessage());
			}

		}
		return result;
	}

	/**
	 * Rejects any apiUrl that is not http/https, blocking scheme-based request
	 * forgery (e.g. file:, jar:) when a caller passes an externally influenced URL.
	 *
	 * @param apiUrl the URL to validate
	 */
	private void validateApiUrlScheme(String apiUrl) {
		String scheme = UriComponentsBuilder.fromUriString(apiUrl).build().getScheme();
		if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
			throw new ApiAccessibleException(ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorCode(),
					ApiAccessibleExceptionConstant.API_NOT_ACCESSIBLE_EXCEPTION.getErrorMessage());
		}
	}

	/**
	 *
	 * @return
	 * @throws KeyManagementException
	 * @throws NoSuchAlgorithmException
	 * @throws KeyStoreException
	 */
	public RestTemplate getRestTemplate() throws KeyManagementException, NoSuchAlgorithmException, KeyStoreException {
		TrustStrategy acceptingTrustStrategy = (X509Certificate[] chain, String authType) -> true;
		SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(null, acceptingTrustStrategy)
				.build();
		SSLConnectionSocketFactory csf = new SSLConnectionSocketFactory(sslContext);
        HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();

		var connnectionManagerBuilder = PoolingHttpClientConnectionManagerBuilder.create();
		connnectionManagerBuilder.setSSLSocketFactory(csf);
		var connectionManager = connnectionManagerBuilder.build();
		HttpClientBuilder httpClientBuilder = HttpClients.custom()
				.setConnectionManager(connectionManager);
		requestFactory.setHttpClient(httpClientBuilder.build());
		return Jackson2RestTemplateSupport.useJackson2(new RestTemplate(requestFactory));
	}

	/**
	 *
	 * @param requestType
	 * @param mediaType
	 * @return
	 * @throws IOException
	 */
	private HttpEntity<Object> setRequestHeader(Object requestType, MediaType mediaType) throws IOException, NoSuchAlgorithmException, KeyStoreException {
		MultiValueMap<String, String> headers = new LinkedMultiValueMap<String, String>();
		final String token = getToken();
		headers.add("Cookie",token);
		headers.add("Authorization", token.replace(AUTHORIZATION,BEARER ) );
		if (mediaType != null) {
			headers.add("Content-Type", mediaType.toString());
		}
		if (requestType != null) {
			try {
				HttpEntity<Object> httpEntity =new HttpEntity<Object> (requestType);
				HttpHeaders httpHeader = httpEntity.getHeaders();
				Iterator<String> iterator = httpHeader.headerNames().iterator();
				while (iterator.hasNext()) {
					String key = iterator.next();
					if (!(headers.containsKey("Content-Type") && key.equals("Content-Type"))) {
						List<String> headerValues = httpHeader.get(key);
						if (headerValues != null && !headerValues.isEmpty()) {
							headers.add(key, headerValues.get(0));
						}
					}
				}
				return new HttpEntity<Object>(httpEntity.getBody(), headers);
			} catch (ClassCastException e) {
				return new HttpEntity<Object>(requestType, headers);
			}
		} else
			return new HttpEntity<Object>(headers);
	}

	/**
	 *
	 * @return
	 * @throws IOException
	 */
	private String getToken() throws IOException, NoSuchAlgorithmException, KeyStoreException {
		String token = System.getProperty("token");
		boolean isValid = false;

		if (StringUtils.isNotEmpty(token)) {
			isValid = TokenHandlerUtil.isValidBearerToken(token,
					environment.getProperty("pms.cert.service.token.request.issuerUrl"),
					environment.getProperty("pms.cert.service.token.request.clientId"));
		}
		if (!isValid) {
			TokenRequestDTO<SecretKeyRequest> tokenRequestDTO = new TokenRequestDTO<SecretKeyRequest>();
			tokenRequestDTO.setMetadata(new Metadata());

			tokenRequestDTO.setRequesttime(DateUtils.getUTCCurrentDateTimeString());
			tokenRequestDTO.setRequest(setSecretKeyRequestDTO());

			Gson gson = new Gson();
			CloseableHttpClient httpClient = HttpClientBuilder.create().build();
			HttpPost post = new HttpPost(environment.getProperty("pms.cert.service.token.request.issuerUrl"));
			try {
				StringEntity postingString = new StringEntity(gson.toJson(tokenRequestDTO));
				post.setEntity(postingString);
				post.setHeader("Content-type", "application/json");
				CloseableHttpResponse response = httpClient.execute(post);
				Header[] cookie = response.getHeaders("Set-Cookie");
				if (cookie.length == 0)
					throw new IOException("cookie is empty. Could not generate new token.");
				token = response.getHeaders("Set-Cookie")[0].getValue();
				System.setProperty("token", token.substring(14, token.indexOf(';')));
				return token.substring(0, token.indexOf(';'));
			} catch (IOException e) {
				logger.error("Error occurred in getToken()", e);
				throw e;
			}
		}
		return AUTHORIZATION + token;
	}

	/**
	 *
	 * @return
	 */
	private SecretKeyRequest setSecretKeyRequestDTO() {
		SecretKeyRequest request = new SecretKeyRequest();
		request.setAppId(environment.getProperty("mosip.pmp.auth.appId"));
		request.setClientId(environment.getProperty("mosip.pmp.auth.clientId"));
		request.setSecretKey(environment.getProperty("mosip.pmp.auth.secretKey"));
		return request;
	}
}
