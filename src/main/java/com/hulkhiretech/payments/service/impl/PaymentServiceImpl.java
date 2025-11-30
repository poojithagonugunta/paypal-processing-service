package com.hulkhiretech.payments.service.impl;



import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.dao.interfaces.TransactionDao;
import com.hulkhiretech.payments.dto.TransactionDto;
import com.hulkhiretech.payments.entity.TransactionEntity;
import com.hulkhiretech.payments.exception.ProcessingServiceException;
import com.hulkhiretech.payments.hhtp.HttpRequest;
import com.hulkhiretech.payments.hhtp.HttpServiceEngine;
import com.hulkhiretech.payments.paypalprovider.res.PPCreateOrderResponse;
import com.hulkhiretech.payments.pojo.CreatePaymentRequest;
import com.hulkhiretech.payments.pojo.CreatedResponse;
import com.hulkhiretech.payments.pojo.InitiatePaymentRequest;
import com.hulkhiretech.payments.service.PaymentStatusService;
import com.hulkhiretech.payments.service.helper.CreatePaymentValidator;
import com.hulkhiretech.payments.service.helper.PPCaptureOrderHelper;
import com.hulkhiretech.payments.service.helper.PPCreateOrderHelper;
import com.hulkhiretech.payments.service.interfaces.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

	private final PPCreateOrderHelper ppCreateOrderHelper;

	private final HttpServiceEngine httpServiceEngine;

	private final PaymentStatusService paymentStatusService;

	private final ModelMapper modelMapper;

	private final TransactionDao transactionDao;

	private final PPCaptureOrderHelper ppCaptureOrderHelper;
	
	private final CreatePaymentValidator createPaymentValidator;

	@Override
	public CreatedResponse createPayment(CreatePaymentRequest createPaymentRequest) {
		log.info("creating payment in payment serviceImpl....with request: {}", createPaymentRequest);
		//createPaymentValidator.validateRequest(createPaymentRequest);
        
		TransactionDto txnDto=modelMapper.map(createPaymentRequest, TransactionDto.class);

		int statusId=1; // created status
		String txnReference=UUID.randomUUID().toString();

		txnDto.setTxnStatusId(statusId);
		txnDto.setTxnReference(txnReference);

		log.info("transaction dto prepared in serviceImpl is : {}",txnDto);

		TransactionDto response=paymentStatusService.processPayment(txnDto);

		CreatedResponse paymentResponse=new CreatedResponse();
		paymentResponse.setTxnReference(response.getTxnReference());
		paymentResponse.setTxStatusId(response.getTxnStatusId());

		return paymentResponse;
	}

	@Override
	public CreatedResponse initiatePayment(String txnReference, InitiatePaymentRequest initiatePaymentRequest) {
		log.info("initiating payment in payment serviceImpl.... with txnReference: {} and request is {}", 
				txnReference, initiatePaymentRequest);

		TransactionEntity txnEntity= transactionDao.getTransactionEntityByTxnReference(txnReference);

		log.info("transaction entity fetched  is : {}",txnEntity);

		TransactionDto transactionDto=modelMapper.map(txnEntity, TransactionDto.class);

		transactionDto.setTxnStatusId(2); // INITIATED
		transactionDto =paymentStatusService.processPayment(transactionDto);
		log.info("Response from PaymentStatusService after updating status to INITIATED: {}", transactionDto);

		HttpRequest httpRequest=ppCreateOrderHelper.prepareHttpRequest(txnReference,
				initiatePaymentRequest,transactionDto);

		log.info("httpRequest prepared in serviceImpl is : {}",httpRequest);

		PPCreateOrderResponse response=null;
		try {
			ResponseEntity<String> responseEntity=
					httpServiceEngine.makeHttpCall(httpRequest);
			log.info("response received from payment provider is : {}",responseEntity);

			response=ppCreateOrderHelper.processResponse(responseEntity);
		}
		
		catch(ProcessingServiceException e) {
			log.error("Error occurred while making HTTP call to PayPalProvider: ", e);
			// update txn status to FAILED
			transactionDto.setTxnStatusId(6); // FAILED
			transactionDto.setErrorCode(e.getErrorCode());
			transactionDto.setErrorMessage(e.getErrorMeesage());

			paymentStatusService.processPayment(transactionDto);
			log.info("Updated transaction status to FAILED for txnReference: {}", txnReference);
			
			throw e; // rethrow the 
		}

		// update txn status to PENDING
		transactionDto.setTxnStatusId(3); // PENDING
		transactionDto.setProviderReference(response.getOrderId());
		transactionDto= paymentStatusService.processPayment(transactionDto);

		log.info("Response from PaymentStatusService after updating status to PENDING: {}", transactionDto);
        

		CreatedResponse paymentResponse=new CreatedResponse();
		paymentResponse.setTxnReference(transactionDto.getTxnReference());
		paymentResponse.setTxStatusId(transactionDto.getTxnStatusId());
		paymentResponse.setRedirectUrl(response.getRedirectUrl());
		paymentResponse.setProviderReference(response.getOrderId());

		return paymentResponse;
	}
	
	@Override
	public CreatedResponse capturePayment(String txnReference) {
		log.info("capturing payment in payment serviceImpl.... with txnReference: {}", txnReference);
		TransactionEntity txnEntity= transactionDao.getTransactionEntityByTxnReference(txnReference);
		log.info("transaction entity fetched  is : {}",txnEntity);
		TransactionDto transactionDto=modelMapper.map(txnEntity, TransactionDto.class);
        
		
		transactionDto.setTxnStatusId(4);// Approved
		transactionDto = paymentStatusService.processPayment(transactionDto);
		log.info("Response from PaymentStatusService after updating status to INITIATED: {}", transactionDto);

		HttpRequest httpRequest=ppCaptureOrderHelper.prepareHttpRequest(txnReference,
				transactionDto);

		log.info("httpRequest prepared in serviceImpl is : {}",httpRequest);
		PPCreateOrderResponse response=null;
		try {
			ResponseEntity<String> responseEntity=
					httpServiceEngine.makeHttpCall(httpRequest);
			log.info("response received from payment provider is : {}",responseEntity);
			response=ppCaptureOrderHelper.processResponse(responseEntity);
		}

		catch(Exception e) {
			log.error("Error occurred while making captureOrder HTTP call to PayPalProvider: ", e);

			// Note, dont change the status to FAILED since user already APPROVED.
			// Let reconciliation job handle such cases.
			// In case reconciliation also resolved it as failed, 
			//then manually back-office can handle this payment..
			// just throw error back

			throw e; // rethrow the exception after updating status
		}

		transactionDto.setTxnStatusId(5); 
		transactionDto = paymentStatusService.processPayment(transactionDto);

		log.info("Response from PaymentStatusService after updating status to Sucess: {}", transactionDto);

		CreatedResponse paymentResponse=new CreatedResponse();
		paymentResponse.setTxnReference(transactionDto.getTxnReference());
		paymentResponse.setTxStatusId(transactionDto.getTxnStatusId());


		return paymentResponse;
	}

}
