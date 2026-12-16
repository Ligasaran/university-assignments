package com.rental.vehiclerental.controller;

import com.rental.vehiclerental.model.Booking;
import com.rental.vehiclerental.model.Review;
import com.rental.vehiclerental.model.User;
import com.rental.vehiclerental.model.Vehicle;
import com.rental.vehiclerental.repository.BookingRepository;
import com.rental.vehiclerental.repository.ReviewRepository;
import com.rental.vehiclerental.repository.UserRepository;
import com.rental.vehiclerental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rental.vehiclerental.service.RentalCostCalculator;
import com.rental.vehiclerental.designpattern.strategy.pricing.CategoryAverageStrategy;
import com.rental.vehiclerental.designpattern.strategy.pricing.HistoryCalibratedStrategy;
import com.rental.vehiclerental.designpattern.strategy.pricing.PricePredictionStrategy;
import com.rental.vehiclerental.designpattern.strategy.pricing.PricePredictor;
import com.rental.vehiclerental.designpattern.strategy.pricing.VehicleRateStrategy;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;


/**
 * AI Recommendation and Prediction (UC-04) - Owner: Ishki M A (IT25103555)
 *
 * Price prediction and the model comparison use the STRATEGY pattern
 * (designpattern/strategy/pricing): each pricing algorithm is its own class
 * and PricePredictor is the context that runs whichever one is set.
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired private VehicleRepository vehicleRepository;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ReviewRepository reviewRepository;


    @GetMapping("/recommendations")
    public Map<String, Object> getRecommendations(@RequestParam(required = false) Long customerId) {
        List<Booking> history = customerId != null ? bookingRepository.findByCustomerId(customerId) : List.of();

        String basis;
        String preferredType = null;
        String preferredBrand = null;
        Double maxBudget = null;

        if (!history.isEmpty()) {
            Map<String, Long> typeCounts = history.stream()
                    .map(b -> b.getVehicle().getType())
                    .collect(Collectors.groupingBy(t -> t, Collectors.counting()));
            Map<String, Long> brandCounts = history.stream()
                    .map(b -> b.getVehicle().getBrand())
                    .collect(Collectors.groupingBy(b -> b, Collectors.counting()));

            preferredType = typeCounts.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);
            preferredBrand = brandCounts.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);

            double avgSpendPerDay = history.stream()
                    .mapToDouble(b -> b.getVehicle().getPricePerDay())
                    .average().orElse(10000.0);
            maxBudget = avgSpendPerDay * 1.3;

            basis = "personalized";
        } else {
            basis = "popular";
        }

        List<Vehicle> available = vehicleRepository.findByStatusIgnoreCase("AVAILABLE");
        Map<Long, Long> bookingCountByVehicle = bookingRepository.findAll().stream()
                .collect(Collectors.groupingBy(b -> b.getVehicle().getId(), Collectors.counting()));
        Map<Long, Double> avgRatingByVehicle = reviewRepository.findAll().stream()
                .collect(Collectors.groupingBy(r -> r.getVehicle().getId(),
                        Collectors.averagingInt(Review::getRating)));

        final String fType = preferredType, fBrand = preferredBrand;
        final Double fBudget = maxBudget;

        long maxBookingCount = bookingCountByVehicle.values().stream()
                .mapToLong(Long::longValue).max().orElse(0);
        final long fMaxBookingCount = maxBookingCount;
        final String fBasis = basis;

        final double popularityWeight = "popular".equals(fBasis) ? 0.35 : 0.10;

        List<Map<String, Object>> scored = available.stream()
                .map(v -> {
                    double score = 0.5;
                    if (fType != null && fType.equalsIgnoreCase(v.getType())) score += 0.25;
                    if (fBrand != null && fBrand.equalsIgnoreCase(v.getBrand())) score += 0.15;
                    if (fBudget != null && v.getPricePerDay() <= fBudget) score += 0.10;
                    Double rating = avgRatingByVehicle.get(v.getId());
                    if (rating != null) score += (rating / 5.0) * 0.10;
                    long bCount = bookingCountByVehicle.getOrDefault(v.getId(), 0L);
                    if (fMaxBookingCount > 0) score += popularityWeight * ((double) bCount / fMaxBookingCount);
                    score = Math.min(1.0, score);

                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("vehicle", v);
                    row.put("matchScore", Math.round(score * 100) / 100.0);
                    row.put("bookingCount", bCount);
                    return row;
                })
                .sorted((a, b) -> Double.compare((Double) b.get("matchScore"), (Double) a.get("matchScore")))
                .limit(6)
                .collect(Collectors.toList());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("basis", basis);
        response.put("preferredType", preferredType);
        response.put("preferredBrand", preferredBrand);
        response.put("recommendations", scored);
        return response;
    }


    @PostMapping("/predict-price")
    public ResponseEntity<Map<String, Object>> predictPrice(@RequestBody Map<String, Object> body) {
        Object vehicleIdRaw = body.get("vehicleId");
        Object daysRaw = body.get("days");
        if (vehicleIdRaw == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "vehicleId is required."));
        }
        if (daysRaw == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "days is required."));
        }

        Long vehicleId;
        int days;
        try {
            vehicleId = Long.valueOf(String.valueOf(vehicleIdRaw));
            days = Integer.parseInt(String.valueOf(daysRaw));
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(Map.of("message", "vehicleId and days must be numbers."));
        }
        if (days < 1) {
            return ResponseEntity.badRequest().body(Map.of("message", "days must be at least 1."));
        }

        Vehicle vehicle = vehicleRepository.findById(vehicleId).orElse(null);
        Map<String, Object> res = new LinkedHashMap<>();
        if (vehicle == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Vehicle not found."));
        }

        double baseRate = vehicle.getPricePerDay();
        double naiveTotal = baseRate * days;

        // STRATEGY: the booking-page "AI price estimate" uses the history-calibrated strategy.
        List<Booking> completed = completedBookings();
        HistoryCalibratedStrategy calibrated = new HistoryCalibratedStrategy();
        PricePredictor predictor = new PricePredictor(calibrated);

        double calibrationFactor = calibrated.calibrationFactor(vehicle, completed);
        double predictedPrice = predictor.predict(vehicle, days, completed);
        int basedOnBookings = calibrated.categoryHistory(vehicle, completed).size();

        res.put("vehicleId", vehicleId);
        res.put("days", days);
        res.put("baseRatePerDay", baseRate);
        res.put("naiveTotal", naiveTotal);
        res.put("calibrationFactor", Math.round(calibrationFactor * 100) / 100.0);
        res.put("predictedPrice", predictedPrice);
        res.put("strategy", predictor.getStrategy().getName());
        res.put("basedOnBookings", basedOnBookings);
        return ResponseEntity.ok(res);
    }


    @GetMapping("/predict-demand")
    public Map<String, Object> predictDemand(@RequestParam(required = false) String category) {
        List<Booking> relevant = bookingRepository.findAll().stream()
                .filter(b -> category == null || category.isBlank() || category.equalsIgnoreCase(b.getVehicle().getType()))
                .filter(b -> !"CANCELLED".equalsIgnoreCase(b.getStatus()))
                .toList();

        Map<String, Long> byMonth = relevant.stream()
                .collect(Collectors.groupingBy(
                        b -> YearMonth.from(b.getStartDate()).toString(),
                        Collectors.counting()));

        List<Map.Entry<String, Long>> sortedMonths = byMonth.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toList());

        List<Long> lastThree = sortedMonths.stream()
                .skip(Math.max(0, sortedMonths.size() - 3))
                .map(Map.Entry::getValue)
                .toList();

        long predicted = lastThree.isEmpty() ? 0 : Math.round(lastThree.stream().mapToLong(Long::longValue).average().orElse(0));
        String confidence = sortedMonths.size() >= 3 ? (relevant.size() >= 15 ? "high" : "medium") : "low";

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("category", category == null || category.isBlank() ? "all" : category);
        res.put("predictedNextMonthBookings", predicted);
        res.put("confidence", confidence);
        res.put("monthsUsed", sortedMonths.stream()
                .skip(Math.max(0, sortedMonths.size() - 3))
                .map(e -> Map.of("month", e.getKey(), "bookings", e.getValue()))
                .toList());
        res.put("history", sortedMonths.stream()
                .map(e -> Map.of("month", e.getKey(), "bookings", e.getValue()))
                .toList());
        return res;
    }


    @GetMapping("/patterns")
    public Map<String, Object> getBookingPatterns() {
        List<Booking> all = bookingRepository.findAll();
        Map<String, Object> res = new LinkedHashMap<>();

        if (all.isEmpty()) {
            res.put("note", "No booking data yet.");
            return res;
        }

        Map<String, Long> byType = all.stream()
                .collect(Collectors.groupingBy(b -> b.getVehicle().getType(), Collectors.counting()));
        Map<String, Long> byMonth = all.stream()
                .collect(Collectors.groupingBy(
                        b -> b.getStartDate().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                        Collectors.counting()));
        Map<String, Long> byWeekday = all.stream()
                .collect(Collectors.groupingBy(
                        b -> b.getStartDate().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                        Collectors.counting()));

        long cancelled = all.stream().filter(b -> "CANCELLED".equalsIgnoreCase(b.getStatus())).count();

        res.put("mostPopularVehicleType", byType.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null));
        res.put("busiestMonth", byMonth.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null));
        res.put("busiestWeekday", byWeekday.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null));
        res.put("cancellationRatePercent", Math.round((cancelled * 100.0 / all.size()) * 10) / 10.0);
        res.put("totalBookingsAnalyzed", all.size());
        res.put("bookingsByType", byType);
        return res;
    }


    // Optional ?category=Car|Van|SUV|Motorbike evaluates the strategies on that vehicle type only.
    // Without it, all completed bookings are used (the original behaviour).
    @GetMapping("/model-comparison")
    public Map<String, Object> compareModels(@RequestParam(required = false) String category) {
        List<Booking> completed = bookingRepository.findAll().stream()
                .filter(b -> "COMPLETED".equalsIgnoreCase(b.getStatus()))
                .toList();
        boolean byCategory = category != null && !category.isBlank();
        // Bookings the error is measured on (all, or one vehicle type). The strategies still
        // learn from the full history, so the category average stays meaningful.
        List<Booking> evaluated = byCategory
                ? completed.stream().filter(b -> category.equalsIgnoreCase(b.getVehicle().getType())).toList()
                : completed;
        int minimum = byCategory ? 3 : 5;

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("category", byCategory ? category : "all");
        if (evaluated.size() < minimum) {
            res.put("note", "Not enough completed " + (byCategory ? category + " " : "")
                    + "bookings yet for a reliable comparison (need at least " + minimum + ", have " + evaluated.size() + ").");
            res.put("completedBookings", evaluated.size());
            return res;
        }


        // STRATEGY: swap each pricing algorithm into the same context and measure its
        // Mean Absolute Error against what customers actually paid. To compare a new
        // algorithm, just add another PricePredictionStrategy to this list.
        List<PricePredictionStrategy> candidates = List.of(
                new VehicleRateStrategy(),
                new CategoryAverageStrategy());

        RentalCostCalculator calculator = new RentalCostCalculator();
        PricePredictor predictor = new PricePredictor(candidates.get(0));
        Map<String, Double> maeByStrategy = new LinkedHashMap<>();

        for (PricePredictionStrategy strategy : candidates) {
            predictor.setStrategy(strategy);
            double totalError = 0;
            for (Booking b : evaluated) {
                long days = calculator.calculateRentalDays(b.getStartDate(), b.getEndDate());
                double predicted = predictor.predict(b.getVehicle(), days, completed);
                totalError += Math.abs(b.getTotalCost() - predicted);
            }
            maeByStrategy.put(strategy.getName(), Math.round((totalError / evaluated.size()) * 100) / 100.0);
        }

        // Lowest error wins (first one listed wins a tie).
        String best = maeByStrategy.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        List<Map<String, Object>> strategies = new ArrayList<>();
        maeByStrategy.forEach((name, mae) -> strategies.add(strategyRow(name, mae, name.equals(best))));

        res.put("comparedOn", evaluated.size() + " completed " + (byCategory ? category + " " : "") + "bookings");
        res.put("strategies", strategies);
        res.put("bestStrategy", best);
        return res;
    }

    /** All COMPLETED bookings - the history the pricing strategies learn from. */
    private List<Booking> completedBookings() {
        return bookingRepository.findAll().stream()
                .filter(b -> "COMPLETED".equalsIgnoreCase(b.getStatus()))
                .toList();
    }

    private Map<String, Object> strategyRow(String name, double mae, boolean selected) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("name", name);
        row.put("meanAbsoluteError", mae);
        row.put("status", selected ? "selected" : "compared");
        return row;
    }
}
