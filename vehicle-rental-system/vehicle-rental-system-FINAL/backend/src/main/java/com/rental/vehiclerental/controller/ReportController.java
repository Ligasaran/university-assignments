package com.rental.vehiclerental.controller;

import com.rental.vehiclerental.designpattern.factory.report.Report;
import com.rental.vehiclerental.designpattern.factory.report.ReportData;
import com.rental.vehiclerental.designpattern.factory.report.ReportFactory;
import com.rental.vehiclerental.repository.BookingRepository;
import com.rental.vehiclerental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Reporting endpoints for the admin Reports tab.
 * Owner: Pathirana M P K S J (IT25102488)
 *
 * Uses the FACTORY METHOD pattern: the controller never names a concrete
 * report class - it asks ReportFactory for one by type and works only with
 * the Report interface.
 *
 *   GET /api/reports                    -> list of available report types
 *   GET /api/reports/summary            -> totals, revenue, completed, cancelled
 *   GET /api/reports/top-vehicles       -> 8 most rented vehicles
 *   GET /api/reports/customer-activity  -> bookings + amount paid per customer
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired private VehicleRepository vehicleRepository;
    @Autowired private BookingRepository bookingRepository;

    private final ReportFactory reportFactory = new ReportFactory();

    @GetMapping
    public List<String> availableReports() {
        return reportFactory.availableTypes();
    }

    @GetMapping("/{type}")
    public Map<String, Object> getReport(@PathVariable String type) {
        Report report = reportFactory.createReport(type); // unknown type -> 400 via GlobalExceptionHandler
        ReportData data = new ReportData(vehicleRepository.findAll(), bookingRepository.findAll());
        return report.generate(data);
    }
}
