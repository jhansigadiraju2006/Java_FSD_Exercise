package com.ridehailing.exception;
import com.ridehailing.model.common.Money;
public class InsufficientWalletBalanceException extends RideHailingException { private final Money balance, required; public InsufficientWalletBalanceException(Money b, Money r){super("Wallet balance "+b+" is below required "+r); balance=b; required=r;} public Money getBalance(){return balance;} public Money getRequired(){return required;} }
