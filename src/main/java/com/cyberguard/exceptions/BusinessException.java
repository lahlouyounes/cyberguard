package com.cyberguard.exceptions;

/** Règle métier non respectée : le message est destiné à l'utilisateur. */
public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public BusinessException(String message) { super(message); }
}
