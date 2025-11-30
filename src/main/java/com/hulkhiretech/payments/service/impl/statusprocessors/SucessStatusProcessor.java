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
public class SucessStatusProcessor implements TransactionStatusProcessor {
    private final ModelMapper modelMapper;
	
	private final TransactionDao transactionDao;

	@Override
	public TransactionDto processStatus(TransactionDto transactionDto) {
		log.info("Processing Sucess Status for dto: {}", transactionDto);
		// convert DTO to Entity
				TransactionEntity txnEntity = modelMapper.map(
						transactionDto, TransactionEntity.class);
				
				transactionDao.updateTransaction(txnEntity);
				log.info("Updated TransactionEntity in DB for 'INITIATED' "
						+ "status: {}", txnEntity);
				
				return transactionDto;
			}

}
