package com.rental.vehiclerental.designpattern.decorator.notification;

import com.rental.vehiclerental.model.Booking;

/**
 * What happened, to which booking, and the status it had before.
 * Part of the DECORATOR pattern - Owner: Sharaas M S M (IT25100533).
 */
public class BookingEvent {

    private final BookingEventType type;
    private final Booking booking;
    private final String previousStatus;

    public BookingEvent(BookingEventType type, Booking booking, String previousStatus) {
        this.type = type;
        this.booking = booking;
        this.previousStatus = previousStatus;
    }

    public BookingEvent(BookingEventType type, Booking booking) {
        this(type, booking, null);
    }

    public BookingEventType getType() { return type; }
    public Booking getBooking() { return booking; }
    public String getPreviousStatus() { return previousStatus; }
    public String getNewStatus() { return booking.getStatus(); }
}
