package com.hulkhiretech.payments.service.interfaces;

import com.hulkhiretech.payments.paypalprovider.res.PPCreateOrderResponse;
import com.hulkhiretech.payments.pojo.CreatePaymentRequest;
import com.hulkhiretech.payments.pojo.CreatedResponse;

import com.hulkhiretech.payments.pojo.InitiatePaymentRequest;

public interface PaymentService {

	
	public CreatedResponse createPayment(CreatePaymentRequest createPaymentRequest);
	
	public CreatedResponse initiatePayment(String txnReference, InitiatePaymentRequest initiatePaymentRequest);
	
	public CreatedResponse capturePayment(String txnReference);
}
