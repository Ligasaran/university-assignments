package com.rental.vehiclerental.designpattern.factory.report;

import java.util.Map;

/**
 * ============================================================
 *  DESIGN PATTERN : FACTORY METHOD (Creational) - the Product interface
 *  Owner          : Pathirana M P K S J (IT25102488)
 *  Function       : Vehicle Inventory and Reporting
 * ============================================================
 * Every report the admin panel can show implements this.
 */
public interface Report {

    /** URL key, e.g. "summary" -> GET /api/reports/summary */
    String getType();

    String getTitle();

    Map<String, Object> generate(ReportData data);
}
