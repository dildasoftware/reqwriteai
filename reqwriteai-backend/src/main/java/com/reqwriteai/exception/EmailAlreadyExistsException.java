package com.reqwriteai.exception;

import lombok.Getter;

@Getter
public class EmailAlreadyExistsException extends RuntimeException {
    private final String email;

    public EmailAlreadyExistsException(String email) {
        super("Bu email zaten kayıtlı: " + email);
        this.email = email;
    }
}
