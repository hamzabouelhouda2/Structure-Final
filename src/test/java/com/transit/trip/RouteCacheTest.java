package com.transit.trip;

import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Q7 : le cache des itinéraires. */
class RouteCacheTest {

    private static final int TRANSFER_MINUTES = 5;

    @Test
    void aSecondIdenticalCallReturnsTheMemorisedRoute() {
        TripPlanner planner = new TripPlanner(TestMaps.cross(), TRANSFER_MINUTES);
        assertSame(planner.planByBus(0, 6), planner.planByBus(0, 6));
    }

    @Test
    void theCacheGivesExactlyTheRoutesDijkstraFinds() {
        CityMap map = TestMaps.defaultCity();
        TripPlanner planner = new TripPlanner(map, TRANSFER_MINUTES);
        for (int origin = 0; origin < map.nodeCount(); origin++) {
            for (int destination = 0; destination < map.nodeCount(); destination++) {
                if (origin != destination && map.isStop(origin) && map.isStop(destination)) {
                    assertEquals(planner.findByBus(origin, destination), planner.planByBus(origin, destination));
                    assertEquals(planner.findByBus(origin, destination), planner.planByBus(origin, destination));
                }
            }
        }
    }

    @Test
    void aMemorisedRouteCannotBeChanged() {
        TripPlanner planner = new TripPlanner(TestMaps.cross(), TRANSFER_MINUTES);
        List<BusRide> rides = planner.planByBus(0, 6);
        assertThrows(UnsupportedOperationException.class, () -> rides.add(new BusRide(5, 0, 2)));
    }
}
