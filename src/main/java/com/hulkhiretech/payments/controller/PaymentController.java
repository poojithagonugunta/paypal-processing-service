package com.hulkhiretech.payments.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payments.pojo.CreatePaymentRequest;
import com.hulkhiretech.payments.pojo.CreatedResponse;
import com.hulkhiretech.payments.pojo.InitiatePaymentRequest;
import com.hulkhiretech.payments.service.interfaces.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/v1/payments")
@Slf4j
@RequiredArgsConstructor
public class PaymentController {
	
	public final PaymentService paymentService;;

	
	@PostMapping()
	public CreatedResponse createPayment(@RequestBody CreatePaymentRequest createPaymentRequest) {
		log.info("Creating Payment....with request: {}", createPaymentRequest);
		CreatedResponse response=paymentService.createPayment(createPaymentRequest);
		log.info("Response from Payment Service: {}", response);
		return response;
	}
	
	
	@PostMapping("{txnReference}/initiate")
	public CreatedResponse initiatePayment(@PathVariable String txnReference, 
			@RequestBody InitiatePaymentRequest initiatePaymentRequest) {
		log.info("Initiating Payment....with txnReference: {} and request is {}", 
				txnReference, initiatePaymentRequest);
		CreatedResponse response=paymentService.initiatePayment(txnReference, initiatePaymentRequest);
		log.info("Response from Payment Service: {}", response);
		return response;
	}
	
	@PostMapping("{txnReference}/capture")
	public CreatedResponse capturePayment(@PathVariable String txnReference) {
		log.info("Capturing Payment.... with txnReference: {}", txnReference);
		CreatedResponse response=paymentService.capturePayment(txnReference);
		log.info("Response from Payment Service: {}", response);
		return response;
	}
	
}
