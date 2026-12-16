package com.rental.vehiclerental.designpattern.decorator.notification;

import com.rental.vehiclerental.service.EmailService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Builds the decorator stack once at startup and gives it to Spring, so
 * BookingController can simply @Autowire a BookingNotifier.
 *
 *   SMS  ->  Email  ->  Activity log      (each layer wraps the next)
 *
 * Owner: Sharaas M S M (IT25100533)
 */
@Configuration
public class NotificationConfig {

    @Bean
    public BookingNotifier bookingNotifier(EmailService emailService) {
        BookingNotifier notifier = new ActivityLogNotifier();             // base component
        notifier = new EmailNotifierDecorator(notifier, emailService);    // + email
        notifier = new SmsNotifierDecorator(notifier);                    // + SMS (simulated)
        return notifier;
    }
}
