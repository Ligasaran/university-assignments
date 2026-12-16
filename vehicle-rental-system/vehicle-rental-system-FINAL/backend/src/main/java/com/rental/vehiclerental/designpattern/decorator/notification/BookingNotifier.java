package com.rental.vehiclerental.designpattern.decorator.notification;

/**
 * ============================================================
 *  DESIGN PATTERN : DECORATOR (Structural) - the Component interface
 *  Owner          : Sharaas M S M (IT25100533)
 *  Function       : Booking and Customer Management
 * ============================================================
 * Something that can send out a notification about a booking change.
 */
public interface BookingNotifier {
    void send(BookingEvent event);
}
