package com.hulkhiretech.payments.dao.interfaces;

import com.hulkhiretech.payments.entity.TransactionEntity;

public interface TransactionDao {
	
	public TransactionEntity createTransaction(TransactionEntity txnEntity);
	
	public TransactionEntity getTransactionEntityByTxnReference(String  txnReference);

	public void updateTransaction(TransactionEntity transaction);
	
	

}
