package com.rental.vehiclerental.designpattern.strategy.payment;

import org.springframework.stereotype.Component;

import java.time.YearMonth;

/**
 * CONCRETE STRATEGY - simulated debit/credit card payment.
 * Owner: Ligasaran N (IT25101680)
 *
 * Repeats the browser's card checks on the SERVER, so a payment can no longer
 * be faked by calling the API directly (e.g. from Postman) with no card at all.
 * The error messages match the frontend exactly (see TC-AP-07 to TC-AP-10).
 */
@Component
public class CardPaymentStrategy implements PaymentStrategy {

    @Override
    public String getMethodName() {
        return "CARD";
    }

    @Override
    public PaymentResult pay(double amount, PaymentDetails details) {
        String digits = details.cardNumber == null ? "" : details.cardNumber.replaceAll("\\D", "");
        if (digits.length() != 16 || !luhnValid(digits)) {
            return PaymentResult.failure("Enter a valid 16-digit card number.");
        }

        String expiry = details.expiry == null ? "" : details.expiry.trim();
        if (!expiry.matches("^\\d{2}/\\d{2}$")) {
            return PaymentResult.failure("Enter the expiry as MM/YY.");
        }
        int month = Integer.parseInt(expiry.substring(0, 2));
        int year = 2000 + Integer.parseInt(expiry.substring(3, 5));
        if (month < 1 || month > 12) {
            return PaymentResult.failure("Expiry month must be between 01 and 12.");
        }
        YearMonth now = YearMonth.now();
        YearMonth cardExpiry = YearMonth.of(year, month);
        if (cardExpiry.isBefore(now)) {
            return PaymentResult.failure("This card has expired.");
        }
        if (year > now.getYear() + 15) {
            return PaymentResult.failure("Enter a valid expiry year.");
        }

        String cvv = details.cvv == null ? "" : details.cvv.trim();
        if (!cvv.matches("^\\d{3,4}$")) {
            return PaymentResult.failure("CVV must be 3 or 4 digits.");
        }

        // Simulated gateway: a card that passes every check is approved.
        String last4 = digits.substring(12);
        return PaymentResult.success("Card payment approved.", "CARD ****" + last4);
    }

    /** Luhn checksum - the same algorithm real card networks use to catch typos. */
    static boolean luhnValid(String digits) {
        int sum = 0;
        boolean alternate = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (alternate) {
                d *= 2;
                if (d > 9) d -= 9;
            }
            sum += d;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }
}
