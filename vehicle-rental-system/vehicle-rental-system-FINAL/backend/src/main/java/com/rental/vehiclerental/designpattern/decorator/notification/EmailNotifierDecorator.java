package com.rental.vehiclerental.designpattern.decorator.notification;

import com.rental.vehiclerental.model.Booking;
import com.rental.vehiclerental.service.EmailService;

/**
 * CONCRETE DECORATOR - adds email on top of whatever it wraps.
 *   CREATED                      -> "Booking received"
 *   PAID                         -> "Payment receipt"
 *   STATUS_CHANGED to COMPLETED  -> "Your rental is complete"
 * Owner: Sharaas M S M (IT25100533)
 */
public class EmailNotifierDecorator extends BookingNotifierDecorator {

    private final EmailService emailService;

    public EmailNotifierDecorator(BookingNotifier wrapped, EmailService emailService) {
        super(wrapped);
        this.emailService = emailService;
    }

    @Override
    public void send(BookingEvent event) {
        super.send(event);                     // run the wrapped notifier(s) first
        Booking booking = event.getBooking();
        switch (event.getType()) {
            case CREATED -> emailService.sendBookingReceivedEmail(booking.getCustomer(), booking);
            case PAID -> emailService.sendPaymentReceiptEmail(booking.getCustomer(), booking);
            case STATUS_CHANGED -> {
                if ("COMPLETED".equalsIgnoreCase(event.getNewStatus())) {
                    emailService.sendBookingCompletedEmail(booking.getCustomer(), booking);
                }
            }
            case DELETED -> { /* no email when an admin removes a record */ }
        }
    }
}
