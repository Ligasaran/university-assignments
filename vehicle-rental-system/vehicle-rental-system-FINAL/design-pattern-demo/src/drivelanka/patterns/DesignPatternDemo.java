package drivelanka.patterns;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * DriveLanka - Design Pattern Demo (SE2030, Group Y2-S1-MLB-B7G1-08)
 *
 * A self-contained console version of the patterns used in the real Spring
 * Boot backend (see backend/src/main/java/.../designpattern/).
 * No database or server needed - just run this file in NetBeans/IntelliJ.
 *
 *   1. FACTORY    - UserFactory              (Jayaratne L S       IT25101457)
 *   2. DECORATOR  - VehicleSearch filters    (Navoda W P T        IT25103341)
 *   3. DECORATOR  - BookingNotifier          (Sharaas M S M       IT25100533)
 *   4. STRATEGY   - PaymentStrategy          (Ligasaran N         IT25101680)
 *   5. STRATEGY   - PricePredictionStrategy  (Ishki M A           IT25103555)
 *   6. FACTORY    - ReportFactory            (Pathirana M P K S J IT25102488)
 */
public class DesignPatternDemo {

    // ======================= simple domain objects =======================
    static class Vehicle {
        final String name, brand, type; final double pricePerDay; String status;
        Vehicle(String name, String brand, String type, double price, String status) {
            this.name = name; this.brand = brand; this.type = type; this.pricePerDay = price; this.status = status; }
        public String toString() { return name + " (" + type + ", LKR " + String.format("%,.0f", pricePerDay) + ", " + status + ")"; }
    }
    static class User { String fullName, email, phone, role, verificationToken; boolean emailVerified; }
    static class Booking {
        static int nextId = 1;
        final int id = nextId++; final Vehicle vehicle; final User customer; final LocalDate start, end;
        double totalCost; String status = "CONFIRMED", paymentStatus = "UNPAID";
        Booking(Vehicle v, User c, LocalDate s, LocalDate e) { vehicle = v; customer = c; start = s; end = e;
            totalCost = Math.max(1, ChronoUnit.DAYS.between(s, e)) * v.pricePerDay; }
    }

    // ======================= FACTORY (users) =======================
    enum AccountType { CUSTOMER, ADMIN }
    static class UserFactory {
        User createUser(AccountType type, String name, String email, String phone) {   // the factory method
            User u = new User(); u.fullName = name; u.email = email; u.phone = phone;
            switch (type) {
                case CUSTOMER -> { u.role = "CUSTOMER"; u.emailVerified = false; u.verificationToken = UUID.randomUUID().toString().substring(0, 8); }
                case ADMIN -> { u.role = "ADMIN"; u.emailVerified = true; }
            }
            return u;
        }
    }

    // ======================= FACTORY (reports) =======================
    interface Report { String generate(List<Booking> bookings); }
    static class SummaryReport implements Report {
        public String generate(List<Booking> b) {
            double revenue = b.stream().filter(x -> x.paymentStatus.equals("PAID")).mapToDouble(x -> x.totalCost).sum();
            return "bookings: " + b.size() + " | revenue (PAID): LKR " + String.format("%,.0f", revenue);
        }
    }
    static class CustomerActivityReport implements Report {
        public String generate(List<Booking> b) {
            StringBuilder sb = new StringBuilder();
            b.stream().map(x -> x.customer.fullName).distinct().forEach(n ->
                    sb.append(n).append(": ").append(b.stream().filter(x -> x.customer.fullName.equals(n)).count()).append(" booking(s) "));
            return sb.toString().trim();
        }
    }
    static class ReportFactory {
        Report createReport(String type) {                                               // the factory method
            return switch (type) {
                case "summary" -> new SummaryReport();
                case "customer-activity" -> new CustomerActivityReport();
                default -> throw new IllegalArgumentException("Unknown report type '" + type + "'");
            };
        }
    }

    // ======================= STRATEGY (payment) =======================
    interface PaymentStrategy { String pay(double amount); }            // null = approved, else the error
    static class CardPaymentStrategy implements PaymentStrategy {
        final String card, expiry, cvv;
        CardPaymentStrategy(String card, String expiry, String cvv) { this.card = card; this.expiry = expiry; this.cvv = cvv; }
        public String pay(double amount) {
            String d = card.replaceAll("\\D", "");
            if (d.length() != 16 || !luhn(d)) return "Enter a valid 16-digit card number.";
            int m = Integer.parseInt(expiry.substring(0, 2)), y = 2000 + Integer.parseInt(expiry.substring(3));
            if (m < 1 || m > 12) return "Expiry month must be between 01 and 12.";
            LocalDate now = LocalDate.now();
            if (y < now.getYear() || (y == now.getYear() && m < now.getMonthValue())) return "This card has expired.";
            if (!cvv.matches("\\d{3,4}")) return "CVV must be 3 or 4 digits.";
            return null;
        }
        static boolean luhn(String d) { int s = 0; boolean alt = false;
            for (int i = d.length() - 1; i >= 0; i--) { int x = d.charAt(i) - '0'; if (alt) { x *= 2; if (x > 9) x -= 9; } s += x; alt = !alt; }
            return s % 10 == 0; }
    }
    static class CashPaymentStrategy implements PaymentStrategy {
        public String pay(double amount) { return amount > 0 ? null : "Nothing to pay."; }
    }
    static class PaymentContext {
        private PaymentStrategy strategy;
        PaymentContext(PaymentStrategy s) { strategy = s; }
        void setPaymentStrategy(PaymentStrategy s) { strategy = s; }         // switch at runtime
        String executePayment(double amount) { return strategy.pay(amount); } // delegate
    }

    // ======================= STRATEGY (AI price prediction) =======================
    interface PricePredictionStrategy { String name(); double predict(Vehicle v, long days, List<Vehicle> history); }
    static class VehicleRateStrategy implements PricePredictionStrategy {
        public String name() { return "Vehicle Rate Strategy"; }
        public double predict(Vehicle v, long days, List<Vehicle> history) { return v.pricePerDay * days; }
    }
    static class CategoryAverageStrategy implements PricePredictionStrategy {
        public String name() { return "Category Average Strategy"; }
        public double predict(Vehicle v, long days, List<Vehicle> history) {
            return history.stream().filter(h -> h.type.equals(v.type)).mapToDouble(h -> h.pricePerDay).average().orElse(v.pricePerDay) * days;
        }
    }
    static class PricePredictor {
        private PricePredictionStrategy strategy;
        PricePredictor(PricePredictionStrategy s) { strategy = s; }
        void setStrategy(PricePredictionStrategy s) { strategy = s; }
        double predict(Vehicle v, long days, List<Vehicle> history) { return strategy.predict(v, days, history); }
    }

    // ======================= DECORATOR (vehicle search) =======================
    interface VehicleSearch { List<Vehicle> search(); }                                 // component
    static class AllVehiclesSearch implements VehicleSearch {                           // concrete component
        final List<Vehicle> fleet; AllVehiclesSearch(List<Vehicle> fleet) { this.fleet = fleet; }
        public List<Vehicle> search() { return fleet; }
    }
    static abstract class VehicleSearchDecorator implements VehicleSearch {            // base decorator
        protected final VehicleSearch wrapped;
        VehicleSearchDecorator(VehicleSearch wrapped) { this.wrapped = wrapped; }
        public List<Vehicle> search() { return wrapped.search(); }
    }
    static class TypeFilterDecorator extends VehicleSearchDecorator {
        final String type; TypeFilterDecorator(VehicleSearch w, String type) { super(w); this.type = type; }
        public List<Vehicle> search() { return super.search().stream().filter(v -> v.type.equalsIgnoreCase(type)).toList(); }
    }
    static class StatusFilterDecorator extends VehicleSearchDecorator {
        final String status; StatusFilterDecorator(VehicleSearch w, String status) { super(w); this.status = status; }
        public List<Vehicle> search() { return super.search().stream().filter(v -> v.status.equalsIgnoreCase(status)).toList(); }
    }
    static class KeywordFilterDecorator extends VehicleSearchDecorator {
        final String kw; KeywordFilterDecorator(VehicleSearch w, String kw) { super(w); this.kw = kw.toLowerCase(); }
        public List<Vehicle> search() { return super.search().stream()
                .filter(v -> v.name.toLowerCase().contains(kw) || v.brand.toLowerCase().contains(kw)).toList(); }
    }
    static class PriceSortDecorator extends VehicleSearchDecorator {
        PriceSortDecorator(VehicleSearch w) { super(w); }
        public List<Vehicle> search() { return super.search().stream().sorted(Comparator.comparingDouble((Vehicle v) -> v.pricePerDay)).toList(); }
    }

    // ======================= DECORATOR (booking notifications) =======================
    interface BookingNotifier { void send(String event, Booking b); }                  // component
    static class ActivityLogNotifier implements BookingNotifier {                       // concrete component
        public void send(String event, Booking b) {
            System.out.println("   [Log]   " + event + " | booking #" + b.id + " | status " + b.status + " | payment " + b.paymentStatus);
        }
    }
    static abstract class BookingNotifierDecorator implements BookingNotifier {        // base decorator
        protected final BookingNotifier wrapped;
        BookingNotifierDecorator(BookingNotifier wrapped) { this.wrapped = wrapped; }
        public void send(String event, Booking b) { wrapped.send(event, b); }
    }
    static class EmailNotifierDecorator extends BookingNotifierDecorator {
        EmailNotifierDecorator(BookingNotifier w) { super(w); }
        public void send(String event, Booking b) {
            super.send(event, b);
            String subject = switch (event) { case "CREATED" -> "Booking received"; case "PAID" -> "Payment receipt";
                case "COMPLETED" -> "Your rental is complete"; default -> null; };
            if (subject != null) System.out.println("   [Email] \"" + subject + "\" -> " + b.customer.email);
        }
    }
    static class SmsNotifierDecorator extends BookingNotifierDecorator {
        SmsNotifierDecorator(BookingNotifier w) { super(w); }
        public void send(String event, Booking b) {
            super.send(event, b);
            System.out.println("   [SMS]   to " + b.customer.phone + ": booking #" + b.id + " " + event.toLowerCase());
        }
    }

    // ======================= main =======================
    public static void main(String[] args) {
        LocalDate pickUp = LocalDate.now().plusDays(1), ret = pickUp.plusDays(3);
        List<Vehicle> fleet = List.of(
                new Vehicle("Axio", "Toyota", "Car", 11000, "AVAILABLE"),
                new Vehicle("Prius", "Toyota", "Car", 12500, "RENTED"),
                new Vehicle("Corolla", "Toyota", "Car", 10500, "AVAILABLE"),
                new Vehicle("X-Trail", "Nissan", "SUV", 15500, "AVAILABLE"),
                new Vehicle("CR-V", "Honda", "SUV", 15000, "AVAILABLE"),
                new Vehicle("Tucson", "Hyundai", "SUV", 15800, "MAINTENANCE"),
                new Vehicle("Hiace", "Toyota", "Van", 16500, "AVAILABLE"));
        Vehicle axio = fleet.get(0), hiace = fleet.get(6);

        title("1. FACTORY - UserFactory (Jayaratne L S, IT25101457)");
        UserFactory users = new UserFactory();
        User kasun = users.createUser(AccountType.CUSTOMER, "Kasun Silva", "kasun@example.com", "0712345678");
        User admin = users.createUser(AccountType.ADMIN, "System Admin", "admin@rentalsystem.lk", "0770000000");
        System.out.println("createUser(CUSTOMER) -> role=" + kasun.role + ", verified=" + kasun.emailVerified + ", token=" + kasun.verificationToken);
        System.out.println("createUser(ADMIN)    -> role=" + admin.role + ",    verified=" + admin.emailVerified + ",  token=" + admin.verificationToken);

        title("2. DECORATOR - VehicleSearch filters (Navoda W P T, IT25103341)");
        VehicleSearch search = new AllVehiclesSearch(fleet);
        System.out.println("AllVehiclesSearch                       -> " + search.search().size() + " vehicles");
        search = new TypeFilterDecorator(search, "SUV");
        System.out.println("+ TypeFilterDecorator(SUV)              -> " + search.search());
        search = new StatusFilterDecorator(search, "AVAILABLE");
        System.out.println("+ StatusFilterDecorator(AVAILABLE)      -> " + search.search());
        search = new PriceSortDecorator(search);
        System.out.println("+ PriceSortDecorator(low to high)       -> " + search.search());
        System.out.println("Keyword \"toyota\" + StatusFilter(AVAILABLE) -> "
                + new StatusFilterDecorator(new KeywordFilterDecorator(new AllVehiclesSearch(fleet), "toyota"), "AVAILABLE").search());

        title("3. DECORATOR - BookingNotifier (Sharaas M S M, IT25100533)");
        Booking booking = new Booking(axio, kasun, pickUp, ret);
        BookingNotifier basic = new ActivityLogNotifier();
        System.out.println("Basic notifier only (log):");
        basic.send("CREATED", booking);
        BookingNotifier full = new SmsNotifierDecorator(new EmailNotifierDecorator(basic));
        System.out.println("Decorated: SMS( Email( Log ) ):");
        full.send("CREATED", booking);

        title("4. STRATEGY - PaymentStrategy (Ligasaran N, IT25101680)");
        PaymentContext payment = new PaymentContext(new CardPaymentStrategy("4242 4242 4242 4241", "12/28", "123"));
        System.out.println("Card 4242 4242 4242 4241 -> " + payment.executePayment(booking.totalCost));
        payment.setPaymentStrategy(new CardPaymentStrategy("4242 4242 4242 4242", "01/25", "123"));
        System.out.println("Card with expiry 01/25   -> " + payment.executePayment(booking.totalCost));
        payment.setPaymentStrategy(new CardPaymentStrategy("4242 4242 4242 4242", "12/28", "123"));
        System.out.println("Card 4242 4242 4242 4242 -> " + (payment.executePayment(booking.totalCost) == null ? "APPROVED" : "declined"));
        booking.paymentStatus = "PAID";
        full.send("PAID", booking);
        payment.setPaymentStrategy(new CashPaymentStrategy());
        System.out.println("Strategy switched at runtime to CASH -> " + (payment.executePayment(16500) == null ? "APPROVED" : "declined"));

        title("5. STRATEGY - PricePredictionStrategy (Ishki M A, IT25103555)");
        PricePredictor predictor = new PricePredictor(new VehicleRateStrategy());
        System.out.println(String.format("%-27s Axio x 3 days -> LKR %,.0f", "Vehicle Rate Strategy", predictor.predict(axio, 3, fleet)));
        predictor.setStrategy(new CategoryAverageStrategy());
        System.out.println(String.format("%-27s Axio x 3 days -> LKR %,.0f", "Category Average Strategy", predictor.predict(axio, 3, fleet)));

        title("6. FACTORY - ReportFactory (Pathirana M P K S J, IT25102488)");
        Booking second = new Booking(hiace, kasun, pickUp, pickUp.plusDays(2));
        List<Booking> all = new ArrayList<>(List.of(booking, second));
        ReportFactory reports = new ReportFactory();
        for (String type : new String[]{"summary", "customer-activity"}) {
            Report r = reports.createReport(type);
            System.out.println(String.format("createReport(\"%s\") -> %-22s %s", type, r.getClass().getSimpleName(), r.generate(all)));
        }
        try { reports.createReport("profit"); } catch (IllegalArgumentException e) { System.out.println("createReport(\"profit\") -> " + e.getMessage()); }
    }

    static void title(String t) { System.out.println("\n========== " + t + " =========="); }
}
