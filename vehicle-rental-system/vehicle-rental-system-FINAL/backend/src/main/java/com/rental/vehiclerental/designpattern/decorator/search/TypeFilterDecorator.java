package com.rental.vehiclerental.designpattern.decorator.search;

import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/** CONCRETE DECORATOR - keeps only one vehicle type (Car, Van, SUV, Motorbike). Owner: Navoda W P T (IT25103341) */
public class TypeFilterDecorator extends VehicleSearchDecorator {

    private final String type;

    public TypeFilterDecorator(VehicleSearch wrapped, String type) {
        super(wrapped);
        this.type = type;
    }

    @Override
    public List<Vehicle> search() {
        return super.search().stream()
                .filter(v -> type.equalsIgnoreCase(v.getType()))
                .toList();
    }
}
