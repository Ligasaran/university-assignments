package com.rental.vehiclerental.designpattern.factory.report;

import java.util.List;

/**
 * ============================================================
 *  DESIGN PATTERN : FACTORY METHOD (Creational) - the Factory / Creator
 *  Owner          : Pathirana M P K S J (IT25102488)
 *  Function       : Vehicle Inventory and Reporting
 * ============================================================
 *
 * Problem it solves:
 *   Report figures were calculated inside the browser (admin.js), so the
 *   logic could not be reused or checked on the server, and every new report
 *   meant more client-side code.
 *
 * Solution:
 *   ReportController asks the factory for a report by name; the factory
 *   decides which concrete class to instantiate. The controller only knows
 *   the Report interface, never the concrete classes.
 *     "summary"           -> SummaryReport
 *     "top-vehicles"      -> TopVehiclesReport
 *     "customer-activity" -> CustomerActivityReport
 *   Adding a new report = one new class + one line in createReport().
 */
public class ReportFactory {

    /** The factory method. */
    public Report createReport(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Report type is required.");
        }
        return switch (type.trim().toLowerCase()) {
            case "summary" -> new SummaryReport();
            case "top-vehicles" -> new TopVehiclesReport();
            case "customer-activity" -> new CustomerActivityReport();
            default -> throw new IllegalArgumentException(
                    "Unknown report type '" + type + "'. Available: " + String.join(", ", availableTypes()));
        };
    }

    public List<String> availableTypes() {
        return List.of("summary", "top-vehicles", "customer-activity");
    }
}
