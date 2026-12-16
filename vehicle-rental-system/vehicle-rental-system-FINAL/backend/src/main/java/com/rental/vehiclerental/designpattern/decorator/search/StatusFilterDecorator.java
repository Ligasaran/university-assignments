package com.rental.vehiclerental.designpattern.decorator.search;

import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/** CONCRETE DECORATOR - keeps only one status (AVAILABLE, RENTED, ...). Owner: Navoda W P T (IT25103341) */
public class StatusFilterDecorator extends VehicleSearchDecorator {

    private final String status;

    public StatusFilterDecorator(VehicleSearch wrapped, String status) {
        super(wrapped);
        this.status = status;
    }

    @Override
    public List<Vehicle> search() {
        return super.search().stream()
                .filter(v -> status.equalsIgnoreCase(v.getStatus()))
                .toList();
    }
}
