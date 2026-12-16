package com.rental.vehiclerental.designpattern.decorator.notification;

import com.rental.vehiclerental.model.Booking;

/**
 * CONCRETE DECORATOR - adds an SMS to the customer's phone number on top of
 * whatever it wraps. Like payment, SMS is SIMULATED for academic purposes:
 * the message is printed to the server console instead of being sent.
 * Owner: Sharaas M S M (IT25100533)
 */
public class SmsNotifierDecorator extends BookingNotifierDecorator {

    public SmsNotifierDecorator(BookingNotifier wrapped) {
        super(wrapped);
    }

    @Override
    public void send(BookingEvent event) {
        super.send(event);                     // run the wrapped notifier(s) first
        String text = smsText(event);
        if (text == null) return;
        Booking b = event.getBooking();
        String phone = b.getCustomer() != null ? b.getCustomer().getPhone() : null;
        if (phone == null || phone.isBlank()) return;
        System.out.println(">> [SMS to " + phone + "] " + text);
    }

    private String smsText(BookingEvent event) {
        Booking b = event.getBooking();
        String vehicle = b.getVehicle() != null ? b.getVehicle().getName() : "your vehicle";
        return switch (event.getType()) {
            case CREATED -> "DriveLanka: booking #" + b.getId() + " for " + vehicle + " received ("
                    + b.getStartDate() + " to " + b.getEndDate() + ").";
            case PAID -> "DriveLanka: payment for booking #" + b.getId() + " received. Thank you!";
            case STATUS_CHANGED -> "CANCELLED".equalsIgnoreCase(event.getNewStatus())
                    ? "DriveLanka: booking #" + b.getId() + " has been cancelled."
                    : null;
            case DELETED -> null;
        };
    }
}
