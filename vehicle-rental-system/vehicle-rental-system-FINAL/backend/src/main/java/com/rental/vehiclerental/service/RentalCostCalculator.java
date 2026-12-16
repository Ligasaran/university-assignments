package com.rental.vehiclerental.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * The single place the "how many days / how much does it cost" rule lives.
 * Used by BookingController (create + update) and the AI module, so a quoted
 * price and a charged price can never disagree.
 */
public class RentalCostCalculator {

    /** Minimum chargeable period - a same-day rental is still billed as 1 day. */
    public static final long MINIMUM_RENTAL_DAYS = 1;

    /** @return null when the dates are valid, otherwise a user-friendly error message. */
    public String validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return "Pick-up and return dates are required.";
        }
        if (endDate.isBefore(startDate)) {
            return "Return date must be after pick-up date.";
        }
        return null;
    }

    /** Number of chargeable days between two dates (never less than 1). */
    public long calculateRentalDays(LocalDate startDate, LocalDate endDate) {
        return Math.max(MINIMUM_RENTAL_DAYS, ChronoUnit.DAYS.between(startDate, endDate));
    }

    /** Total rental cost = chargeable days x price per day. */
    public double calculateTotalCost(double pricePerDay, LocalDate startDate, LocalDate endDate) {
        return calculateRentalDays(startDate, endDate) * pricePerDay;
    }
}
