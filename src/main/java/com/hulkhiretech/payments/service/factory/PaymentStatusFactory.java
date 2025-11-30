package com.hulkhiretech.payments.service.factory;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.hulkhiretech.payments.service.impl.statusprocessors.ApprovedStatusProcessor;
import com.hulkhiretech.payments.service.impl.statusprocessors.CreatedStatusProcessor;
import com.hulkhiretech.payments.service.impl.statusprocessors.FailedStatusProcessor;
import com.hulkhiretech.payments.service.impl.statusprocessors.InitiatedStatusProcessor;
import com.hulkhiretech.payments.service.impl.statusprocessors.PendingStatusProcessor;
import com.hulkhiretech.payments.service.impl.statusprocessors.SucessStatusProcessor;
import com.hulkhiretech.payments.service.interfaces.TransactionStatusProcessor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentStatusFactory {
	
	private final ApplicationContext applicationContext;
	
	public TransactionStatusProcessor getStatusProcessor(int statusId) {
		log.info("Fetching Status Processor for statusId: {}", statusId);
		
	
		switch (statusId) {
			case 1:
				log.info("creating  createdStatusProcessor for statusId: {}", statusId);
				return applicationContext.getBean(CreatedStatusProcessor.class);
			case 2:
				log.info("creating InitiatedStatusProcessor for statusId: {}", statusId);
				return applicationContext.getBean(InitiatedStatusProcessor.class);
			case 3:
				log.info("creating PendingStatusProcessor for statusId: {}", statusId);
				return applicationContext.getBean(PendingStatusProcessor.class);
				
			case 4:
				log.info("creating  ApprovedStatusProcessor for statusId: {}", statusId);
				return applicationContext.getBean(ApprovedStatusProcessor.class);
				
			case 5:
				log.info("creating  SucessStatusProcessor for statusId: {}", statusId);
				return applicationContext.getBean(SucessStatusProcessor.class);
				
				
			case 6:
				log.info("creating  FailedStatusProcessor for statusId: {}", statusId);
				return applicationContext.getBean(FailedStatusProcessor.class);
				
				
				
				default:
					log.info("No processor available for Failed statusId: {}", statusId);
					return null;
					
					
			
		}
		
		
	}

}
