package com.rental.vehiclerental.designpattern.decorator.notification;

import com.rental.vehiclerental.model.Booking;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * CONCRETE COMPONENT - the basic notifier: one audit line per booking change
 * in the server console. Every decorator stack is built on top of this.
 * Owner: Sharaas M S M (IT25100533)
 */
public class ActivityLogNotifier implements BookingNotifier {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void send(BookingEvent event) {
        Booking b = event.getBooking();
        String vehicle = b.getVehicle() != null ? b.getVehicle().getName() : "-";
        String customer = b.getCustomer() != null ? b.getCustomer().getEmail() : "-";
        String change = event.getPreviousStatus() != null
                ? event.getPreviousStatus() + " -> " + b.getStatus()
                : b.getStatus();
        System.out.println(">> [BookingLog " + LocalDateTime.now().format(TIME) + "] "
                + event.getType() + " | booking #" + b.getId()
                + " | " + vehicle + " | " + customer
                + " | status " + change + " | payment " + b.getPaymentStatus());
    }
}
