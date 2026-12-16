package com.rental.vehiclerental.designpattern.decorator.search;

import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/**
 * ============================================================
 *  DESIGN PATTERN : DECORATOR (Structural) - the base Decorator
 *  Owner          : Navoda W P T (IT25103341)
 *  Function       : Vehicle Search, Browsing and Booking
 * ============================================================
 *
 * Problem it solves:
 *   GET /api/vehicles used an if / else-if chain, so only ONE filter was ever
 *   applied: ?type=SUV&status=AVAILABLE silently ignored the status. Making
 *   every combination work with if/else would need a branch per combination.
 *
 * Solution:
 *   Each filter is a decorator that WRAPS another VehicleSearch, has the same
 *   interface, and adds one extra step to its result. Decorators can be
 *   stacked in any order and number at runtime:
 *
 *     new PriceSortDecorator(
 *         new StatusFilterDecorator(
 *             new TypeFilterDecorator(new AllVehiclesSearch(repo), "SUV"),
 *         "AVAILABLE"), "price_asc")
 *
 *   A new filter (e.g. fuel type) = one new decorator class; the existing
 *   ones never change.
 */
public abstract class VehicleSearchDecorator implements VehicleSearch {

    /** The search being wrapped (could itself be another decorator). */
    protected final VehicleSearch wrapped;

    protected VehicleSearchDecorator(VehicleSearch wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public List<Vehicle> search() {
        return wrapped.search();
    }
}
