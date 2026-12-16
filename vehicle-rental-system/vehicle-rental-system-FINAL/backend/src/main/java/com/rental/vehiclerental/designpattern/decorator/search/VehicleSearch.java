package com.rental.vehiclerental.designpattern.decorator.search;

import com.rental.vehiclerental.model.Vehicle;

import java.util.List;

/**
 * ============================================================
 *  DESIGN PATTERN : DECORATOR (Structural) - the Component interface
 *  Owner          : Navoda W P T (IT25103341)
 *  Function       : Vehicle Search, Browsing and Booking
 * ============================================================
 * Anything that can produce a list of vehicles: the plain "whole fleet"
 * search, or that search wrapped in any number of filter decorators.
 */
public interface VehicleSearch {
    List<Vehicle> search();
}
