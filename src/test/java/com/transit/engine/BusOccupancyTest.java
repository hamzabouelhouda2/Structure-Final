package com.transit.engine;

import com.transit.agent.VehicleView;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Q3 : le taux d'occupation de la flotte et le bus le plus chargé. */
class BusOccupancyTest {

    @Test
    void theRateIsAllPassengersOverAllSeats() {
        BusOccupancy occupancy = BusOccupancy.of(List.of(bus("14A", 5, 5), bus("14B", 0, 45)));
        // 5 passagers pour 50 places ; la moyenne des taux (100 % et 0 %) aurait donné 50 %
        assertEquals(0.10, occupancy.averageRate(), 1e-9);
        assertEquals("14A", occupancy.busiest().orElseThrow().id());
    }

    @Test
    void ubersDoNotCount() {
        VehicleView uber = new VehicleView("UBER-1", VehicleView.Kind.UBER, 0, 0, 0, 0, 0, 1, 1, false);
        BusOccupancy occupancy = BusOccupancy.of(List.of(uber, bus("14A", 0, 5)));
        assertEquals(0, occupancy.averageRate());
        assertEquals("14A", occupancy.busiest().orElseThrow().id());
    }

    @Test
    void aCityWithoutBusesIsZeroPercentFull() {
        BusOccupancy occupancy = BusOccupancy.of(List.of());
        assertEquals(0, occupancy.averageRate());
        assertTrue(occupancy.busiest().isEmpty());
    }

    private static VehicleView bus(String id, int passengers, int capacity) {
        return new VehicleView(id, VehicleView.Kind.BUS, 14, 0, 0, 0, 0, passengers, capacity, passengers < capacity);
    }
}
