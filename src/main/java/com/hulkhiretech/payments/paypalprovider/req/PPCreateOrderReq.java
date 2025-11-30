package com.hulkhiretech.payments.paypalprovider.req;

import lombok.Data;

@Data
public class PPCreateOrderReq {
	
	
	private String currencyCode;
	
	private Double amount;
	
	private String returnUrl;
	
	private String cancelUrl;
}


