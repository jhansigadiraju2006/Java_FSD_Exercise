package com.example.approvalflow.exception;

/** HTTP 400 - invalid input or business data. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
