package com.hulkhiretech.payments.service.helper;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.ProcessingServiceException;
import com.hulkhiretech.payments.pojo.CreatePaymentRequest;

@Service
public class CreatePaymentValidator {
	
	public void validateRequest(CreatePaymentRequest createPaymentRequest) {
		if(createPaymentRequest.getProviderId()!=1) {
			throw new ProcessingServiceException(ErrorCodeEnum.PROVIDER_ID_ERROR.getCode(),
					ErrorCodeEnum.PROVIDER_ID_ERROR.getMessage(),
					HttpStatus.BAD_REQUEST);
		}
	}
	
	

}
