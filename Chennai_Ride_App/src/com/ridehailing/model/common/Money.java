
package com.ridehailing.model.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Money implements Comparable<Money> {

    public static final Money ZERO = new Money(BigDecimal.ZERO);

    private final BigDecimal amount;

    private Money(BigDecimal value) {
        if (value.signum() < 0) {
            throw new IllegalArgumentException("Money cannot be negative");
        }
        amount = value.setScale(2, RoundingMode.HALF_UP);
    }

    public static Money of(long value) {
        return new Money(BigDecimal.valueOf(value));
    }

    public static Money of(String value) {
        return new Money(new BigDecimal(value));
    }

    public static Money of(BigDecimal value) {
        return new Money(value);
    }

    public Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money minus(Money other) {
        return new Money(amount.subtract(other.amount));
    }

    public Money times(double value) {
        return new Money(amount.multiply(BigDecimal.valueOf(value)));
    }

    public Money percent(int percentage) {
        return new Money(
            amount.multiply(BigDecimal.valueOf(percentage))
                  .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
        );
    }

    public boolean isGreaterThan(Money other) {
        return compareTo(other) > 0;
    }

    public boolean isLessThan(Money other) {
        return compareTo(other) < 0;
    }

    public Money max(Money other) {
        return isGreaterThan(other) ? this : other;
    }

    public Money min(Money other) {
        return isLessThan(other) ? this : other;
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    public BigDecimal decimal() {
        return amount;
    }

    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Money money
            && amount.compareTo(money.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return "\u20B9" + String.format("%,.2f", amount);
    }
}
