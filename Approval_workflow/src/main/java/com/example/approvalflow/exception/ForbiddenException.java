package com.example.approvalflow.exception;

/** HTTP 403 - actor not allowed to do this. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) { super(message); }
}
