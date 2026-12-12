package com.transit.trip;

import com.transit.model.TestMaps;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RouteComparisonTest {
    @Test
    void routeStartsInADeadEnd() {
        assertEquals(List.of(4, 2, 1, 0), Roads.fastestRoute(TestMaps.street(), 4, 0));
    }

    @Test
    void sameOriginAndDestinationRequiresNoTravel() {
        assertEquals(List.of(2), Roads.fastestRoute(TestMaps.street(), 2, 2));
    }

    @Test
    void routesMatchDijkstraLengthAndFollowRoads() {
        var map = TestMaps.defaultCity();
        Random random = new Random(42);
        for (int i = 0; i < 100; i++) {
            int from = random.nextInt(map.nodeCount());
            int to = random.nextInt(map.nodeCount());
            var route = Roads.fastestRoute(map, from, to);
            assertEquals(Roads.dijkstraRoute(map, from, to).size(), route.size());
            assertEquals(from, route.getFirst());
            assertEquals(to, route.getLast());
            for (int j = 1; j < route.size(); j++) {
                assertTrue(map.areAdjacent(route.get(j - 1), route.get(j)));
            }
        }
    }
}
