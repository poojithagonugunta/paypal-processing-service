package com.hulkhiretech.payments.service.impl.statusprocessors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.dao.interfaces.TransactionDao;
import com.hulkhiretech.payments.dto.TransactionDto;
import com.hulkhiretech.payments.entity.TransactionEntity;
import com.hulkhiretech.payments.service.interfaces.TransactionStatusProcessor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CreatedStatusProcessor implements TransactionStatusProcessor {
	
	public final ModelMapper modelMapper;
	public final TransactionDao transactionDao;
	
	@Override
	public TransactionDto processStatus(TransactionDto transactionDto) {
		log.info("Processing Created Status for dto: {}", transactionDto);
		
		TransactionEntity txnEntity=modelMapper.map(transactionDto,TransactionEntity.class);
		
		TransactionEntity responseEntity=transactionDao.createTransaction(txnEntity);
		
		transactionDto.setId(responseEntity.getId());
		
		log.info("Transaction created with id: {}",responseEntity);
		
		return transactionDto;
	}

}
