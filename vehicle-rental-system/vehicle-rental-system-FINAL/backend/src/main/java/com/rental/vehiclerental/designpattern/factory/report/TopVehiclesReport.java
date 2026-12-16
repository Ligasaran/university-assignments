package com.rental.vehiclerental.designpattern.factory.report;

import com.rental.vehiclerental.model.Booking;
import com.rental.vehiclerental.model.Vehicle;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * CONCRETE PRODUCT - the 8 most rented vehicles, highest booking count first.
 * Owner: Pathirana M P K S J (IT25102488)
 */
public class TopVehiclesReport implements Report {

    private static final int LIMIT = 8;

    @Override
    public String getType() { return "top-vehicles"; }

    @Override
    public String getTitle() { return "Most rented vehicles"; }

    @Override
    public Map<String, Object> generate(ReportData data) {
        Map<Long, Long> countByVehicle = data.getBookings().stream()
                .filter(b -> b.getVehicle() != null)
                .collect(Collectors.groupingBy(b -> b.getVehicle().getId(), Collectors.counting()));

        // Stable sort: vehicles with equal counts keep their inventory order.
        List<Map<String, Object>> rows = data.getVehicles().stream()
                .sorted(Comparator.comparingLong((Vehicle v) -> countByVehicle.getOrDefault(v.getId(), 0L)).reversed())
                .limit(LIMIT)
                .map(v -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", v.getId());
                    row.put("name", v.getName());
                    row.put("brand", v.getBrand());
                    row.put("type", v.getType());
                    row.put("bookingCount", countByVehicle.getOrDefault(v.getId(), 0L));
                    return row;
                })
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("title", getTitle());
        result.put("rows", rows);
        return result;
    }
}
