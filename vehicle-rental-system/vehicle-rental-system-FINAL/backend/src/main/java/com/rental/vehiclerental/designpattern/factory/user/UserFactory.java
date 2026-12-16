package com.rental.vehiclerental.designpattern.factory.user;

import com.rental.vehiclerental.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * ============================================================
 *  DESIGN PATTERN : FACTORY METHOD (Creational)
 *  Owner          : Jayaratne L S (IT25101457)
 *  Function       : User Registration and Profile Management
 * ============================================================
 *
 * Problem it solves:
 *   Creating a correct User took many steps that were repeated in different
 *   places (UserController.register and DataSeeder): copy the fields, hash the
 *   password, pick the role, decide whether the email is already verified,
 *   generate a verification token. Forgetting one step (e.g. hashing the
 *   password) would be a serious bug.
 *
 * Solution:
 *   All creation logic lives here. Callers only say WHAT they want
 *   (AccountType.CUSTOMER or AccountType.ADMIN) and the factory decides HOW
 *   to build it:
 *     CUSTOMER -> role CUSTOMER, email NOT verified, new verification token
 *     ADMIN    -> role ADMIN,    email verified,     no token
 *   Every account gets a BCrypt-hashed password - plain text never leaves
 *   this class.
 */
@Component
public class UserFactory {

    private final PasswordEncoder passwordEncoder;

    public UserFactory(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /** The factory method: builds the right kind of account for the given type. */
    public User createUser(AccountType type, String fullName, String email, String nic,
                           String phone, String rawPassword) {
        User user = new User();
        user.setFullName(trim(fullName));
        user.setEmail(trim(email));
        user.setNic(trim(nic));
        user.setPhone(trim(phone));
        user.setPassword(passwordEncoder.encode(rawPassword));

        switch (type) {
            case CUSTOMER -> {
                user.setRole("CUSTOMER");
                user.setEmailVerified(false);
                user.setVerificationToken(UUID.randomUUID().toString());
            }
            case ADMIN -> {
                user.setRole("ADMIN");
                user.setEmailVerified(true);   // admins are created internally, not via sign-up
                user.setVerificationToken(null);
            }
        }
        return user;
    }

    /** Self-registration from register.html - always a customer awaiting email verification. */
    public User createCustomer(String fullName, String email, String nic, String phone, String rawPassword) {
        return createUser(AccountType.CUSTOMER, fullName, email, nic, phone, rawPassword);
    }

    /** Seeded demo customers skip the verification email so they can log in immediately. */
    public User createVerifiedCustomer(String fullName, String email, String nic, String phone, String rawPassword) {
        User user = createCustomer(fullName, email, nic, phone, rawPassword);
        user.setEmailVerified(true);
        user.setVerificationToken(null);
        return user;
    }

    public User createAdmin(String fullName, String email, String nic, String phone, String rawPassword) {
        return createUser(AccountType.ADMIN, fullName, email, nic, phone, rawPassword);
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
