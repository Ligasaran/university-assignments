package com.rental.vehiclerental.designpattern.strategy.pricing;

import com.rental.vehiclerental.model.Booking;
import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/**
 * ============================================================
 *  DESIGN PATTERN : STRATEGY (Behavioral) - the Strategy interface
 *  Owner          : Ishki M A (IT25103555)
 *  Function       : AI Recommendation and Prediction
 * ============================================================
 * A family of interchangeable rental-price prediction algorithms.
 * Every algorithm receives the same inputs and returns a predicted total,
 * so the AI module can run, compare and swap them freely.
 */
public interface PricePredictionStrategy {

    /** Display name shown on the admin "Model / strategy comparison" panel. */
    String getName();

    /**
     * @param vehicle          the vehicle being rented
     * @param days             number of chargeable rental days (>= 1)
     * @param completedHistory past COMPLETED bookings the strategy may learn from
     * @return predicted total rental price in LKR
     */
    double predictTotal(Vehicle vehicle, long days, List<Booking> completedHistory);
}
