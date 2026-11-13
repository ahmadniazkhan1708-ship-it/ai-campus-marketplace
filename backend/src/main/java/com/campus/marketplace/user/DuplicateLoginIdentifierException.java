package com.campus.marketplace.user;

public class DuplicateLoginIdentifierException extends RuntimeException {

    private final String loginIdentifier;

    public DuplicateLoginIdentifierException(String loginIdentifier) {
        super("Login identifier already exists");
        this.loginIdentifier = loginIdentifier;
    }

    public String getLoginIdentifier() {
        return loginIdentifier;
    }
}
