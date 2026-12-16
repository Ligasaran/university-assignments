package com.rental.vehiclerental.designpattern.decorator.search;

import com.rental.vehiclerental.model.Vehicle;

import java.util.Comparator;
import java.util.List;

/**
 * CONCRETE DECORATOR - orders the result by price per day
 * ("price_asc" = low to high, "price_desc" = high to low - TC-SB-06).
 * Shows a decorator can change ORDER, not just remove items.
 * Owner: Navoda W P T (IT25103341)
 */
public class PriceSortDecorator extends VehicleSearchDecorator {

    private final boolean descending;

    public PriceSortDecorator(VehicleSearch wrapped, String sort) {
        super(wrapped);
        this.descending = "price_desc".equalsIgnoreCase(sort);
    }

    @Override
    public List<Vehicle> search() {
        Comparator<Vehicle> byPrice = Comparator.comparingDouble(Vehicle::getPricePerDay);
        return super.search().stream()
                .sorted(descending ? byPrice.reversed() : byPrice) // stable: equal prices keep fleet order
                .toList();
    }
}
