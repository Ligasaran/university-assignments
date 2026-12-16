package com.rental.vehiclerental.designpattern.decorator.search;

import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/**
 * CONCRETE DECORATOR - partial, case-insensitive match on name OR brand
 * ("cor" finds Corolla, "toyota" finds every Toyota - TC-SB-02, TC-SB-03).
 * Owner: Navoda W P T (IT25103341)
 */
public class KeywordFilterDecorator extends VehicleSearchDecorator {

    private final String keyword;

    public KeywordFilterDecorator(VehicleSearch wrapped, String keyword) {
        super(wrapped);
        this.keyword = keyword.trim().toLowerCase();
    }

    @Override
    public List<Vehicle> search() {
        return super.search().stream()
                .filter(v -> contains(v.getName()) || contains(v.getBrand()))
                .toList();
    }

    private boolean contains(String text) {
        return text != null && text.toLowerCase().contains(keyword);
    }
}
