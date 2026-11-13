package com.campus.marketplace.user;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid login identifier or password");
    }
}
