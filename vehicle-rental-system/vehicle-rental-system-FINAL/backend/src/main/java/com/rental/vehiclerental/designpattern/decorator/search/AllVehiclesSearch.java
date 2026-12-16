package com.rental.vehiclerental.designpattern.decorator.search;

import com.rental.vehiclerental.model.Vehicle;
import com.rental.vehiclerental.repository.VehicleRepository;

import java.util.List;

/**
 * CONCRETE COMPONENT - the undecorated search: every vehicle in the fleet.
 * Owner: Navoda W P T (IT25103341)
 */
public class AllVehiclesSearch implements VehicleSearch {

    private final VehicleRepository vehicleRepository;

    public AllVehiclesSearch(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public List<Vehicle> search() {
        return vehicleRepository.findAll();
    }
}
