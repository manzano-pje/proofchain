package com.proofchain.shared.exception;

import com.proofchain.shared.exception.messages.BaseTokenException;

public class ResendTokenException extends BaseTokenException {
    public ResendTokenException(String message, Long resendTime){
        super (message, 429, resendTime);
    }
}
