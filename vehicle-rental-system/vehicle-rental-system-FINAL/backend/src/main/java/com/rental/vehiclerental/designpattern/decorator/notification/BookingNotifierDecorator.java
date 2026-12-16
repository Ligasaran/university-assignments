package com.rental.vehiclerental.designpattern.decorator.notification;

/**
 * ============================================================
 *  DESIGN PATTERN : DECORATOR (Structural) - the base Decorator
 *  Owner          : Sharaas M S M (IT25100533)
 *  Function       : Booking and Customer Management
 * ============================================================
 *
 * Problem it solves:
 *   BookingController sent emails itself, mixed in with booking logic.
 *   Adding another channel (SMS) or turning one off meant editing the
 *   controller, and every combination of channels needed its own code.
 *
 * Solution:
 *   Each channel is a decorator that WRAPS another BookingNotifier, has the
 *   same send() method, lets the wrapped notifier run first, then adds its
 *   own channel. Channels are stacked like layers at startup
 *   (NotificationConfig):
 *
 *     new SmsNotifierDecorator(
 *         new EmailNotifierDecorator(
 *             new ActivityLogNotifier(), emailService))
 *
 *   BookingController only calls notifier.send(event) and never knows how
 *   many layers there are. Removing SMS = removing one line in the config.
 */
public abstract class BookingNotifierDecorator implements BookingNotifier {

    /** The notifier being wrapped (could itself be another decorator). */
    protected final BookingNotifier wrapped;

    protected BookingNotifierDecorator(BookingNotifier wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public void send(BookingEvent event) {
        wrapped.send(event);
    }
}
