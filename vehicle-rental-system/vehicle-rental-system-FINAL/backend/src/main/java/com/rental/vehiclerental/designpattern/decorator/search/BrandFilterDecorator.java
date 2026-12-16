package com.rental.vehiclerental.designpattern.decorator.search;

import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/** CONCRETE DECORATOR - keeps only one brand (Toyota, Honda, ...). Owner: Navoda W P T (IT25103341) */
public class BrandFilterDecorator extends VehicleSearchDecorator {

    private final String brand;

    public BrandFilterDecorator(VehicleSearch wrapped, String brand) {
        super(wrapped);
        this.brand = brand;
    }

    @Override
    public List<Vehicle> search() {
        return super.search().stream()
                .filter(v -> brand.equalsIgnoreCase(v.getBrand()))
                .toList();
    }
}
