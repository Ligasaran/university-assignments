package com.rental.vehiclerental.designpattern.strategy.pricing;

import com.rental.vehiclerental.model.Booking;
import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/**
 * CONCRETE STRATEGY B - average daily rate of the same vehicle category
 * (Car, Van, SUV, ...) across past completed bookings, x days.
 * Falls back to the vehicle's own rate if the category has no history.
 * Owner: Ishki M A (IT25103555)
 */
public class CategoryAverageStrategy implements PricePredictionStrategy {

    @Override
    public String getName() {
        return "Category Average Strategy";
    }

    @Override
    public double predictTotal(Vehicle vehicle, long days, List<Booking> completedHistory) {
        double categoryAverageRate = completedHistory.stream()
                .filter(b -> b.getVehicle().getType().equalsIgnoreCase(vehicle.getType()))
                .mapToDouble(b -> b.getVehicle().getPricePerDay())
                .average()
                .orElse(vehicle.getPricePerDay());
        return categoryAverageRate * days;
    }
}
