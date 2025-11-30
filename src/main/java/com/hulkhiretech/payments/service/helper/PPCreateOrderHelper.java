package com.hulkhiretech.payments.service.helper;



import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.dto.TransactionDto;
import com.hulkhiretech.payments.exception.ProcessingServiceException;
import com.hulkhiretech.payments.hhtp.HttpRequest;
import com.hulkhiretech.payments.paypalprovider.req.PPCreateOrderReq;
import com.hulkhiretech.payments.paypalprovider.res.PPCreateOrderResponse;
import com.hulkhiretech.payments.paypalprovider.res.PPErrorResponse;
import com.hulkhiretech.payments.pojo.InitiatePaymentRequest;
import com.hulkhiretech.payments.utils.JsonUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PPCreateOrderHelper {

	private final JsonUtils jsonUtils;

	@Value("${provider-create-order-url}")
	String providerCreateOrderUrl;

	public HttpRequest prepareHttpRequest(String txnReference, InitiatePaymentRequest initiatePaymentRequest,
			TransactionDto transactionDto) {
		// TODO Auto-generated method stub
		//creating headers
		log.info("preparing hhtprequest for txnReference:{} and initiatePaymentRequest:{}",
				txnReference,initiatePaymentRequest);
		HttpHeaders headers=new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		//preparing body

		PPCreateOrderReq ppCreateOrderRequest=new PPCreateOrderReq();
		ppCreateOrderRequest.setAmount(transactionDto.getAmount().doubleValue());
		ppCreateOrderRequest.setCurrencyCode(transactionDto.getCurrency());
		ppCreateOrderRequest.setReturnUrl(initiatePaymentRequest.getSuccessUrl());
		ppCreateOrderRequest.setCancelUrl(initiatePaymentRequest.getCancelUrl());

		HttpRequest request=new HttpRequest();
		request.setHhtpMethod(HttpMethod.POST);

		request.setUrl(providerCreateOrderUrl);

		String body=jsonUtils.toJson(ppCreateOrderRequest);

		request.setHhtpHeaders(headers);
		request.setBody(body);

		log.info("hhtprequest prepared and returning it{}",request);
		return request;


	}

	public PPCreateOrderResponse processResponse(ResponseEntity<String> responseEntity) {

		log.info("processing response from provider create order: {}",responseEntity);

		if(responseEntity.getStatusCode().equals(HttpStatus.OK)) {
			log.info("Create order successful with response: {}",responseEntity.getBody());

			PPCreateOrderResponse response=
					jsonUtils.fromJson(responseEntity.getBody(), PPCreateOrderResponse.class);


			if(response!=null && 
					response.getOrderId()!=null 
					&& response.getOrderStatus()!=null
					&& response.getRedirectUrl()!=null) {
				log.info("Parsed create order response: {}",response);
				return response;

			}
		}
		
		if (responseEntity.getStatusCode().is4xxClientError() 
				|| responseEntity.getStatusCode().is5xxServerError()) {
			log.error("Received 4xx, 5xx error response from PayPalProvider service");
			
			PPErrorResponse errorResponse = jsonUtils.fromJson(
					responseEntity.getBody(), PPErrorResponse.class);
			
			throw new ProcessingServiceException(
					errorResponse.getErrorCode(),
					errorResponse.getErrorMessage(),
					HttpStatus.valueOf(
				responseEntity.getStatusCode().value()));
		}
		
		log.error("Unexpected response from PayPalProvider service. "
				+ "httpResponse: {}", responseEntity);
		throw new ProcessingServiceException(
				ErrorCodeEnum.PAYPAL_PROVIDER_UNKNOWN_ERROR.getCode(),
				ErrorCodeEnum.PAYPAL_PROVIDER_UNKNOWN_ERROR.getMessage(),
				HttpStatus.BAD_GATEWAY);
	}
}
