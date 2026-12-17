
package com.durgesh.razorpay.payment.entity;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Money {

    private int amountUnits;

    private String currency;

    private Money(int amountUnits, String currency) {
        this.amountUnits = amountUnits;
        this.currency = currency;
    }

    // Factory method
    public static Money of(int amountUnits, String currency) {
        return new Money(amountUnits, currency);
    }

    // INR factory method
    public static Money inr(int amountUnits) {
        return new Money(amountUnits, "INR");
    }

    // Addition
    public Money add(Money other) {
        validateCurrency(other);

        return new Money(
                this.amountUnits + other.amountUnits,
                this.currency
        );
    }

    // Subtraction
    public Money subtract(Money other) {
        validateCurrency(other);

        return new Money(
                this.amountUnits - other.amountUnits,
                this.currency
        );
    }

    // Currency validation
    private void validateCurrency(Money other) {
        if (other == null) {
            throw new IllegalArgumentException("Money cannot be null");
        }

        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Cannot perform operation with different currencies"
            );
        }
    }

    @Override
    public String toString() {
        return "Money{" +
                "amountUnits=" + amountUnits +
                ", currency='" + currency + '\'' +
                '}';
    }
}
