package com.rental.vehiclerental.designpattern.strategy.pricing;

import com.rental.vehiclerental.model.Booking;
import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/**
 * CONCRETE STRATEGY A - the vehicle's own listed daily rate x days.
 * Owner: Ishki M A (IT25103555)
 */
public class VehicleRateStrategy implements PricePredictionStrategy {

    @Override
    public String getName() {
        return "Vehicle Rate Strategy";
    }

    @Override
    public double predictTotal(Vehicle vehicle, long days, List<Booking> completedHistory) {
        return vehicle.getPricePerDay() * days;
    }
}
