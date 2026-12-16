package com.rental.vehiclerental.designpattern.strategy.payment;

/**
 * ============================================================
 *  DESIGN PATTERN : STRATEGY (Behavioral) - the Context
 *  Owner          : Ligasaran N (IT25101680)
 *  Function       : Authentication and Payment
 * ============================================================
 *
 * Problem it solves:
 *   Different payment methods need different checks. Putting them all in the
 *   controller would mean a growing if/else ("if card ... else if cash ...").
 *
 * Solution:
 *   The context holds a reference to ONE PaymentStrategy and delegates the
 *   work to it. Which strategy is used is decided at runtime from the
 *   "method" the client sends, and can be swapped with setPaymentStrategy().
 *
 * A new PaymentContext is created per request, so two customers paying at
 * the same moment never share (or overwrite) each other's strategy.
 */
public class PaymentContext {

    private PaymentStrategy paymentStrategy;

    public PaymentContext(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    /** Switch the payment behaviour at runtime. */
    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    public PaymentStrategy getPaymentStrategy() {
        return paymentStrategy;
    }

    /** Delegates to whichever strategy is currently set. */
    public PaymentResult executePayment(double amount, PaymentDetails details) {
        if (paymentStrategy == null) {
            return PaymentResult.failure("No payment method selected.");
        }
        return paymentStrategy.pay(amount, details);
    }
}
