package com.rental.vehiclerental.designpattern.factory.report;

import com.rental.vehiclerental.model.Booking;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CONCRETE PRODUCT - headline figures for the Reports tab.
 * Revenue = sum of totalCost for PAID bookings only (as checked in TC-VR-09).
 * Owner: Pathirana M P K S J (IT25102488)
 */
public class SummaryReport implements Report {

    @Override
    public String getType() { return "summary"; }

    @Override
    public String getTitle() { return "Booking & revenue summary"; }

    @Override
    public Map<String, Object> generate(ReportData data) {
        List<Booking> bookings = data.getBookings();

        long completed = bookings.stream().filter(b -> "COMPLETED".equalsIgnoreCase(b.getStatus())).count();
        long cancelled = bookings.stream().filter(b -> "CANCELLED".equalsIgnoreCase(b.getStatus())).count();
        double revenue = bookings.stream()
                .filter(b -> "PAID".equalsIgnoreCase(b.getPaymentStatus()))
                .mapToDouble(b -> b.getTotalCost() == null ? 0 : b.getTotalCost())
                .sum();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("title", getTitle());
        result.put("totalBookings", bookings.size());
        result.put("totalRevenue", revenue);
        result.put("completedBookings", completed);
        result.put("cancelledBookings", cancelled);
        return result;
    }
}
