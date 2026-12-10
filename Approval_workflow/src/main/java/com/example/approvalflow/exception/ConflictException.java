package com.example.approvalflow.exception;

/** HTTP 409 - action invalid for current status. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
