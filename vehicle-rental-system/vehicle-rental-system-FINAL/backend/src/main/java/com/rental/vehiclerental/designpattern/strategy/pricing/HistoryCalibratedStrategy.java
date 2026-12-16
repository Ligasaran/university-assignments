package com.rental.vehiclerental.designpattern.strategy.pricing;

import com.rental.vehiclerental.service.RentalCostCalculator;
import com.rental.vehiclerental.model.Booking;
import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/**
 * CONCRETE STRATEGY C - listed rate x days, adjusted by how much customers
 * of this category actually paid compared with the list price
 * (calibration factor, clamped to 0.8 - 1.2 so one odd booking can't skew it).
 * This is the strategy behind the "AI price estimate" on the booking page.
 * Owner: Ishki M A (IT25103555)
 */
public class HistoryCalibratedStrategy implements PricePredictionStrategy {

    private static final double MIN_FACTOR = 0.8;
    private static final double MAX_FACTOR = 1.2;

    @Override
    public String getName() {
        return "History Calibrated Strategy";
    }

    @Override
    public double predictTotal(Vehicle vehicle, long days, List<Booking> completedHistory) {
        return Math.round(vehicle.getPricePerDay() * days * calibrationFactor(vehicle, completedHistory));
    }

    /** Ratio of actual paid per-day price to listed price for this vehicle's category. */
    public double calibrationFactor(Vehicle vehicle, List<Booking> completedHistory) {
        List<Booking> categoryHistory = categoryHistory(vehicle, completedHistory);
        if (categoryHistory.isEmpty()) return 1.0;

        RentalCostCalculator calculator = new RentalCostCalculator();
        double avgActualPerDay = categoryHistory.stream()
                .mapToDouble(b -> b.getTotalCost() / calculator.calculateRentalDays(b.getStartDate(), b.getEndDate()))
                .average().orElse(vehicle.getPricePerDay());
        double avgListPerDay = categoryHistory.stream()
                .mapToDouble(b -> b.getVehicle().getPricePerDay())
                .average().orElse(vehicle.getPricePerDay());
        if (avgListPerDay <= 0) return 1.0;

        double factor = avgActualPerDay / avgListPerDay;
        return Math.max(MIN_FACTOR, Math.min(MAX_FACTOR, factor));
    }

    /** Completed bookings for vehicles of the same category. */
    public List<Booking> categoryHistory(Vehicle vehicle, List<Booking> completedHistory) {
        return completedHistory.stream()
                .filter(b -> vehicle.getType().equalsIgnoreCase(b.getVehicle().getType()))
                .toList();
    }
}
