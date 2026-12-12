package com.college.stock.exception;

public class InvalidRequestStateException extends RuntimeException {
    public InvalidRequestStateException(String msg) {
        super(msg);
    }
}