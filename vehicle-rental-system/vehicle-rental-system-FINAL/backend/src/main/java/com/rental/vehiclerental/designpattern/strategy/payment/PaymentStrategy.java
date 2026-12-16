package com.rental.vehiclerental.designpattern.strategy.payment;

/**
 * ============================================================
 *  DESIGN PATTERN : STRATEGY (Behavioral) - the Strategy interface
 *  Owner          : Ligasaran N (IT25101680)
 *  Function       : Authentication and Payment
 * ============================================================
 * One common contract for every way a customer can pay.
 * New payment methods (e.g. bank transfer, mobile wallet) are added by
 * writing a new class that implements this - nothing else changes.
 */
public interface PaymentStrategy {

    /** Key the client sends in "method", e.g. "CARD" or "CASH". */
    String getMethodName();

    /** Validate the details and process a payment of the given amount. */
    PaymentResult pay(double amount, PaymentDetails details);
}
