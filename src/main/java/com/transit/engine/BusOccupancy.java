package com.transit.engine;

import com.transit.agent.VehicleView;

import java.util.List;
import java.util.Optional;

/**
 * L'occupation de la flotte de bus à la fin d'un tick (Q3).
 *
 * @param averageRate passagers à bord ÷ places offertes, sur toute la flotte, de 0 à 1 (0 sans bus)
 * @param busiest     le bus qui a le plus de passagers (le premier en cas d'égalité), vide sans bus
 */
public record BusOccupancy(double averageRate, Optional<VehicleView> busiest) {

    /** Un seul parcours des véhicules ; les Uber sont ignorés. */
    static BusOccupancy of(List<VehicleView> vehicles) {
        int passengers = 0;
        int seats = 0;
        VehicleView busiest = null;
        for (VehicleView vehicle : vehicles) {
            if (vehicle.kind() != VehicleView.Kind.BUS) {
                continue;
            }
            passengers += vehicle.passengers();
            seats += vehicle.capacity();
            if (busiest == null || vehicle.passengers() > busiest.passengers()) {
                busiest = vehicle;
            }
        }
        double averageRate = seats == 0 ? 0 : (double) passengers / seats;
        return new BusOccupancy(averageRate, Optional.ofNullable(busiest));
    }
}
