package com.proofchain.shared.exception.messages;

import lombok.Getter;

@Getter
public abstract class BaseTokenException extends RuntimeException{
    private final Integer statusCode;
    private final Long resendTime;

    protected BaseTokenException(String message, Integer statusCode, Long resendTime){
        super(message);
        this.statusCode = statusCode;
        this.resendTime = resendTime;
    }
}
