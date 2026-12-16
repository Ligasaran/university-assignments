package com.rental.vehiclerental.controller;

import com.rental.vehiclerental.designpattern.decorator.notification.BookingEvent;
import com.rental.vehiclerental.designpattern.decorator.notification.BookingEventType;
import com.rental.vehiclerental.designpattern.decorator.notification.BookingNotifier;
import com.rental.vehiclerental.service.RentalCostCalculator;
import com.rental.vehiclerental.designpattern.strategy.payment.PaymentContext;
import com.rental.vehiclerental.designpattern.strategy.payment.PaymentDetails;
import com.rental.vehiclerental.designpattern.strategy.payment.PaymentResult;
import com.rental.vehiclerental.designpattern.strategy.payment.PaymentStrategy;
import com.rental.vehiclerental.dto.BookingRequest;
import com.rental.vehiclerental.model.Booking;
import com.rental.vehiclerental.model.User;
import com.rental.vehiclerental.model.Vehicle;
import com.rental.vehiclerental.repository.BookingRepository;
import com.rental.vehiclerental.repository.UserRepository;
import com.rental.vehiclerental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Booking endpoints. Uses two design patterns:
 *  - DECORATOR  BookingNotifier   (Sharaas)   - log + email + SMS notifications, stacked
 *  - STRATEGY   PaymentStrategy   (Ligasaran) - card / cash payment rules
 */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    // DECORATOR: SMS -> Email -> Activity log stack, built in NotificationConfig
    @Autowired
    private BookingNotifier bookingNotifier;

    // STRATEGY: every PaymentStrategy bean, looked up by its method name ("CARD", "CASH")
    private final Map<String, PaymentStrategy> paymentStrategies;

    public BookingController(List<PaymentStrategy> strategies) {
        this.paymentStrategies = strategies.stream()
                .collect(Collectors.toMap(s -> s.getMethodName().toUpperCase(), Function.identity()));
    }

    // One place for the "days x price" rule (also used by the AI module)
    private final RentalCostCalculator costCalculator = new RentalCostCalculator();

    // GET /api/bookings  (Admin: all bookings, optionally ?customerId=)
    @GetMapping
    public List<Booking> getBookings(@RequestParam(required = false) Long customerId) {
        if (customerId != null) {
            return bookingRepository.findByCustomerId(customerId);
        }
        return bookingRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBooking(@PathVariable Long id) {
        return bookingRepository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // POST /api/bookings  (Create - Customer books a vehicle)
    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest req) {
        if (req.vehicleId == null || req.customerId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "vehicleId and customerId are required."));
        }
        Vehicle vehicle = vehicleRepository.findById(req.vehicleId).orElse(null);
        User customer = userRepository.findById(req.customerId).orElse(null);

        if (vehicle == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Vehicle not found."));
        }
        if (customer == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Customer not found."));
        }
        if (!"AVAILABLE".equalsIgnoreCase(vehicle.getStatus())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Selected vehicle is not available."));
        }
        String dateError = costCalculator.validateDates(req.startDate, req.endDate);
        if (dateError != null) {
            return ResponseEntity.badRequest().body(Map.of("message", dateError));
        }
        if (req.startDate.isBefore(LocalDate.now())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Pick-up date cannot be in the past."));
        }

        Booking booking = new Booking();
        booking.setVehicle(vehicle);
        booking.setCustomer(customer);
        booking.setStartDate(req.startDate);
        booking.setEndDate(req.endDate);
        booking.setTotalCost(costCalculator.calculateTotalCost(vehicle.getPricePerDay(), req.startDate, req.endDate));
        booking.setStatus("CONFIRMED");
        booking.setPaymentStatus("UNPAID");

        Booking saved = bookingRepository.save(booking);

        reserveVehicle(vehicle);
        bookingNotifier.send(new BookingEvent(BookingEventType.CREATED, saved));

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Only these are real booking statuses - anything else is rejected up front
    // so a frontend typo can never silently save garbage into the database.
    private static final Set<String> VALID_BOOKING_STATUSES =
            Set.of("PENDING", "CONFIRMED", "CANCELLED", "COMPLETED");

    // PATCH /api/bookings/{id}/status  (Admin: approve / cancel / complete)
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String rawStatus = body.get("status");
        if (rawStatus == null || !VALID_BOOKING_STATUSES.contains(rawStatus.toUpperCase())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "status must be one of CONFIRMED, CANCELLED, COMPLETED."));
        }
        String newStatus = rawStatus.toUpperCase();

        return bookingRepository.findById(id)
                .map(booking -> {
                    String previousStatus = booking.getStatus();
                    booking.setStatus(newStatus);

                    // Cancelling a booking that was already paid refunds it.
                    if ("CANCELLED".equals(newStatus) && "PAID".equalsIgnoreCase(booking.getPaymentStatus())) {
                        booking.setPaymentStatus("REFUNDED");
                    }
                    // A refunded booking that is re-confirmed must be paid again.
                    if ("CONFIRMED".equals(newStatus) && "REFUNDED".equalsIgnoreCase(booking.getPaymentStatus())) {
                        booking.setPaymentStatus("UNPAID");
                    }

                    Booking saved = bookingRepository.save(booking);

                    // Free up (or reserve) the vehicle depending on the new booking status
                    if ("CANCELLED".equals(newStatus) || "COMPLETED".equals(newStatus)) {
                        freeVehicle(saved.getVehicle());
                    } else if ("CONFIRMED".equals(newStatus)) {
                        reserveVehicle(saved.getVehicle());
                    }
                    bookingNotifier.send(new BookingEvent(BookingEventType.STATUS_CHANGED, saved, previousStatus));

                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // PATCH /api/bookings/{id}/pay  (simulated payment)
    // Optional body: { "method": "CARD", "cardNumber": "...", "expiry": "MM/YY", "cvv": "..." }
    //             or { "method": "CASH" }
    // With no body the booking is simply marked PAID, as before (My Bookings "Pay" button).
    @PatchMapping("/{id}/pay")
    public ResponseEntity<?> markPaid(@PathVariable Long id, @RequestBody(required = false) PaymentDetails details) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return ResponseEntity.notFound().build();
        }

        if (details != null && details.method != null && !details.method.isBlank()) {
            // STRATEGY: choose the payment behaviour at runtime from the requested method.
            PaymentStrategy strategy = paymentStrategies.get(details.method.trim().toUpperCase());
            if (strategy == null) {
                return ResponseEntity.badRequest().body(Map.of("message",
                        "Unsupported payment method. Use one of: " + String.join(", ", paymentStrategies.keySet())));
            }
            PaymentContext paymentContext = new PaymentContext(strategy);
            double amount = booking.getTotalCost() == null ? 0 : booking.getTotalCost();
            PaymentResult result = paymentContext.executePayment(amount, details);
            if (!result.isSuccess()) {
                return ResponseEntity.badRequest().body(Map.of("message", result.getMessage()));
            }
            System.out.println(">> [Payment] booking #" + booking.getId() + " paid via " + result.getReference());
        }

        booking.setPaymentStatus("PAID");
        Booking saved = bookingRepository.save(booking);
        bookingNotifier.send(new BookingEvent(BookingEventType.PAID, saved));
        return ResponseEntity.ok(saved);
    }

    // PUT /api/bookings/{id}  (Update dates - Admin/Customer)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBooking(@PathVariable Long id, @RequestBody BookingRequest req) {
        String dateError = costCalculator.validateDates(req.startDate, req.endDate);
        if (dateError != null) {
            return ResponseEntity.badRequest().body(Map.of("message", dateError));
        }
        return bookingRepository.findById(id)
                .map(booking -> {
                    booking.setStartDate(req.startDate);
                    booking.setEndDate(req.endDate);
                    booking.setTotalCost(costCalculator.calculateTotalCost(
                            booking.getVehicle().getPricePerDay(), req.startDate, req.endDate));
                    return ResponseEntity.ok(bookingRepository.save(booking));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/bookings/{id}  (Delete - Admin)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        return bookingRepository.findById(id)
                .map(booking -> {
                    bookingRepository.delete(booking);
                    // Only an active booking was holding the vehicle. Deleting an old
                    // CANCELLED/COMPLETED record must not free a vehicle that a different,
                    // current booking has reserved.
                    if ("CONFIRMED".equalsIgnoreCase(booking.getStatus()) || "PENDING".equalsIgnoreCase(booking.getStatus())) {
                        freeVehicle(booking.getVehicle());
                    }
                    bookingNotifier.send(new BookingEvent(BookingEventType.DELETED, booking));
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private void reserveVehicle(Vehicle vehicle) {
        vehicle.setStatus("RESERVED");
        vehicleRepository.save(vehicle);
    }

    private void freeVehicle(Vehicle vehicle) {
        vehicle.setStatus("AVAILABLE");
        vehicleRepository.save(vehicle);
    }
}
