package com.rental.vehiclerental.designpattern.factory.report;

import com.rental.vehiclerental.model.Booking;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * CONCRETE PRODUCT - bookings and total amount paid per customer,
 * most active customer first.
 * Owner: Pathirana M P K S J (IT25102488)
 */
public class CustomerActivityReport implements Report {

    @Override
    public String getType() { return "customer-activity"; }

    @Override
    public String getTitle() { return "Customer activity"; }

    @Override
    public Map<String, Object> generate(ReportData data) {
        // TreeMap keyed by customer id -> customers with equal counts stay in id order.
        Map<Long, Map<String, Object>> byCustomer = new TreeMap<>();
        for (Booking b : data.getBookings()) {
            if (b.getCustomer() == null) continue;
            Map<String, Object> row = byCustomer.computeIfAbsent(b.getCustomer().getId(), id -> {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("customerId", id);
                r.put("name", b.getCustomer().getFullName());
                r.put("bookings", 0L);
                r.put("totalPaid", 0.0);
                return r;
            });
            row.put("bookings", (Long) row.get("bookings") + 1);
            if ("PAID".equalsIgnoreCase(b.getPaymentStatus()) && b.getTotalCost() != null) {
                row.put("totalPaid", (Double) row.get("totalPaid") + b.getTotalCost());
            }
        }

        List<Map<String, Object>> rows = byCustomer.values().stream()
                .sorted(Comparator.comparingLong((Map<String, Object> r) -> (Long) r.get("bookings")).reversed())
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("title", getTitle());
        result.put("rows", rows);
        return result;
    }
}
