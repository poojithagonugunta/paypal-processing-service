package com.hulkhiretech.payments.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.dto.TransactionDto;
import com.hulkhiretech.payments.exception.ProcessingServiceException;

import com.hulkhiretech.payments.service.factory.PaymentStatusFactory;
import com.hulkhiretech.payments.service.interfaces.TransactionStatusProcessor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentStatusService {
	
	public final PaymentStatusFactory paymentStatusFactory;
	
	public TransactionDto processPayment(TransactionDto txnDto) {
		log.info("Processing Payment Status for statusId: {}", txnDto);
		int statusId=txnDto.getTxnStatusId();
		
		TransactionStatusProcessor processor=paymentStatusFactory.getStatusProcessor(statusId);
		if(processor==null) {
			throw new ProcessingServiceException(ErrorCodeEnum.NO_STATUS_PROCESSOR_FOUND.getCode(),
					ErrorCodeEnum.NO_STATUS_PROCESSOR_FOUND.getMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR
					
					);
		}
		TransactionDto response=processor.processStatus(txnDto);
		
		
		 
		
		log.info("Processed Payment Status for statusId: {}", txnDto);
		
		return response;
	}

}
