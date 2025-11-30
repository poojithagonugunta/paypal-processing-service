package com.hulkhiretech.payments.paypalprovider.res;

import lombok.Data;

@Data
public class PPErrorResponse {
	
    private String errorCode;
    
    private String errorMessage;
}
