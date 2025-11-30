package com.hulkhiretech.payments.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreatedResponse {
	
	private String txnReference;
	
	private int txStatusId;
	
	private String redirectUrl;
	
	private String providerReference;

}
