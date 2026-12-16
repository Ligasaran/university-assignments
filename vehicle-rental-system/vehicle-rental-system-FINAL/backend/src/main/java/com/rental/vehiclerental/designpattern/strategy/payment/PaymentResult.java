package com.rental.vehiclerental.designpattern.strategy.payment;

/**
 * Outcome returned by every PaymentStrategy.
 * Part of the STRATEGY pattern - Owner: Ligasaran N (IT25101680).
 */
public class PaymentResult {

    private final boolean success;
    private final String message;
    private final String reference; // e.g. "CARD ****4242" - safe to show, never the full number

    private PaymentResult(boolean success, String message, String reference) {
        this.success = success;
        this.message = message;
        this.reference = reference;
    }

    public static PaymentResult success(String message, String reference) {
        return new PaymentResult(true, message, reference);
    }

    public static PaymentResult failure(String message) {
        return new PaymentResult(false, message, null);
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getReference() { return reference; }
}
