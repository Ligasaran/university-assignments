package com.rental.vehiclerental.designpattern.strategy.payment;

import org.springframework.stereotype.Component;

/**
 * CONCRETE STRATEGY - cash paid at the pick-up counter and recorded by staff.
 * Owner: Ligasaran N (IT25101680)
 *
 * Shows the point of the Strategy pattern: a completely different payment
 * rule, plugged in without touching BookingController or CardPaymentStrategy.
 */
@Component
public class CashPaymentStrategy implements PaymentStrategy {

    @Override
    public String getMethodName() {
        return "CASH";
    }

    @Override
    public PaymentResult pay(double amount, PaymentDetails details) {
        if (amount <= 0) {
            return PaymentResult.failure("Nothing to pay for this booking.");
        }
        return PaymentResult.success("Cash payment recorded at the counter.", "CASH");
    }
}
