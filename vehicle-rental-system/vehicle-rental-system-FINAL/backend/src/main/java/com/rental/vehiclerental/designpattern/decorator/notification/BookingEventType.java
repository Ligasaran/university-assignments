package com.rental.vehiclerental.designpattern.decorator.notification;

/**
 * The kinds of booking change customers are notified about.
 * Part of the DECORATOR pattern - Owner: Sharaas M S M (IT25100533).
 */
public enum BookingEventType {
    CREATED,        // customer made a new booking
    STATUS_CHANGED, // confirmed, cancelled or completed
    PAID,           // payment was recorded
    DELETED         // admin removed the booking record
}
