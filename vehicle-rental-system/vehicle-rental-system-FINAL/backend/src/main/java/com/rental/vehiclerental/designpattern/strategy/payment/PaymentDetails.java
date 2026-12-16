package com.rental.vehiclerental.designpattern.strategy.payment;

/**
 * Data sent by the browser to PATCH /api/bookings/{id}/pay.
 *   { "method": "CARD", "cardNumber": "4242 4242 4242 4242", "expiry": "12/28", "cvv": "123" }
 *   { "method": "CASH" }   (recorded by staff at the pick-up counter)
 *
 * Card details are only used for validation - they are never saved to the
 * database or written to the log.
 * Part of the STRATEGY pattern - Owner: Ligasaran N (IT25101680).
 */
public class PaymentDetails {
    public String method;
    public String cardNumber;
    public String expiry;
    public String cvv;
}
