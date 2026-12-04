package com.proofchain.shared.exception.messages;

public class TokenMessages {
    private TokenMessages() {}

    public static final String INVALID_TOKEN = "Token inválido.";
    public static final String TOKEN_EXPIRED = "Token expirado.";
    public static final String ATTEMPT_EXCEDED = "Quantidade de tentativas excedidas.";
    public static final String LAST_TIME = "Aguarde o tempo antes de solicitar um novo código.";
}
