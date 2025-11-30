package com.hulkhiretech.payments.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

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

@ExtendWith(MockitoExtension.class)
public class PaymentServiceImplTest {

    @Mock
    private PPCreateOrderHelper ppCreateOrderHelper;

    @Mock
    private HttpServiceEngine httpServiceEngine;

    @Mock
    private PaymentStatusService paymentStatusService;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private TransactionDao transactionDao;

    @Mock
    private PPCaptureOrderHelper ppCaptureOrderHelper;

    @Mock
    private CreatePaymentValidator createPaymentValidator;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    // ============================================================
    // TEST: createPayment()
    // ============================================================
    @Test
    void testCreatePayment() {

        CreatePaymentRequest req = new CreatePaymentRequest();

        TransactionDto mappedDto = new TransactionDto();
       

        when(modelMapper.map(req, TransactionDto.class)).thenReturn(mappedDto);

        TransactionDto afterProcess = new TransactionDto();
        afterProcess.setTxnReference(UUID.randomUUID().toString());
        afterProcess.setTxnStatusId(1);

        when(paymentStatusService.processPayment(any())).thenReturn(afterProcess);

        CreatedResponse response = paymentService.createPayment(req);

        assertEquals(afterProcess.getTxnReference(), response.getTxnReference());
        assertEquals(afterProcess.getTxnStatusId(), response.getTxStatusId());

        verify(paymentStatusService, times(1)).processPayment(any());
    }

    // ============================================================
    // TEST: initiatePayment() → SUCCESS PATH
    // ============================================================
    @Test
    void testInitiatePaymentSuccess() {

        String txnRef = "ABC123";
        
        TransactionEntity entity = new TransactionEntity();
        entity.setTxnReference(txnRef);

        TransactionDto dtoFromEntity = new TransactionDto();
        dtoFromEntity.setTxnReference(txnRef);

        when(transactionDao.getTransactionEntityByTxnReference(txnRef))
                .thenReturn(entity);

        when(modelMapper.map(entity, TransactionDto.class))
                .thenReturn(dtoFromEntity);

        // After INITIATED
        TransactionDto initiatedDto = new TransactionDto();
        initiatedDto.setTxnReference(txnRef);
        initiatedDto.setTxnStatusId(2);

        when(paymentStatusService.processPayment(any()))
                .thenReturn(initiatedDto);

        HttpRequest httpRequest = new HttpRequest();
        when(ppCreateOrderHelper.prepareHttpRequest(eq(txnRef), any(), any()))
                .thenReturn(httpRequest);

        ResponseEntity<String> responseEntity = ResponseEntity.ok("{\"orderId\":\"O123\",\"redirectUrl\":\"URL\"}");
        when(httpServiceEngine.makeHttpCall(httpRequest))
                .thenReturn(responseEntity);

        PPCreateOrderResponse providerResponse = new PPCreateOrderResponse();
        providerResponse.setOrderId("O123");
        providerResponse.setRedirectUrl("URL");

        when(ppCreateOrderHelper.processResponse(responseEntity))
                .thenReturn(providerResponse);

        CreatedResponse res = paymentService.initiatePayment(txnRef, new InitiatePaymentRequest());

        assertEquals("O123", res.getProviderReference());
        assertEquals(3, res.getTxStatusId());
        assertEquals(txnRef, res.getTxnReference());
    }

    // ============================================================
    // TEST: initiatePayment() → EXCEPTION PATH
    // ============================================================
    @Test
    void testInitiatePaymentException() {

        String txnRef = "EX123";
        
        TransactionEntity entity = new TransactionEntity();
        entity.setTxnReference(txnRef);

        TransactionDto dto = new TransactionDto();
        dto.setTxnReference(txnRef);

        when(transactionDao.getTransactionEntityByTxnReference(txnRef))
                .thenReturn(entity);

        when(modelMapper.map(entity, TransactionDto.class))
                .thenReturn(dto);

        // After INITIATED
        when(paymentStatusService.processPayment(any()))
                .thenReturn(dto);

        HttpRequest httpRequest = new HttpRequest();
        when(ppCreateOrderHelper.prepareHttpRequest(eq(txnRef), any(), any()))
                .thenReturn(httpRequest);

        ProcessingServiceException ex = new ProcessingServiceException("ERR01", "FAILED",HttpStatus.SERVICE_UNAVAILABLE);

        when(httpServiceEngine.makeHttpCall(httpRequest))
                .thenThrow(ex);

        assertThrows(ProcessingServiceException.class, () -> {
            paymentService.initiatePayment(txnRef, new InitiatePaymentRequest());
        });

        verify(paymentStatusService, times(2)).processPayment(any());
    }

    // ============================================================
    // TEST: capturePayment()
    // ============================================================
    @Test
    void testCapturePaymentSuccess() {

        String txnRef = "CAP123";

        TransactionEntity entity = new TransactionEntity();
        entity.setTxnReference(txnRef);

        TransactionDto dto = new TransactionDto();
        dto.setTxnReference(txnRef);

        when(transactionDao.getTransactionEntityByTxnReference(txnRef))
                .thenReturn(entity);

        when(modelMapper.map(entity, TransactionDto.class))
                .thenReturn(dto);

        // After APPROVED
        TransactionDto approvedDto = new TransactionDto();
        approvedDto.setTxnReference(txnRef);
        approvedDto.setTxnStatusId(4);

        when(paymentStatusService.processPayment(any()))
                .thenReturn(approvedDto);

        HttpRequest httpRequest = new HttpRequest();
        when(ppCaptureOrderHelper.prepareHttpRequest(eq(txnRef), any()))
                .thenReturn(httpRequest);

        ResponseEntity<String> responseEntity = ResponseEntity.ok("{\"orderId\":\"CAPTURED\"}");
        when(httpServiceEngine.makeHttpCall(httpRequest))
                .thenReturn(responseEntity);

        PPCreateOrderResponse providerResponse = new PPCreateOrderResponse();
        providerResponse.setOrderId("CAPTURED");

        when(ppCaptureOrderHelper.processResponse(responseEntity))
                .thenReturn(providerResponse);

        CreatedResponse res = paymentService.capturePayment(txnRef);

        assertEquals(5, res.getTxStatusId());
        assertEquals(txnRef, res.getTxnReference());
    }
}
