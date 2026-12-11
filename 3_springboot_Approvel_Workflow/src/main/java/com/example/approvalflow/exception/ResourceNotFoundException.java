package com.example.approvalflow.exception;

/** HTTP 404 - entity missing. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) { super(message); }
}
