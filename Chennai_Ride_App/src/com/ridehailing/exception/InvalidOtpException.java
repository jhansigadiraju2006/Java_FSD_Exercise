package com.ridehailing.exception;
public class InvalidOtpException extends RideHailingException { private final int attemptsLeft; public InvalidOtpException(int n){super("Incorrect OTP. Attempts left: "+n); attemptsLeft=n;} public int getAttemptsLeft(){return attemptsLeft;} }
