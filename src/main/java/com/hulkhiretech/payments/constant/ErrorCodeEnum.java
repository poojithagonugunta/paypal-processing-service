package com.hulkhiretech.payments.constant;

import lombok.Getter;

import lombok.Getter;

@Getter
public enum ErrorCodeEnum {
  
    GENERIC_ERROR("20000", "Something went wrong, please try again!"),
    
	PAYPAL_PROVIDER_SERVICE_UNAVAILABLE("20001","Paypal  Provider server is currently unavailable please try again later"),
	
	
	RESOURCE_NOT_FOUND("20002", "Invalid URL. Please check and try again."),
	
	NO_STATUS_PROCESSOR_FOUND("20003", "No status processor found for the given status ID."),
	
	PAYPAL_PROVIDER_UNKNOWN_ERROR("20004", "Unknown error occurred in paypal-provider service."),
	
	ERROR_UPDATING_TRANSACTION("20005", "Error updating transaction details."),
	
	PROVIDER_ID_ERROR("20006", "Invalid provider ID.");

	
	

    private final String code;
    private final String message;

    ErrorCodeEnum(String code, String message) {
        this.code = code;
        
        this.message = message;
    }
}
