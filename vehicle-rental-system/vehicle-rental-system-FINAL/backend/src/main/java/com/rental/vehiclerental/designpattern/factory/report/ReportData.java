package com.rental.vehiclerental.designpattern.factory.report;

import com.rental.vehiclerental.model.Booking;
import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/**
 * The raw data every report is generated from (loaded once by ReportController).
 * Part of the FACTORY pattern - Owner: Pathirana M P K S J (IT25102488).
 */
public class ReportData {

    private final List<Vehicle> vehicles;
    private final List<Booking> bookings;

    public ReportData(List<Vehicle> vehicles, List<Booking> bookings) {
        this.vehicles = vehicles;
        this.bookings = bookings;
    }

    public List<Vehicle> getVehicles() { return vehicles; }
    public List<Booking> getBookings() { return bookings; }
}
