package com.campus.marketplace.security;

public class PathUserMismatchException extends RuntimeException {

    public PathUserMismatchException() {
        super("You cannot access another user's resources");
    }
}
